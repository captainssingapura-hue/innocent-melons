package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The ground that the first of a map's roads goes round that is made and comes back to where it began, as a ring road
 * goes round a city: nothing, if none does.
 *
 * @param ways all the map's
 */
record Enclosure(List<Way> ways) implements Scalar {

    Enclosure {
        ways = List.copyOf(ways);
    }

    /** The places on the road round it, in order. */
    List<Trace.Place> round() {
        final Map<String, Way> from = new HashMap<>();
        ways.stream().filter(Way::main).forEach(way -> from.putIfAbsent(way.nodes().getFirst(), way));
        final Set<Way> seen = new HashSet<>();
        for (final Way first : from.values().stream().sorted((a, b) -> a.nodes().getFirst().compareTo(b.nodes()
                .getFirst())).toList()) {
            final List<Trace.Place> round = new ArrayList<>();
            Way way = first;
            while (way != null && seen.add(way)) {
                round.addAll(way.places().subList(1, way.places().size()));
                way = from.get(way.nodes().getLast());
            }
            if (way == first) {
                return round;
            }
        }
        return List.of();
    }

    /** Whether {@code place} is inside of {@code round}. */
    boolean holds(final List<Trace.Place> round, final Trace.Place place) {
        boolean inside = false;
        for (int k = 0; k < round.size(); k++) {
            final Trace.Place a = round.get(k);
            final Trace.Place b = round.get((k + 1) % round.size());
            if (a.z() > place.z() != b.z() > place.z() && place.x() < a.x() + (place.z() - a.z()) / (b.z() - a.z())
                    * (b.x() - a.x())) {
                inside = !inside;
            }
        }
        return inside;
    }
}
