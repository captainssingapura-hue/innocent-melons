package melons.innocent.road.tracing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Where a trace may be parted into pieces each of one curvature, judged by its headings alone: of every way of parting
 * it into pieces long enough, the one whose pieces' headings turn most evenly, a piece more costing {@code cost}; and
 * then the curvatures that take its heading on from piece to piece without a jump.
 *
 * @param trace it
 * @param cost  what a piece costs
 */
record Pieces(Trace trace, double cost) {

    /** How short a piece may be, unless the trace is shorter. */
    private static final double SHORTEST = 5_000;
    /** How firmly a heading said beforehand is kept to, beside the trace's own. */
    private static final double FIRM = 1e9;

    /** It parted so, to be fitted: from {@code start} if that is said, or from its own first place. */
    Arcs arcs(final double[] start, final double bend, final Easing easing) {
        final double[] stations = trace.stations();
        final double[] headings = trace.headings();
        final double[] at = start == null ? null : start.clone();
        if (at != null) {
            at[2] = headings[0] + Math.IEEEremainder(at[2] - headings[0], 2 * Math.PI);
        }
        final int[] cuts = cuts(stations, headings, at, bend);
        final double[] knots = knots(stations, headings, cuts, at, bend);
        final int n = cuts.length - 1;
        final double[] bends = new double[n];
        final double[] lengths = new double[n];
        for (int k = 0; k < n; k++) {
            lengths[k] = stations[cuts[k + 1]] - stations[cuts[k]];
            bends[k] = (knots[k + 1] - knots[k]) / lengths[k];
        }
        final boolean[] held = new boolean[n];
        if (at != null) {
            held[0] = true;
            bends[0] = bend;
        }
        return new Arcs(at != null ? at : new double[] {trace.places().getFirst().x(), trace.places().getFirst().z(),
            knots[0]}, bends, lengths, held, easing);
    }

    /** The places it is cut at, its first and its last with them. */
    private int[] cuts(final double[] stations, final double[] headings, final double[] start, final double bend) {
        final int n = headings.length;
        final double[] least = new double[n + 1];
        final int[] from = new int[n + 1];
        Arrays.fill(least, Double.POSITIVE_INFINITY);
        least[0] = 0;
        for (int to = 1; to <= n; to++) {
            for (int k = 0; k < to; k++) {
                if (stations[to] - stations[k] >= SHORTEST || k == 0 && to == n) {
                    final double total = least[k] + cost + (k == 0 && start != null
                            ? off(stations, headings, to, start[2], bend) : uneven(stations, headings, k, to));
                    if (total < least[to]) {
                        least[to] = total;
                        from[to] = k;
                    }
                }
            }
        }
        final List<Integer> cuts = new ArrayList<>(List.of(n));
        for (int to = n; to > 0; to = from[to]) {
            cuts.addFirst(from[to]);
        }
        return cuts.stream().mapToInt(c -> c).toArray();
    }

    /** The same for the first chords up to {@code to}, if they go on from a heading by a curvature both said. */
    private double off(final double[] stations, final double[] headings, final int to, final double heading,
                       final double bend) {
        double off = 0;
        for (int k = 0; k < to; k++) {
            final double length = stations[k + 1] - stations[k];
            final double miss = headings[k] - heading - bend * (stations[k] + stations[k + 1]) / 2;
            off += length * (miss * miss + bend * bend * length * length / 12);
        }
        return off * stations[to];
    }

    /** About how far off the chords {@code from} to {@code to} go, squared, if their headings turn evenly. */
    private double uneven(final double[] stations, final double[] headings, final int from, final int to) {
        double w = 0;
        double x = 0;
        double y = 0;
        double xx = 0;
        double xy = 0;
        double yy = 0;
        for (int k = from; k < to; k++) {
            final double length = stations[k + 1] - stations[k];
            final double middle = (stations[k] + stations[k + 1]) / 2 - stations[from];
            w += length;
            x += length * middle;
            y += length * headings[k];
            xx += length * (middle * middle + length * length / 12);
            xy += length * middle * headings[k];
            yy += length * headings[k] * headings[k];
        }
        final double spread = xx - x * x / w;
        final double bend = to - from < 2 ? 0 : (xy - x * y / w) / spread;
        return Math.max(0, yy - y * y / w - bend * bend * spread) * (stations[to] - stations[from]);
    }

    /** The headings at the cuts that, straight from each to the next, lie nearest the chords' by their lengths. */
    private double[] knots(final double[] stations, final double[] headings, final int[] cuts, final double[] start,
                           final double bend) {
        final int n = cuts.length;
        final double[][] rows = new double[n][n + 1];
        for (int k = 0; k + 1 < n; k++) {
            for (int c = cuts[k]; c < cuts[k + 1]; c++) {
                final double length = stations[c + 1] - stations[c];
                final double t = ((stations[c] + stations[c + 1]) / 2 - stations[cuts[k]])
                        / (stations[cuts[k + 1]] - stations[cuts[k]]);
                rows[k][k] += length * (1 - t) * (1 - t);
                rows[k][k + 1] += length * t * (1 - t);
                rows[k + 1][k] += length * t * (1 - t);
                rows[k + 1][k + 1] += length * t * t;
                rows[k][n] += length * (1 - t) * headings[c];
                rows[k + 1][n] += length * t * headings[c];
            }
        }
        for (int k = 0; k + 1 < n; k++) {
            // a little against turning where nothing says: a piece of one chord
            rows[k][k] += 1;
            rows[k + 1][k + 1] += 1;
            rows[k][k + 1] -= 1;
            rows[k + 1][k] -= 1;
        }
        if (start != null) {
            rows[0][0] += FIRM;
            rows[0][n] += FIRM * start[2];
            rows[1][1] += FIRM;
            rows[1][n] += FIRM * (start[2] + bend * stations[cuts[1]]);
        }
        return new Solved(rows).answers();
    }
}
