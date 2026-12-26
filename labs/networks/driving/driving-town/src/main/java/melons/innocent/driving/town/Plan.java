package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.survey.Gathering;
import melons.innocent.road.survey.Redrawing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Made-up roads as they are drawn: junctions where their middles are, streets between them, rings that go round on
 * their own, roundabouts at grade and over other roads, slip roads past corners, and ramps on and off; and which
 * passes over which. All of it drawn flat, and of no place.
 *
 * @param governed     whose standards they are built to
 * @param places       where each junction's middle is, by its name, in metres; besides the roundabouts' own
 * @param links        the streets, each from one junction to another or back to the same
 * @param rings        the roads that go round
 * @param roundabouts  where traffic goes round an island
 * @param interchanges where traffic goes round over a road that goes on under it
 * @param slips        the roads that turn before a junction, leaving one of its streets and joining another
 * @param ramps        the roads off a carriageway to a junction, or from one on to it
 * @param weaves       where a carriageway has a lane more, from where a road joins it to where another leaves
 * @param over         where one road passes over another
 */
record Plan(Governed governed, Map<String, Sweep.Spot> places, List<Link> links, List<Ring> rings,
            List<Roundabout> roundabouts, List<Interchange> interchanges, List<Slip> slips, List<Ramp> ramps,
            List<Weave> weaves, List<Separation> over)
        implements Scalar {

    private static final double METRE = 100;
    private static final double CORNER = 10 * METRE;
    /** How near its middle a junction's mouths are, at least. */
    private static final double LEAST = 12 * METRE;

    Plan {
        final Map<String, Sweep.Spot> all = new LinkedHashMap<>(places);
        roundabouts.forEach(roundabout -> all.putAll(roundabout.places()));
        interchanges.forEach(interchange -> all.putAll(interchange.places()));
        places = Collections.unmodifiableMap(all);
        links = List.copyOf(links);
        rings = List.copyOf(rings);
        roundabouts = List.copyOf(roundabouts);
        interchanges = List.copyOf(interchanges);
        slips = List.copyOf(slips);
        ramps = List.copyOf(ramps);
        weaves = List.copyOf(weaves);
        over = List.copyOf(over);
    }

    /** Streets and rings alone. */
    Plan(final Governed governed, final Map<String, Sweep.Spot> places, final List<Link> links,
         final List<Ring> rings) {
        this(governed, places, links, rings, List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }

    /** Its roads and junctions, each street brought exactly to its mouths. */
    Network network(final Standards standards) {
        final Map<String, Junction> junctions = new LinkedHashMap<>();
        places.keySet().forEach(name -> junctions.put(name, junction(name)));
        final List<Road> roads = new ArrayList<>();
        final Eases eases = new Eases(standards, governed);
        links.forEach(link -> roads.addAll(link.roads(junctions.get(link.from()), junctions.get(link.to()),
                eases)));
        rings.forEach(ring -> roads.addAll(ring.roads(eases)));
        roundabouts.forEach(roundabout -> roads.addAll(roundabout.roads(junctions, eases)));
        interchanges.forEach(interchange -> roads.addAll(interchange.roads()));
        final List<Fork> forks = new ArrayList<>();
        // the ramps, and the slips off and on roads that are there already; then those off and on those, and so on
        final List<Slip> pending = new ArrayList<>(slips);
        boolean first = true;
        while (first && !ramps.isEmpty() || !pending.isEmpty()) {
            final Set<String> there = roads.stream().map(Road::name).collect(Collectors.toSet());
            final List<Slip> ready = pending.stream().filter(slip -> there.contains(slip.from()) && there.contains(
                    slip.to())).toList();
            if (ready.isEmpty() && !(first && !ramps.isEmpty())) {
                throw new IllegalArgumentException("slip roads off or on no road: " + pending);
            }
            stage(roads, junctions, forks, ready, first ? ramps : List.of(), standards);
            pending.removeAll(ready);
            first = false;
        }
        return new Redrawing(new Layout(network(roads, junctions, forks), standards), (road, s) -> 0).network();
    }

    /**
     * {@code slips} and {@code ramps} added to {@code roads}, and their forks to {@code forks}: where each goes is
     * known once the roads it leaves and joins are laid out.
     */
    private void stage(final List<Road> roads, final Map<String, Junction> junctions, final List<Fork> forks,
                       final List<Slip> slips, final List<Ramp> ramps, final Standards standards) {
        final Layout flat = new Layout(network(roads, junctions, forks), standards);
        slips.forEach(slip -> forks.addAll(slip.forks(flat)));
        ramps.forEach(ramp -> forks.add(ramp.fork(flat)));
        woven(roads, forks);
        final List<Road> unknown = new ArrayList<>(roads);
        slips.forEach(slip -> unknown.add(slip.unknown()));
        ramps.forEach(ramp -> unknown.add(ramp.unknown()));
        final Layout laid = new Layout(network(unknown, junctions, forks), standards);
        slips.forEach(slip -> roads.add(slip.road(laid)));
        ramps.forEach(ramp -> roads.add(ramp.road(laid, List.copyOf(junctions.values()))));
    }

    /** The carriageways among {@code roads} that weave, each with its lane more, once both its forks are placed. */
    private void woven(final List<Road> roads, final List<Fork> forks) {
        for (final Weave weave : weaves) {
            final int at = roads.stream().map(Road::name).toList().indexOf(weave.road());
            if (weave.placed(forks) && roads.get(at).strips().called(Weave.LANE).isEmpty()) {
                roads.set(at, weave.widened(roads.get(at), forks));
            }
        }
    }

    private Network network(final List<Road> roads, final Map<String, Junction> junctions, final List<Fork> forks) {
        return new Network(governed, roads, List.copyOf(junctions.values()), forks, over, List.of());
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
        ramps.forEach(ramp -> streets.addAll(ramp.streets(name, CORNER)));
        for (final Interchange interchange : interchanges) {
            if (interchange.owns(name)) {
                return interchange.junction(name, streets);
            }
        }
        final Sweep.Spot at = places.get(name);
        Junction junction = new Gathering(name, at.x() * METRE, at.z() * METRE, 0, streets, LEAST).junction();
        for (final Roundabout roundabout : roundabouts) {
            junction = roundabout.ruled(junction);
        }
        return junction;
    }
}
