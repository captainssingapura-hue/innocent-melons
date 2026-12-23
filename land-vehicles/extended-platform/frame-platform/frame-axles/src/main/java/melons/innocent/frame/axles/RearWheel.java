package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.Hub;
import melons.innocent.extended.corner.WheelEnd;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.WheelSize;

/**
 * Where a rear wheel of the light pickup is and how its end is made up, on the right, whichever axle holds it: how far
 * in from its middle its hub turns, its disc sits, it is bolted and its caliper is; and its brake and its hub.
 *
 * @param frame     the frame it is under
 * @param track     how far apart the wheels are, middle to middle
 * @param size      the wheels' size
 */
record RearWheel(PickupFrame frame, double track, WheelSize size) {

    /** As wide as the off-road pickup its figures are after, on its tyres. */
    RearWheel(final PickupFrame frame) {
        this(frame, 187, new WheelSize(315, 70, 17));
    }

    /** The place {@code x} out from the frame's middle, {@code up} over the wheel's and {@code along} ahead of it. */
    Vec3 at(final double x, final double up, final double along) {
        return new Vec3(x, size.radius() + up, along - frame.wheelbase());
    }

    /** The same, {@code in} inboard of the wheel's middle. */
    Vec3 out(final double in, final double up, final double along) {
        return at(track / 2 - in, up, along);
    }

    Vec3 middle() {
        return out(0, 0, 0);
    }

    Vec3 hub() {
        return out(8, 0, 0);
    }

    Vec3 disc() {
        return out(3.5, 0, 0);
    }

    Vec3 face() {
        return out(1, 0, 0);
    }

    /** Ahead of the axle, what holds the wheel being behind. */
    Vec3 caliper() {
        return out(15, -1, 14.5);
    }

    VentedBrake brake() {
        return new VentedBrake(16.8, 2, 4.5);
    }

    /** What is at its end, held as {@code points} says. */
    Corner corner(final WheelEnd points, final Rim rim, final Shapes shapes) {
        return new Corner(points, shapes, rim.inside(size), brake(), new Hub(7.8, 6, 13.5, 4));
    }
}
