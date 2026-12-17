package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.Vector;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.IntStream;

/**
 * Stretches joined end to end into one road.
 *
 * @param name what the road is to be called
 * @param ways  them, in order
 * @param round whether it comes round to where it begins: there it is cut open, its two ends not called the same
 */
record Chain(String name, List<Way> ways, boolean round) implements Vector<Way> {

    private static final double UNIT = 100;

    Chain {
        ways = List.copyOf(ways);
    }

    String first() {
        return ways.getFirst().nodes().getFirst();
    }

    String last() {
        return ways.getLast().nodes().getLast();
    }

    boolean main() {
        return ways.getFirst().main();
    }

    boolean street() {
        return ways.getFirst().street();
    }

    /** What lies across it, made as a road {@code asked} for as that: its shoulder as wide as is said, if it is. */
    Carriageways carriageways(final CommonRoad asked) {
        final double shoulder = ways.getFirst().shoulder();
        return shoulder < 0 ? new Carriageways(Side.LEFT, asked) : new Carriageways(Side.LEFT, shoulder);
    }

    /** Whether it turns as sharply as streets do, and is laid the more finely for it. */
    boolean fine() {
        return street() || ways.getFirst().sharp();
    }

    /**
     * Where its line runs: beside its places, which are its middle, as far as half the lanes are wide that it has for
     * most of its length; or, where it is {@link #fine}, that it has at each.
     */
    Trace edge() {
        final Carriageways carriageways = new Carriageways();
        final Trace middle = new Trace(places());
        if (!fine()) {
            return middle.beside(carriageways.beside(mostly(Way::lanes)));
        }
        final List<Double> by = new ArrayList<>(List.of(carriageways.beside(ways.getFirst().lanes())));
        ways.forEach(way -> {
            // where its lanes change it is between the two
            by.set(by.size() - 1, (by.getLast() + carriageways.beside(way.lanes())) / 2);
            by.addAll(Collections.nCopies(way.places().size() - 1, carriageways.beside(way.lanes())));
        });
        final List<Trace.Place> out = middle.beside(UNIT).places();
        return new Trace(IntStream.range(0, by.size()).mapToObj(k -> out(middle.places().get(k), out.get(k), by.get(k)
                / UNIT)).toList());
    }

    /** {@code by} as far from {@code from} as {@code to} is, the same way. */
    private Trace.Place out(final Trace.Place from, final Trace.Place to, final double by) {
        return new Trace.Place(from.x() + by * (to.x() - from.x()), from.z() + by * (to.z() - from.z()));
    }

    /** Its places, its ways' joined. */
    List<Trace.Place> places() {
        final List<Trace.Place> places = new ArrayList<>(List.of(ways.getFirst().places().getFirst()));
        ways.forEach(way -> places.addAll(way.places().subList(1, way.places().size())));
        return places;
    }

    /**
     * What it is called from where to where along it, where the map says, as parts of its whole length: one name goes
     * on over a stretch with none, if it is the same after that.
     */
    List<Named> names() {
        final List<Named> names = new ArrayList<>();
        double from = 0;
        for (final Way way : ways) {
            final double to = from + way.length() / length();
            if (!way.called().isEmpty()) {
                final boolean same = !names.isEmpty() && names.getLast().name().equals(way.called());
                names.add(new Named(same ? names.removeLast().from() : from, to, way.called()));
            }
            from = to;
        }
        return names;
    }

    /** A name, and from where to where it is. */
    record Named(double from, double to, String name) {
    }

    /** How long it is, along its places. */
    double length() {
        return ways.stream().mapToDouble(Way::length).sum();
    }

    /** What most of its length is, of what {@code said} says of each way. */
    <T extends Comparable<T>> T mostly(final Function<Way, T> said) {
        final Map<T, Double> lengths = new TreeMap<>();
        ways.forEach(way -> lengths.merge(said.apply(way), way.length(), Double::sum));
        return lengths.entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow().getKey();
    }

    int mostLanes() {
        return ways.stream().mapToInt(Way::lanes).max().orElseThrow();
    }
}
