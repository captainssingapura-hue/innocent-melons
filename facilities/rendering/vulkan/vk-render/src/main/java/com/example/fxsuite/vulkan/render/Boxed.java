package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * How far a thing of many pieces reaches: the box, upright in the thing's own frame, round every point of them.
 *
 * @param pieces what it is drawn as
 */
record Boxed(List<Whole.Piece> pieces) {

    /** The box; of a thing of no points, no more than its frame's middle. */
    Bounds box() {
        final double[] least = {Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
        final double[] most = {Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (final Whole.Piece piece : pieces) {
            // told by hand: a block of land has tens of thousands of points, and is worked out while pictures are drawn
            final double[] by = piece.placed().columns();
            for (final Vec3 point : piece.mesh().points()) {
                for (int way = 0; way < least.length; way++) {
                    final double at = by[way] * point.x() + by[4 + way] * point.y() + by[8 + way] * point.z()
                            + by[12 + way];
                    least[way] = Math.min(least[way], at);
                    most[way] = Math.max(most[way], at);
                }
            }
        }
        if (least[0] > most[0]) {
            return new Bounds(new Spot(0, 0, 0), 0);
        }
        return new Bounds(new Spot(least[0], least[1], least[2]), new Spot(most[0], most[1], most[2]));
    }
}
