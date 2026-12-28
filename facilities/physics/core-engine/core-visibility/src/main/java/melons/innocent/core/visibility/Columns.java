package melons.innocent.core.visibility;

import melons.innocent.core.motion.Spot;

import java.util.Arrays;
import java.util.List;

/**
 * How high a square piece of land is surely solid: columns, each filled from far below up to the lowest its surface is
 * drawn anywhere in it, so nothing behind one is seen through it. The columns lie on one grid over the whole world,
 * whatever pieces the land is drawn in, so that one that several pieces share is as high as the lowest of them has it.
 * One a piece does not cover all of its share of is not solid at all. It is told its surface first, on any one thread,
 * and only read after.
 */
public final class Columns {

    /** How wide a column is, centimetres. */
    public static final double WIDE = 5_000;
    /** The share of a column that has to be covered for it to be solid: all of it, but for what rounding leaves. */
    static final double WHOLE = 0.98;
    private static final double ROUNDING = 1e-6;

    private final double across;
    private final double along;
    private final double size;
    private final int first;
    private final int row;
    private final int wide;
    private final int deep;
    private final float[] lowest;
    private final double[] covered;

    /** Of the square {@code size} each way from its least corner, nothing of its surface told yet. */
    public Columns(final double across, final double along, final double size) {
        this.across = across;
        this.along = along;
        this.size = size;
        this.first = (int) Math.floor(across / WIDE + ROUNDING);
        this.row = (int) Math.floor(along / WIDE + ROUNDING);
        this.wide = (int) Math.ceil((across + size) / WIDE - ROUNDING) - first;
        this.deep = (int) Math.ceil((along + size) / WIDE - ROUNDING) - row;
        this.lowest = new float[wide * deep];
        this.covered = new double[wide * deep];
        Arrays.fill(lowest, Float.POSITIVE_INFINITY);
    }

    /**
     * A piece of the surface told, by its corners in order round it, each {@code corners} say from {@code base}: one
     * seen from above that nothing is seen through. One that stands upright covers nothing, and lowers nothing.
     */
    public void covered(final Spot base, final List<Spot> corners) {
        // told by hand, making next to nothing: a land has tens of thousands of these to each of its blocks
        final double[] plan = new double[2 * corners.size()];
        double up = Double.POSITIVE_INFINITY;
        double left = Double.POSITIVE_INFINITY;
        double right = Double.NEGATIVE_INFINITY;
        double back = Double.POSITIVE_INFINITY;
        double front = Double.NEGATIVE_INFINITY;
        for (int corner = 0; corner < corners.size(); corner++) {
            final Spot at = corners.get(corner);
            final double x = base.across() + at.across() - first * WIDE;
            final double z = base.along() + at.along() - row * WIDE;
            plan[2 * corner] = x;
            plan[2 * corner + 1] = z;
            up = Math.min(up, base.up() + at.up());
            left = Math.min(left, x);
            right = Math.max(right, x);
            back = Math.min(back, z);
            front = Math.max(front, z);
        }
        final double all = area(plan);
        // square to the columns, as most of a land is: what of it is in each is told by its sides
        final boolean square = (right - left) * (front - back) - all <= ROUNDING * all;
        final int last = Math.min(wide, (int) Math.ceil(right / WIDE - ROUNDING));
        final int end = Math.min(deep, (int) Math.ceil(front / WIDE - ROUNDING));
        for (int j = Math.max(0, (int) Math.floor(back / WIDE + ROUNDING)); j < end && all > 0; j++) {
            for (int i = Math.max(0, (int) Math.floor(left / WIDE + ROUNDING)); i < last; i++) {
                final double area = square ? (Math.min(right, (i + 1) * WIDE) - Math.max(left, i * WIDE))
                        * (Math.min(front, (j + 1) * WIDE) - Math.max(back, j * WIDE)) : area(within(plan, i, j));
                if (area > 0) {
                    lowest[j * wide + i] = Math.min(lowest[j * wide + i], Math.nextDown((float) up));
                    covered[j * wide + i] += area;
                }
            }
        }
    }

    private double area(final double[] plan) {
        double twice = 0;
        for (int at = 0; at < plan.length; at += 2) {
            final int next = (at + 2) % plan.length;
            twice += plan[at] * plan[next + 1] - plan[next] * plan[at + 1];
        }
        return Math.abs(twice) / 2;
    }

    /** What of a plan is in one column: cut off by each of the column's four sides in turn. */
    private double[] within(final double[] plan, final int i, final int j) {
        return cut(cut(cut(cut(plan, 0, 1, i * WIDE), 0, -1, (i + 1) * WIDE), 1, 1, j * WIDE), 1, -1, (j + 1) * WIDE);
    }

    /** What of a plan lies past {@code side} the way {@code way}: more than it, or, {@code inward} less than 0, less. */
    private double[] cut(final double[] plan, final int way, final double inward, final double side) {
        final double[] left = new double[2 * plan.length + 4];
        int many = 0;
        for (int at = 0; at < plan.length; at += 2) {
            final int next = (at + 2) % plan.length;
            final double here = (plan[at + way] - side) * inward;
            final double there = (plan[next + way] - side) * inward;
            if (here >= 0) {
                left[many++] = plan[at];
                left[many++] = plan[at + 1];
            }
            if (here < 0 != there < 0) {
                final double share = here / (here - there);
                left[many++] = plan[at] + (plan[next] - plan[at]) * share;
                left[many++] = plan[at + 1] + (plan[next + 1] - plan[at + 1]) * share;
            }
        }
        return Arrays.copyOf(left, many);
    }

    /** The first column across it has any of, on the world's grid; the first along; and how many there are each way. */
    int first() {
        return first;
    }

    int row() {
        return row;
    }

    int wide() {
        return wide;
    }

    int deep() {
        return deep;
    }

    /** How high the column {@code i} across and {@code j} along on the world's grid is solid, as this has it. */
    float top(final int i, final int j) {
        final int at = (j - row) * wide + i - first;
        return covered[at] >= WHOLE * share(i, j) * WIDE * WIDE ? lowest[at] : Float.NEGATIVE_INFINITY;
    }

    /** How much of that column is this piece's. */
    double share(final int i, final int j) {
        return over(across, i) * over(along, j);
    }

    private double over(final double least, final int column) {
        return Math.max(0, Math.min(least + size, (column + 1) * WIDE) - Math.max(least, column * WIDE)) / WIDE;
    }
}
