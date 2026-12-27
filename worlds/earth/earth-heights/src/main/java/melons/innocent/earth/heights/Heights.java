package melons.innocent.earth.heights;

import melons.innocent.earth.globe.Relief;

/**
 * How high the Earth is, from its heights in steps: whichever step is as fine as is asked for, and between its cells'
 * middles the four round a spot, each weighed by how near it is.
 *
 * @param steps the heights
 */
record Heights(Steps steps) implements Relief {

    /** A tile's picture has so many spaces between its dots, and the coarsest tile is so many degrees across. */
    private static final double SPACES = 256;
    private static final double COARSEST = 45;

    @Override
    public double metres(final double north, final double east, final double apart) {
        final int step = step(apart);
        final double cell = 360.0 / steps.columns(step);
        final double down = (90 - north) / cell - 0.5;
        final double across = (east + 180) / cell - 0.5;
        final int row = (int) Math.floor(down);
        final int column = (int) Math.floor(across);
        final double y = down - row;
        final double x = across - column;
        return (1 - y) * ((1 - x) * steps.metres(step, row, column) + x * steps.metres(step, row, column + 1))
                + y * ((1 - x) * steps.metres(step, row + 1, column) + x * steps.metres(step, row + 1, column + 1));
    }

    /** The coarsest step no coarser than is asked for. */
    int step(final double apart) {
        int step = 0;
        while (step + 1 < steps.steps() && 360.0 / steps.columns(step + 1) <= apart * (1 + 1e-9)) {
            step++;
        }
        return step;
    }

    @Override
    public boolean known() {
        return true;
    }

    /** The first tiles whose pictures are as fine as the finest step. */
    @Override
    public int finest() {
        int level = 0;
        while (COARSEST / (1 << level) / SPACES > 360.0 / steps.columns(0)) {
            level++;
        }
        return level;
    }
}
