package com.example.fxsuite.life.body;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** The area a body's feet hold it up over: the outline round every point touching the ground, seen from above. */
final class Footing {

    private final List<double[]> corners;

    /** The area round {@code touching}, each a point on the ground (x, z), in centimetres. */
    Footing(final List<double[]> touching) {
        this.corners = hull(touching);
    }

    /** Its outline's corners, going round (x, z). */
    List<double[]> corners() {
        return corners;
    }

    /** The outline round {@code given}, going round it; themselves, if fewer than three. */
    private List<double[]> hull(final List<double[]> given) {
        if (given.size() < 3) {
            return List.copyOf(given);
        }
        final List<double[]> pts = new ArrayList<>(given);
        pts.sort(Comparator.<double[]>comparingDouble(p -> p[0]).thenComparingDouble(p -> p[1]));
        final List<double[]> lower = new ArrayList<>();
        for (final double[] p : pts) {
            while (lower.size() >= 2 && cross(lower.get(lower.size() - 2), lower.getLast(), p) <= 0) {
                lower.removeLast();
            }
            lower.add(p);
        }
        final List<double[]> upper = new ArrayList<>();
        for (int i = pts.size() - 1; i >= 0; i--) {
            final double[] p = pts.get(i);
            while (upper.size() >= 2 && cross(upper.get(upper.size() - 2), upper.getLast(), p) <= 0) {
                upper.removeLast();
            }
            upper.add(p);
        }
        lower.removeLast();
        upper.removeLast();
        lower.addAll(upper);
        return lower;
    }

    private double cross(final double[] o, final double[] a, final double[] b) {
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
    }

    private double toSegment(final double[] p, final double[] a, final double[] b) {
        final double dx = b[0] - a[0];
        final double dz = b[1] - a[1];
        final double l2 = dx * dx + dz * dz;
        final double t = l2 == 0 ? 0 : Math.clamp(((p[0] - a[0]) * dx + (p[1] - a[1]) * dz) / l2, 0, 1);
        return Math.hypot(p[0] - a[0] - t * dx, p[1] - a[1] - t * dz);
    }

    /** How far inside it {@code p} (x, z) falls, cm; less than nothing if outside it, by how far. */
    double margin(final double[] p) {
        final List<double[]> h = corners;
        if (h.isEmpty()) {
            return Double.NEGATIVE_INFINITY;
        }
        if (h.size() == 1) {
            return -Math.hypot(p[0] - h.getFirst()[0], p[1] - h.getFirst()[1]);
        }
        if (h.size() == 2) {
            return -toSegment(p, h.get(0), h.get(1));
        }
        boolean inside = true;
        double least = Double.POSITIVE_INFINITY;
        double out = Double.POSITIVE_INFINITY;
        for (int i = 0; i < h.size(); i++) {
            final double[] a = h.get(i);
            final double[] b = h.get((i + 1) % h.size());
            final double ex = b[0] - a[0];
            final double ez = b[1] - a[1];
            final double c = (ex * (p[1] - a[1]) - ez * (p[0] - a[0])) / Math.hypot(ex, ez);
            if (c < 0) {
                inside = false;
            }
            least = Math.min(least, c);
            out = Math.min(out, toSegment(p, a, b));
        }
        return inside ? least : -out;
    }
}
