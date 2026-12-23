package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.WheelEnd;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.SpokedRim;
import melons.innocent.vehiclelab.wheels.WheelSize;

/**
 * Where a pickup's rear wheel is and how its end is made up, on the right, whichever axle holds it: how far
 * in from its middle its hub turns, its disc sits, it is bolted and its caliper is; and its brake and its hub.
 *
 * @param axle where the rear axle is along the frame, ahead of the front one: less than nought
 * @param ends how big what is at its ends is
 */
record RearWheel(double axle, WheelEndSize ends) {

    /** The light pickup's, under {@code frame}. */
    RearWheel(final PickupFrame frame) {
        this(-frame.wheelbase(), new WheelEndSize());
    }

    /** Its tyre. */
    WheelSize size() {
        return ends.tyre();
    }

    /** The place {@code x} out from the frame's middle, {@code up} over the wheel's and {@code along} ahead of it. */
    Vec3 at(final double x, final double up, final double along) {
        return new Vec3(x, size().radius() + up, along + axle);
    }

    /** The same, {@code in} inboard of the wheel's middle. */
    Vec3 out(final double in, final double up, final double along) {
        return at(ends.track() / 2 - in, up, along);
    }

    Vec3 middle() {
        return out(0, 0, 0);
    }

    Vec3 hub() {
        return out(ends.deep(), 0, 0);
    }

    Vec3 disc() {
        return out(3.5, 0, 0);
    }

    Vec3 face() {
        return out(1, 0, 0);
    }

    /** Ahead of the axle, what holds the wheel being behind. */
    Vec3 caliper() {
        return out(15, -1, ends.caliper());
    }

    /** The rim its tyre is on, its centre as big as its studs need. */
    Rim rim(final Shapes shapes) {
        return new SpokedRim(shapes, ends.centre());
    }

    VentedBrake brake() {
        return ends.brake();
    }

    /** What is at its end, held as {@code points} says. */
    Corner corner(final WheelEnd points, final Rim rim, final Shapes shapes) {
        return new Corner(points, shapes, rim.inside(size()), brake(), ends.hub());
    }
}
