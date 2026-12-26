package melons.innocent.doors.swing;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;

/**
 * A leaf that has swung open some way, as frames have it.
 *
 * @param hanging how it hangs
 * @param degrees how far open it is
 */
record Turning(Hanging hanging, double degrees) {

    /** How the leaf's frame lies in the door's: the same when shut, and turned about the hinges' line. */
    Frame frame() {
        final Vec3 hinge = hanging.hinge();
        final Spot at = new Spot(hinge.x(), hinge.y(), hinge.z());
        final Frame turned = new Frame(new Spot(0, 0, 0), hanging.turned(degrees));
        return new Frame(at.minus(turned.outward(at)), turned.turned());
    }
}
