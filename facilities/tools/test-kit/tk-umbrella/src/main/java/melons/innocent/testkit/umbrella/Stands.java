package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;

/**
 * How a frame of the scene stands, as what is drawn is told it.
 *
 * @param frame the frame
 */
public record Stands(Frame frame) {

    /** What takes a spot of the frame to where it is in the outer one. */
    public Mat4 matrix() {
        final Turn back = frame.turned().back();
        return new Mat4(way(frame.at())).times(new Mat4(way(back.turned(new Spot(1, 0, 0))),
                way(back.turned(new Spot(0, 1, 0))), way(back.turned(new Spot(0, 0, 1)))));
    }

    private Vec3 way(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along());
    }
}
