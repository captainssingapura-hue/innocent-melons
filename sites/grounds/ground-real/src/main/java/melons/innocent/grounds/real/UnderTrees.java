package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.TreeTops;

import java.util.stream.IntStream;

/**
 * What of a place's trees is in the heights the satellite measured, taken off again. Those are of whatever stood
 * highest to its eye, and in a wood that is somewhere among the crowns: so the ground there is lower than they say.
 * How much lower the place's own heights tell, by the step they take at the edges of its woods ({@link WoodsEdges}):
 * next to nothing on Mount Tai's plain, where the woods are thin and in rows, and near half of the trees' height in
 * the close woods of England. On steep ground it is more than a third everywhere, which was had from Mount Tai. They
 * are rough figures. It is only done where the trees were measured too: a rule's guess leaves the shape of the land as
 * it is, and with it whatever has been laid on that.
 *
 * @param tops how high the trees are, as they were measured
 */
record UnderTrees(TreeTops tops) {

    /**
     * What share of the trees' height is in the measured heights: on level ground at least, and at most by what is had
     * there; on steep ground; and from how many degrees on it is that.
     */
    private static final double LEVEL = 0.04;
    private static final double HALF = 0.5;
    private static final double STEEP = 0.38;
    private static final double DEGREES = 29.565;

    /**
     * The ground under measured heights, in metres: {@code measured} at points {@code apart} centimetres each way,
     * {@code wide} of them to a row, less what is in each of the trees about it.
     */
    float[] ground(final float[] measured, final int wide, final double apart) {
        final int deep = measured.length / wide;
        final float[] trees = new float[measured.length];
        IntStream.range(0, trees.length).parallel().forEach(point -> trees[point] = (float) (about(point % wide * apart
                + tops.points().west(), point / wide * apart + tops.points().south()) / 100));
        final double level = Math.clamp(new WoodsEdges(measured, trees, wide, apart / 100).share().orElse(LEVEL), LEVEL,
                HALF);
        final float[] ground = new float[measured.length];
        for (int point = 0; point < measured.length; point++) {
            final int column = point % wide;
            final int row = point / wide;
            final double eastward = measured[row * wide + Math.min(column + 1, wide - 1)] - measured[row * wide + Math
                    .max(column - 1, 0)];
            final double northward = measured[Math.min(row + 1, deep - 1) * wide + column] - measured[Math.max(row - 1,
                    0) * wide + column];
            final double steep = Math.toDegrees(Math.atan(Math.hypot(eastward, northward) * 100 / (2 * apart)));
            ground[point] = (float) (measured[point] - (level + Math.max(0, STEEP - level) * Math.min(1, steep
                    / DEGREES)) * trees[point]);
        }
        return ground;
    }

    /** How high the trees are over as much ground as one measured height is of, on the mean, in centimetres. */
    private double about(final double across, final double along) {
        final Canopy canopy = new Canopy(tops);
        double sum = 0;
        for (int side = 0; side < 9; side++) {
            sum += canopy.over(across + (side % 3 - 1) * tops.points().apart(), along + (side / 3 - 1) * tops.points()
                    .apart());
        }
        return sum / 9;
    }
}
