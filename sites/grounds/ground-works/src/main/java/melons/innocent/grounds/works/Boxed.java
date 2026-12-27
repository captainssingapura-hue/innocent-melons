package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.space.Clip;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * How far a thing reaches as it is drawn: the box, upright in the world, round every point of its pieces where it
 * stands.
 *
 * @param pieces what it is drawn as, in its own frame
 * @param stands where that lies in the world
 */
record Boxed(List<Whole.Piece> pieces, Mat4 stands) {

    /** The box; of a thing of no points, no more than where it stands. */
    Bounds box() {
        final double[] least = {Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
        final double[] most = {Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (final Whole.Piece piece : pieces) {
            final Mat4 placed = stands.times(piece.placed());
            for (final Vec3 point : piece.mesh().points()) {
                put(placed.clip(point), least, most);
            }
        }
        if (least[0] > most[0]) {
            put(stands.clip(new Vec3(0, 0, 0)), least, most);
        }
        return new Bounds(new Spot(least[0], least[1], least[2]), new Spot(most[0], most[1], most[2]));
    }

    private void put(final Clip at, final double[] least, final double[] most) {
        final double[] each = {at.x(), at.y(), at.z()};
        for (int way = 0; way < each.length; way++) {
            least[way] = Math.min(least[way], each[way]);
            most[way] = Math.max(most[way], each[way]);
        }
    }
}
