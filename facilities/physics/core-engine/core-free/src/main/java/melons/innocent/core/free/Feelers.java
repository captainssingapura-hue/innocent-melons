package melons.innocent.core.free;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;

/**
 * The spots of a vehicle's bodywork that feel the land: the corners of its boxes and some along the long edges of each,
 * none that is within another box. Land has no walls but its own steep places, and those the corners come to first;
 * what stands on it is not felt for but found by the core ({@link Round#met}).
 *
 * @param blocks its boxes
 * @param middle where its middle of mass is, from its own nought
 */
public record Feelers(List<Block> blocks, Spot middle) {

    /** How far apart they are along an edge at the most, in metres. */
    private static final double APART = 1.3;
    private static final double AT = 1e-6;

    public List<Spot> spots() {
        final List<Spot> all = new ArrayList<>();
        for (final Block block : blocks) {
            final double length = block.most().along() - block.least().along();
            final int parts = (int) Math.ceil(length / APART);
            for (int part = 0; part <= parts; part++) {
                final double along = block.least().along() + length * part / parts;
                for (final double across : new double[] {block.least().across(), block.most().across()}) {
                    for (final double up : new double[] {block.least().up(), block.most().up()}) {
                        final Spot spot = new Spot(across, up, along);
                        if (blocks.stream().noneMatch(other -> other != block && within(other, spot))) {
                            all.add(spot.minus(middle));
                        }
                    }
                }
            }
        }
        return all;
    }

    private boolean within(final Block block, final Spot spot) {
        final Spot from = spot.minus(block.least());
        final Spot to = block.most().minus(spot);
        return Math.min(Math.min(Math.min(from.across(), from.up()), from.along()), Math.min(Math.min(to.across(), to
                .up()), to.along())) > -AT;
    }
}
