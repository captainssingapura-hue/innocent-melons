package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.WheelEnd;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.SpokedRim;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.List;

/**
 * Where a pickup's rear wheel is and how its end is made up, on the right, whichever axle holds it: how far
 * in from its middle its hub turns, its disc sits, it is bolted and its caliper is; and its brake and its hub.
 *
 * @param axle where the rear axle is along the frame, ahead of the front one: less than nought
 * @param ends how big what is at its ends is
 */
record RearWheel(double axle, WheelEndSize ends) {

    /** How far inboard of its hub's face its brake's disc is, and where its caliper is bolted. */
    private static final double DISC = 2.5;
    private static final double CALIPER = 14;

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
        return behind(DISC, 0, 0);
    }

    Vec3 face() {
        return behind(0, 0, 0);
    }

    /** Ahead of the axle, what holds the wheel being behind. */
    Vec3 caliper() {
        return caliper(-1, 1);
    }

    /** Where it is bolted, {@code up} over the wheel's middle, ahead of the axle ({@code way} 1) or behind it (-1). */
    Vec3 caliper(final double up, final int way) {
        return behind(CALIPER, up, way * ends.caliper());
    }

    /** The place {@code in} inboard of its hub's face. */
    private Vec3 behind(final double in, final double up, final double along) {
        return out(in - ends.face(), up, along);
    }

    /** What is called {@code part} on each side, as it goes round with that side's {@code wheel}. */
    List<Spinning> turning(final String part, final String wheel) {
        final Vec3 right = middle();
        final Vec3 across = new Vec3(1, 0, 0);
        return List.of(new Spinning("right " + part, new Hinge(right, across), "right " + wheel, 1),
                new Spinning("left " + part, new Hinge(new Vec3(-right.x(), right.y(), right.z()), across),
                        "left " + wheel, 1));
    }

    /** The rim its tyre is on, its centre as big as its studs need. */
    Rim rim(final Shapes shapes) {
        return rim(shapes, 0);
    }

    /** The same with a hole through its centre {@code bore} round, for what stands out of the hub. */
    Rim rim(final Shapes shapes, final double bore) {
        return new SpokedRim(shapes, ends.centre(), bore, ends.spokes());
    }

    VentedBrake brake() {
        return ends.brake();
    }

    /** What is at its end, held as {@code points} says. */
    Corner corner(final WheelEnd points, final Rim rim, final Shapes shapes) {
        return new Corner(points, shapes, rim.inside(size()), brake(), ends.hub());
    }
}
