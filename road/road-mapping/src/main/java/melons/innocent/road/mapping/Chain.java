package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.Vector;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * Stretches joined end to end into one road.
 *
 * @param name what the road is to be called
 * @param ways  them, in order
 * @param round whether it comes round to where it begins: there it is cut open, its two ends not called the same
 */
record Chain(String name, List<Way> ways, boolean round) implements Vector<Way> {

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

    /** Its places, its ways' joined. */
    List<Trace.Place> places() {
        final List<Trace.Place> places = new ArrayList<>(List.of(ways.getFirst().places().getFirst()));
        ways.forEach(way -> places.addAll(way.places().subList(1, way.places().size())));
        return places;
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
