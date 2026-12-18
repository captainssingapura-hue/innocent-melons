package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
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

/**
 * Made-up roads as they are drawn: junctions where their middles are, streets between them, and rings that go round
 * on their own. All of it flat, and of no place.
 *
 * @param governed whose standards they are built to
 * @param places   where each junction's middle is, by its name, in metres
 * @param links    the streets, each from one junction to another or back to the same
 * @param rings    the roads that go round
 */
record Plan(Governed governed, Map<String, Sweep.Spot> places, List<Link> links, List<Ring> rings)
        implements Scalar {

    private static final double METRE = 100;
    private static final double CORNER = 10 * METRE;
    /** How near its middle a junction's mouths are, at least. */
    private static final double LEAST = 12 * METRE;

    Plan {
        places = Collections.unmodifiableMap(new LinkedHashMap<>(places));
        links = List.copyOf(links);
        rings = List.copyOf(rings);
    }

    /** Its roads and junctions, each street brought exactly to its mouths. */
    Network network(final Standards standards) {
        final Map<String, Junction> junctions = new LinkedHashMap<>();
        places.keySet().forEach(name -> junctions.put(name, junction(name)));
        final List<Road> roads = new ArrayList<>();
        links.forEach(link -> roads.addAll(link.roads(junctions.get(link.from()), junctions.get(link.to()))));
        rings.forEach(ring -> roads.addAll(ring.roads()));
        return new Redrawing(new Layout(new Network(governed, roads, List.copyOf(junctions.values()), List.of(),
                List.of()), standards), (road, s) -> 0).network();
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
        final Sweep.Spot at = places.get(name);
        return new Gathering(name, at.x() * METRE, at.z() * METRE, 0, streets, LEAST).junction();
    }
}
