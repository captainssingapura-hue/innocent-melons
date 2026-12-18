package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Pose;

import java.util.List;

/**
 * Brings a road being drawn to a place exactly: the pieces of a length of it bent a little more one way for the first
 * half of it and another way for the second, and made a little longer or shorter, until it comes there and heads the
 * way it is to.
 *
 * @param road  the road
 * @param reach its line from where it is closed on
 * @param first the pieces of the first half, by number
 * @param then  those of the second
 */
record Closing(Drawn road, Reach reach, List<Integer> first, List<Integer> then) implements Scalar {

    private static final int TIMES = 30;
    /** How near it comes, in centimetres, a radian counting for as much as {@link #RADIAN} of them. */
    private static final double NEAR = 1e-5;
    private static final double RADIAN = 1e4;
    /** How much it is tried by: a bend, and how much longer. */
    private static final double BENT = 1e-8;
    private static final double LONGER = 1e-5;
    /** How far it is mended at once at most: a bend, and how much longer. */
    private static final double SHARPEST = 1e-4;
    private static final double LONGEST = 0.05;
    /** The least share of a mending tried. */
    private static final double LEAST = 1e-3;

    /** Brought there: what was {@code s} along it is at {@code to}; how far off that it is at last. */
    double brought(final double s, final Pose to) {
        double[] off = off(s, to);
        for (int time = 0; time < TIMES && size(off) > NEAR; time++) {
            final double[][] each = new double[3][];
            for (int k = 0; k < each.length; k++) {
                tried(k, 1);
                final double[] then = off(s, to);
                tried(k, -1);
                final double by = k == 2 ? LONGER : BENT;
                each[k] = new double[] {(then[0] - off[0]) / by, (then[1] - off[1]) / by, (then[2] - off[2]) / by};
            }
            final double all = volume(each[0], each[1], each[2]);
            final double[] by = {-volume(off, each[1], each[2]) / all, -volume(each[0], off, each[2]) / all,
                -volume(each[0], each[1], off) / all};
            // no more at once than that, all of it alike: it is only together that they bring it there
            final double most = Math.max(Math.max(Math.abs(by[0]), Math.abs(by[1])) / SHARPEST, Math.abs(by[2])
                    / LONGEST);
            if (!Double.isFinite(most)) {
                // so short a length of it goes the same way however it is bent
                return size(off);
            }
            for (int k = 0; k < by.length; k++) {
                by[k] /= Math.max(1, most);
            }
            final double[] then = nearer(s, to, by, size(off));
            if (size(then) >= size(off)) {
                return size(off);
            }
            off = then;
        }
        return size(off);
    }

    /** How far off it is once mended {@code by} so much, or by as much less as brings it nearer than {@code size}. */
    private double[] nearer(final double s, final Pose to, final double[] by, final double size) {
        double[] then = null;
        for (double share = 1; share > LEAST; share /= 2) {
            bend(share * by[0], share * by[1], 1 + share * by[2]);
            then = off(s, to);
            if (size(then) < size) {
                return then;
            }
            bend(-share * by[0], -share * by[1], 1 / (1 + share * by[2]));
        }
        return then;
    }

    private void tried(final int which, final int way) {
        bend(which == 0 ? way * BENT : 0, which == 1 ? way * BENT : 0, which != 2 ? 1 : way > 0 ? 1 + LONGER
                : 1 / (1 + LONGER));
    }

    private void bend(final double more, final double thenMore, final double longer) {
        first.forEach(k -> road.bent(k, more, longer));
        then.forEach(k -> road.bent(k, thenMore, longer));
    }

    private double[] off(final double s, final Pose to) {
        final Pose come = reach.at(s);
        return new double[] {come.x() - to.x(), come.z() - to.z(), RADIAN * Math.toRadians(Math.IEEEremainder(
                come.heading() - to.heading(), 360))};
    }

    private double size(final double[] off) {
        return Math.abs(off[0]) + Math.abs(off[1]) + Math.abs(off[2]);
    }

    /** The volume three edges span, its sign with it: what three equations are solved by. */
    private double volume(final double[] a, final double[] b, final double[] c) {
        return a[0] * (b[1] * c[2] - b[2] * c[1]) - a[1] * (b[0] * c[2] - b[2] * c[0]) + a[2] * (b[0] * c[1] - b[1]
                * c[0]);
    }
}
