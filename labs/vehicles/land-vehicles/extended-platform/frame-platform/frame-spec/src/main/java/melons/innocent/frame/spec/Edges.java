package melons.innocent.frame.spec;

import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * How a rail's two edges run along the frame, seen from above or from the side: where they are at each of its stations,
 * from the front back, and between one station and the next a smooth sweep, with no corner at a station, never beyond
 * the two it runs between, and straight where it is the same at both.
 *
 * @param stations its stations, from the front back
 */
public record Edges(List<Station> stations) {

    public Edges {
        stations = List.copyOf(stations);
        if (stations.size() < 2) {
            throw new IllegalArgumentException("two edges run between two stations at least");
        }
        for (int k = 1; k < stations.size(); k++) {
            if (stations.get(k).along() >= stations.get(k - 1).along()) {
                throw new IllegalArgumentException("stations from the front back, and one at "
                        + stations.get(k).along() + " after one at " + stations.get(k - 1).along());
            }
        }
    }

    /** Where the two edges are at {@code along}; refused ahead of the first station or behind the last. */
    public Station at(final double along) {
        if (along > stations.getFirst().along() || along < stations.getLast().along()) {
            throw new IllegalArgumentException("no rail at " + along);
        }
        int k = 1;
        while (stations.get(k).along() > along) {
            k++;
        }
        final Station a = stations.get(k - 1);
        final Station b = stations.get(k);
        return new Station(along, swept(along, k, Station::near), swept(along, k, Station::far));
    }

    /** One edge at {@code along}, between station {@code k} and the one before: a cubic, as steep as each says. */
    private double swept(final double along, final int k, final ToDoubleFunction<Station> edge) {
        final double from = stations.get(k - 1).along();
        final double length = stations.get(k).along() - from;
        final double t = (along - from) / length;
        final double a = edge.applyAsDouble(stations.get(k - 1));
        final double b = edge.applyAsDouble(stations.get(k));
        return a + (b - a) * t * t * (3 - 2 * t) + length * t * (1 - t) * (steep(k - 1, edge) * (1 - t)
                - steep(k, edge) * t);
    }

    /** How steep an edge is at station {@code k}: between its two sides' steepness; level at a crest or a dip. */
    private double steep(final int k, final ToDoubleFunction<Station> edge) {
        if (k == 0) {
            return chord(1, edge);
        }
        if (k == stations.size() - 1) {
            return chord(k, edge);
        }
        final double ahead = chord(k, edge);
        final double behind = chord(k + 1, edge);
        return ahead * behind <= 0 ? 0 : 2 * ahead * behind / (ahead + behind);
    }

    /** How steep it is on the whole from station {@code k - 1} to station {@code k}. */
    private double chord(final int k, final ToDoubleFunction<Station> edge) {
        final Station a = stations.get(k - 1);
        final Station b = stations.get(k);
        return (edge.applyAsDouble(b) - edge.applyAsDouble(a)) / (b.along() - a.along());
    }

    /** Whether the two edges stay where they are all the way from {@code from} back to {@code to}. */
    public boolean straight(final double from, final double to) {
        final Station first = at(from);
        final Station last = at(to);
        return same(first, last) && stations.stream().filter(s -> s.along() < from && s.along() > to)
                .allMatch(s -> same(first, s));
    }

    private boolean same(final Station a, final Station b) {
        return Math.abs(a.near() - b.near()) < 1e-9 && Math.abs(a.far() - b.far()) < 1e-9;
    }
}
