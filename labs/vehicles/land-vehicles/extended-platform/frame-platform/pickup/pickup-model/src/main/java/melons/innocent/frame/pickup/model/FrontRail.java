package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Part;

/**
 * The front rail, from the front bumper to under the front of the cab: narrow between the wheels and up over
 * the axle, then widening and coming down to the middle rail. One each side, said as the right one ({@link EndRail}).
 *
 * @param frame the frame it is a piece of
 */
public record FrontRail(PickupFrame frame) {

    /** It. */
    public Part part() {
        return rail().part();
    }

    /** Where its own frame stands in the frame's: where the middle rail's end is, inside its mouth. */
    public Vec3 at() {
        return rail().at();
    }

    EndRail rail() {
        return new EndRail(frame, frame.front(), "front rail", new FrameParts.FrontRail());
    }
}
