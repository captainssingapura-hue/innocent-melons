package melons.innocent.road.tiles;

import java.util.ArrayList;
import java.util.List;

/**
 * Level ground that holes are cut out of, kept as pieces whose corners all point out: each hole parts the pieces it
 * touches along its own sides, and what is inside all of them is gone. Places are so far across and along.
 */
final class Cut {

    /** Nearer a side than this a corner is on it, in centimetres. */
    private static final double ON = 1e-6;

    private List<double[][]> pieces = new ArrayList<>();

    /** Whole, from one corner to the other. */
    Cut(final double x0, final double z0, final double x1, final double z1) {
        pieces.add(new double[][] {{x0, z0}, {x1, z0}, {x1, z1}, {x0, z1}});
    }

    List<double[][]> pieces() {
        return pieces;
    }

    /** A hole cut out of it, its corners going round either way, all pointing out. */
    void out(final double[][] hole) {
        double area = 0;
        for (int k = 0; k < hole.length; k++) {
            final double[] a = hole[k];
            final double[] b = hole[(k + 1) % hole.length];
            area += a[0] * b[1] - b[0] * a[1];
        }
        final double round = area < 0 ? -1 : 1;
        final List<double[][]> left = new ArrayList<>();
        for (final double[][] piece : pieces) {
            final List<double[][]> outside = new ArrayList<>();
            double[][] inside = piece;
            for (int k = 0; k < hole.length && inside.length > 0; k++) {
                final double[] a = hole[k];
                final double[] b = hole[(k + 1) % hole.length];
                final double[][] off = side(inside, a, b, -round);
                if (off.length > 2) {
                    outside.add(off);
                }
                inside = side(inside, a, b, round);
            }
            if (inside.length > 2) {
                left.addAll(outside);
            } else {
                left.add(piece);
            }
        }
        pieces = left;
    }

    /** What of {@code piece} is on one side of the line from {@code a} to {@code b}: the left, if {@code way} is 1. */
    private double[][] side(final double[][] piece, final double[] a, final double[] b, final double way) {
        final List<double[]> kept = new ArrayList<>();
        for (int k = 0; k < piece.length; k++) {
            final double[] p = piece[k];
            final double[] q = piece[(k + 1) % piece.length];
            final double atP = way * off(p, a, b);
            final double atQ = way * off(q, a, b);
            if (atP >= -ON) {
                kept.add(p);
            }
            if (atP > ON && atQ < -ON || atP < -ON && atQ > ON) {
                final double on = atP / (atP - atQ);
                kept.add(new double[] {p[0] + (q[0] - p[0]) * on, p[1] + (q[1] - p[1]) * on});
            }
        }
        // all of it on the line is none of it
        return kept.stream().anyMatch(p -> way * off(p, a, b) > ON) ? kept.toArray(new double[0][]) : new double[0][];
    }

    /** How far off the line from {@code a} to {@code b} a place is, to its left. */
    private double off(final double[] p, final double[] a, final double[] b) {
        final double dx = b[0] - a[0];
        final double dz = b[1] - a[1];
        return (dx * (p[1] - a[1]) - dz * (p[0] - a[0])) / Math.hypot(dx, dz);
    }
}
