package melons.innocent.grounds.walk;

import melons.innocent.grounds.core.Relief;

import java.util.Arrays;

/**
 * How far off a block of a land is still seen to be drawn too coarsely: by how far the land itself is from the block's
 * flat pieces, at the middle of each. A slope that runs on evenly is as good in large pieces as in small, and opens no
 * sooner than any ground near the eye does; a wall between two points is lost, and is seen to be from far away. Only
 * as far as pieces that still wear the picture ground is coloured by far off, though: the shape is had finer, and no
 * patch of the ground shows by itself.
 *
 * @param land  the land
 * @param least how far apart the points of a block are at the least, in centimetres, that is opened into for this
 * @param times how many times as far off as it is wrong it is seen to be; none, never
 */
record Rough(Relief land, double least, double times) {

    /** Unless {@code -Dland.rough=} says how many times: some two of the picture's points. */
    private static final String USUAL = "600";
    /** So much of the block may be further off than what it goes by: a few crags are not a wall. */
    private static final double MOST = 0.9;
    /** No block opens for this from further than the land's tiles are drawn at all, in centimetres. */
    private static final double FURTHEST = 300_000;

    Rough(final Relief land) {
        this(land, new GroundPainted(land).least(), Double.parseDouble(System.getProperty("land.rough", USUAL)));
    }

    /** How far off {@code block}, a tile or finer, is seen to be too coarse, in centimetres. */
    double seen(final Block block) {
        final double step = land.apart() / (1 << block.finer());
        if (step / 2 < least) {
            return 0;
        }
        final int many = (int) Math.rint(block.size() / step);
        double[] near = row(block, step, many, 0);
        final double[] off = new double[many * many];
        for (int row = 0; row < many; row++) {
            final double[] far = row(block, step, many, row + 1);
            for (int column = 0; column < many; column++) {
                // a square's two pieces meet along the line from its least corner to its most
                off[row * many + column] = Math.abs(land.natural(block.across() + (column + 0.5) * step, block.along()
                        + (row + 0.5) * step) - (near[column] + far[column + 1]) / 2);
            }
            near = far;
        }
        Arrays.sort(off);
        return Math.min(FURTHEST, off[(int) (MOST * (off.length - 1))] * times);
    }

    private double[] row(final Block block, final double step, final int many, final int row) {
        final double[] high = new double[many + 1];
        for (int column = 0; column <= many; column++) {
            high[column] = land.natural(block.across() + column * step, block.along() + row * step);
        }
        return high;
    }
}
