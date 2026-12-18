package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;

/**
 * Where a thing stands, as the scene says it, for the card: the matrix that takes a point of the thing's own frame to
 * where it is in the world, moved and turned exactly as the scene's frame moves and turns it.
 */
public record Standing(Frame frame) {

    public Mat4 matrix() {
        final Spot at = frame.outward(new Spot(0, 0, 0));
        final Spot right = frame.outward(new Spot(1, 0, 0)).minus(at);
        final Spot up = frame.outward(new Spot(0, 1, 0)).minus(at);
        final Spot ahead = frame.outward(new Spot(0, 0, 1)).minus(at);
        // each of the frame's own ways is a column, so a point's share of each is carried along it
        return new Mat4(new double[] {right.across(), up.across(), ahead.across(), at.across(),
                right.up(), up.up(), ahead.up(), at.up(),
                right.along(), up.along(), ahead.along(), at.along(),
                0, 0, 0, 1});
    }
}
