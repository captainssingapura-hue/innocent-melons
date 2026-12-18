package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.survey.Gathering;
import melons.innocent.road.survey.Redrawing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Made-up roads as they are drawn: junctions where their middles are, streets between them, rings that go round on
 * their own, roundabouts, and slip roads past corners. All of it flat, and of no place.
 *
 * @param governed    whose standards they are built to
 * @param places      where each junction's middle is, by its name, in metres; besides the roundabouts' own
 * @param links       the streets, each from one junction to another or back to the same
 * @param rings       the roads that go round
 * @param roundabouts where traffic goes round an island
 * @param slips       the roads that turn before a junction, leaving one of its streets and joining another
 */
record Plan(Governed governed, Map<String, Sweep.Spot> places, List<Link> links, List<Ring> rings,
            List<Roundabout> roundabouts, List<Slip> slips) implements Scalar {

    private static final double METRE = 100;
    private static final double CORNER = 10 * METRE;
    /** How near its middle a junction's mouths are, at least. */
    private static final double LEAST = 12 * METRE;

    Plan {
        final Map<String, Sweep.Spot> all = new LinkedHashMap<>(places);
        roundabouts.forEach(roundabout -> all.putAll(roundabout.places()));
        places = Collections.unmodifiableMap(all);
        links = List.copyOf(links);
        rings = List.copyOf(rings);
        roundabouts = List.copyOf(roundabouts);
        slips = List.copyOf(slips);
    }

    /** Streets and rings alone. */
    Plan(final Governed governed, final Map<String, Sweep.Spot> places, final List<Link> links,
         final List<Ring> rings) {
        this(governed, places, links, rings, List.of(), List.of());
    }

    /** Its roads and junctions, each street brought exactly to its mouths. */
    Network network(final Standards standards) {
        final Map<String, Junction> junctions = new LinkedHashMap<>();
        places.keySet().forEach(name -> junctions.put(name, junction(name)));
        final List<Road> roads = new ArrayList<>();
        links.forEach(link -> roads.addAll(link.roads(junctions.get(link.from()), junctions.get(link.to()))));
        rings.forEach(ring -> roads.addAll(ring.roads()));
        roundabouts.forEach(roundabout -> roads.addAll(roundabout.roads(junctions)));
        final Map<String, Road> named = new LinkedHashMap<>();
        roads.forEach(road -> named.put(road.name(), road));
        final List<Fork> forks = slips.stream().flatMap(slip -> slip.forks(named).stream()).toList();
        if (!slips.isEmpty()) {
            // where the slip roads are to go is known once the roads they leave and join are laid out
            final Layout laid = new Layout(network(roads, slips.stream().map(Slip::unknown), junctions, forks),
                    standards);
            slips.forEach(slip -> roads.add(slip.road(laid)));
        }
        return new Redrawing(new Layout(network(roads, Stream.of(), junctions, forks), standards), (road, s) -> 0)
                .network();
    }

    private Network network(final List<Road> roads, final Stream<Road> more, final Map<String, Junction> junctions,
                            final List<Fork> forks) {
        return new Network(governed, Stream.concat(roads.stream(), more).toList(), List.copyOf(junctions.values()),
                forks, List.of(), List.of());
    }

    private Junction junction(final String name) {
        final List<Gathering.Street> streets = new ArrayList<>();
        for (final Link link : links) {
            final Sweep.Spot from = places.get(link.from());
            final Sweep.Spot to = places.get(link.to());
            if (link.from().equals(name)) {
                streets.add(link.street().at(link.street().name(), link.bearing(true, from, to), true, CORNER));
            }
            if (link.to().equals(name)) {
                streets.add(link.street().at(link.street().name() + " back", link.bearing(false, from, to), false,
                        CORNER));
            }
        }
        roundabouts.forEach(roundabout -> streets.addAll(roundabout.streets(name, CORNER)));
        final Sweep.Spot at = places.get(name);
        Junction junction = new Gathering(name, at.x() * METRE, at.z() * METRE, 0, streets, LEAST).junction();
        for (final Roundabout roundabout : roundabouts) {
            junction = roundabout.ruled(junction);
        }
        return junction;
    }
}
