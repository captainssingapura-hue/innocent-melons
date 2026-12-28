package melons.innocent.extended.controls;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;

/**
 * How a steering wheel turns with the road wheels, in the frame of whatever it is in: it, its pad and its shaft about
 * the shaft's own middle, so many times as far as those are turned; the column, its case and its levers stay.
 *
 * @param middle the middle of its wheel's rim
 * @param toward the way its shaft points, up toward the driver, one long
 * @param gears  how many degrees it turns for each the road wheels do
 */
public record HandWheel(Vec3 middle, Vec3 toward, double gears) {

    /** One made as {@code lines} say, on the side they say it. */
    public HandWheel(final SteeringLines lines, final double gears) {
        this(lines.middle(), lines.at(0, -1, 0).minus(lines.middle()), gears);
    }

    /** The same for a driver on the left. */
    public HandWheel onTheLeft() {
        final OnTheLeft left = new OnTheLeft();
        return new HandWheel(left.of(middle), left.of(toward), gears);
    }

    /** Whether {@code part} turns with it. */
    public boolean turns(final Part part) {
        return part.group() == Group.STEERING && (part.is(new ControlParts.SteeringWheelRim())
                || part.is(new ControlParts.SteeringWheelSpokes()) || part.is(new ControlParts.HornPad())
                || part.is(new ControlParts.SteeringShaft()));
    }

    /** How far what turns with it has moved, the road wheels turned {@code steer} degrees to the right. */
    public Mat4 turned(final double steer) {
        // a matrix is said by its rows, which are the ways turned back
        final double way = -Math.toRadians(steer * gears);
        return new Mat4(middle).times(new Mat4(round(new Vec3(1, 0, 0), way), round(new Vec3(0, 1, 0), way),
                round(new Vec3(0, 0, 1), way))).times(new Mat4(middle.times(-1)));
    }

    /** {@code v} turned {@code way} radians about the shaft, clockwise as its driver sees it. */
    private Vec3 round(final Vec3 v, final double way) {
        return v.times(Math.cos(way)).plus(toward.cross(v).times(Math.sin(way)))
                .plus(toward.times(toward.dot(v) * (1 - Math.cos(way))));
    }
}
