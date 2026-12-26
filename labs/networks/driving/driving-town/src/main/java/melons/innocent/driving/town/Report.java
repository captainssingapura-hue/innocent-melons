package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * What there is of a made-up map, by numbers, and what each of its loops goes through: for whoever is to drive it.
 *
 * @param layout it, laid out
 * @param loops  the ways round it
 */
record Report(Layout layout, List<Loop> loops) implements Scalar {

    private static final double KM = 100_000;

    Report {
        loops = List.copyOf(loops);
    }

    /** The roads that no loop goes along. */
    List<String> undriven() {
        return layout.network().roads().stream().map(Road::name).filter(road -> loops.stream().noneMatch(loop -> loop
                .roads().contains(road))).toList();
    }

    /** It, line by line. */
    List<String> lines() {
        final Network network = layout.network();
        final List<String> lines = new ArrayList<>();
        lines.add(String.format("%d roads, %.1f km", network.roads().size(), network.roads().stream().mapToDouble(
                road -> length(road.name())).sum() / KM));
        counted(network.roads(), road -> road.asked().toString()).forEach((asked, roads) -> lines.add(String.format(
                "  %3d %s, %.1f km", roads.size(), asked, roads.stream().mapToDouble(road -> length(road.name())).sum()
                        / KM)));
        lines.add(String.format("%d junctions, by how many ways: %s; %d going round, %d with who gives way said",
                network.junctions().size(), counted(network.junctions(), junction -> junction.arms().size())
                        .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue()
                                .size(), (one, other) -> one, TreeMap::new)), network.junctions().stream().filter(
                                        junction -> junction.round().stated().isPresent()).count(), network
                                        .junctions().stream().filter(junction -> junction.rightOfWay().stated()
                                                .isPresent()).count()));
        lines.add(String.format("%d forks, where a road leaves another or joins it; %d places one passes over another",
                network.forks().size(), network.separations().size()));
        lines.add(String.format("%d loops; every road is driven by %s", loops.size(), undriven().isEmpty() ? "one at"
                + " least" : "one but " + undriven()));
        final Map<Separation, double[]> over = new LinkedHashMap<>();
        network.separations().forEach(one -> over.put(one, new Crossings(layout).at(one)));
        loops.forEach(loop -> lines.add(String.format("  %-38s %6.0f m, %2d roads, %2d junctions, %d forks, %d over"
                + " or under", loop.name(), loop.length(layout), loop.roads().size(), passed(loop)[0],
                passed(loop)[1], crossed(loop, over))));
        return lines;
    }

    /**
     * How many junctions {@code loop} goes through, and how many forks it leaves a road by or joins one by: from each
     * of its roads into the next, the next leaving it at a fork, or it joining the next at one, or it ending at a
     * junction that the next begins at.
     */
    private long[] passed(final Loop loop) {
        final Network network = layout.network();
        final long[] passed = new long[2];
        for (int k = 0; k < loop.roads().size(); k++) {
            final Road one = network.road(loop.roads().get(k)).orElseThrow();
            final Road next = network.road(loop.roads().get((k + 1) % loop.roads().size())).orElseThrow();
            if (fork(network, next.start()) || fork(network, one.finish())) {
                passed[1]++;
            } else if (one.finish() instanceof End.Gate(final String piece, final String gate)
                    && network.junction(piece).isPresent()) {
                passed[0]++;
            }
        }
        return passed;
    }

    private boolean fork(final Network network, final End end) {
        return end instanceof End.Gate(final String piece, final String gate) && network.fork(piece).isPresent();
    }

    /** How many places it passes over another road or under one, {@code over} saying where each is along either. */
    private long crossed(final Loop loop, final Map<Separation, double[]> over) {
        long crossed = 0;
        for (int k = 0; k < loop.roads().size(); k++) {
            final String road = loop.roads().get(k);
            final double[] stretch = loop.stretch(layout, k);
            final double whole = length(road);
            for (final Map.Entry<Separation, double[]> one : over.entrySet()) {
                final double s = road.equals(one.getKey().upper()) ? one.getValue()[0] : road.equals(one.getKey()
                        .lower()) ? one.getValue()[1] : Double.NaN;
                if (s >= stretch[0] && s <= stretch[1] || s + whole >= stretch[0] && s + whole <= stretch[1]) {
                    crossed++;
                }
            }
        }
        return crossed;
    }

    private double length(final String road) {
        return layout.lines().get(road).road().length();
    }

    private <T, K extends Comparable<K>> Map<K, List<T>> counted(final List<T> all, final Function<T, K> by) {
        return all.stream().collect(Collectors.groupingBy(by, TreeMap::new, Collectors.toList()));
    }
}
