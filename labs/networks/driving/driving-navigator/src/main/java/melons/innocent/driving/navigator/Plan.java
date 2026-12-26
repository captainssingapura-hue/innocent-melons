package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.tiles.Plate;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Every road of a network as it is driven, seen from above, cut into lengths each of which lies one way.
 *
 * @param lengths them, each road's one after another, the lowest first
 * @param roads   how long each road is, in centimetres, by name
 * @param plates  its junctions
 */
record Plan(List<Length> lengths, Map<String, Double> roads, List<Plate> plates) implements Scalar {

    Plan {
        lengths = List.copyOf(lengths);
        roads = Map.copyOf(roads);
        plates = List.copyOf(plates);
    }

    /** The plan of {@code roads}: some seconds' work at most, to be done away from a window's thread. */
    Plan(final Roads roads) {
        this(roads.layout().lines().keySet().parallelStream().flatMap(road -> new Cutting(roads, road).lengths()
                .stream()).sorted((one, other) -> Integer.compare(one.layer(), other.layer())).toList(),
                roads.layout().lines().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, line ->
                        line.getValue().road().length())), roads.plates());
    }

    /** One road being cut. */
    private record Cutting(Roads roads, String road) {

        /** How far apart rows are, and how many make a length, at most. */
        private static final double APART = 800;
        private static final int MANY = 30;
        /** How near a fork there is a row, before it and after it. */
        private static final double STEP = 1;
        /** How deep a trench is, at least, and how high a flyover. */
        private static final double SUNK = -50;
        private static final double HIGH = 350;

        List<Length> lengths() {
            final List<Double> places = List.copyOf(places());
            final List<Length> lengths = new ArrayList<>();
            List<Row> rows = new ArrayList<>(List.of(roads.row(road, places.getFirst())));
            for (int k = 1; k < places.size(); k++) {
                final Row row = roads.row(road, places.get(k));
                final Length.Lies lies = lies(rows.getFirst());
                rows.add(row);
                if (k == places.size() - 1 || rows.size() > MANY || lies(row) != lies) {
                    lengths.add(new Length(road, lies, rows));
                    rows = new ArrayList<>(List.of(row));
                }
            }
            return lengths;
        }

        /** Where along it a row is: evenly, and either side of each fork, where it has a lane more or less at once. */
        private SortedSet<Double> places() {
            final double length = roads.layout().lines().get(road).road().length();
            final int steps = (int) Math.max(1, Math.ceil(length / APART));
            final SortedSet<Double> places = new TreeSet<>();
            for (int k = 0; k <= steps; k++) {
                places.add(length * k / steps);
            }
            roads.layout().network().forks().stream().filter(fork -> fork.road().equals(road)).map(Fork::at)
                    .filter(at -> at > STEP && at < length - STEP).forEach(at -> {
                        places.add(at - STEP);
                        places.add(at + STEP);
                    });
            return places;
        }

        /** How the road lies from {@code row} on. */
        private Length.Lies lies(final Row row) {
            return row.roofed() ? Length.Lies.TUNNEL : row.up() < SUNK ? Length.Lies.TRENCH
                    : row.up() > HIGH ? Length.Lies.FLYOVER : Length.Lies.GROUND;
        }
    }
}
