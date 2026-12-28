package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * A vehicle's boxes filled with balls to find what they scrape on: along each box's faces, near enough together that
 * nothing as thick as a post slips in between.
 *
 * @param blocks its boxes
 * @param middle where its middle of mass is, from its own nought
 */
record Filling(List<Block> blocks, Spot middle) {

    private static final double LARGEST = 0.2;
    private static final double APART = 0.35;

    Balls balls() {
        final List<Balls> all = new ArrayList<>();
        blocks.forEach(block -> fill(block, all));
        return new Balls(all);
    }

    private void fill(final Block block, final List<Balls> all) {
        final Spot half = block.most().minus(block.least()).times(0.5);
        final Spot at = block.least().plus(half).minus(middle);
        final double reach = Math.min(LARGEST, Math.min(half.across(), Math.min(half.up(), half.along())));
        final double[] across = row(half.across() - reach);
        final double[] up = row(half.up() - reach);
        final double[] along = row(half.along() - reach);
        for (int y = 0; y < up.length; y++) {
            for (int x = 0; x < across.length; x++) {
                final boolean outer = x == 0 || y == 0 || x == across.length - 1 || y == up.length - 1;
                for (int z = 0; z < along.length; z++) {
                    if (outer || z == 0 || z == along.length - 1) {
                        all.add(new Balls(at.plus(new Spot(across[x], up[y], along[z])), reach));
                    }
                }
            }
        }
    }

    /** Where the middles of a row of balls are that goes so far to either side. */
    private double[] row(final double half) {
        final int count = half < 1e-9 ? 1 : 1 + (int) Math.ceil(2 * half / APART);
        final double[] at = new double[count];
        for (int k = 0; k < count; k++) {
            at[k] = count == 1 ? 0 : 2 * half * k / (count - 1) - half;
        }
        return at;
    }
}
