package melons.innocent.extended.controls;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What a vehicle is steered by, said as figures, in the frame of whatever it is in, in centimetres, as if the driver
 * sat on the right ({@link OnTheLeft}).
 *
 * @param middle the middle of its wheel's rim
 * @param tilt   how far the wheel is tipped up from level toward the driver, in degrees
 * @param wheel  its wheel
 * @param column what that is on
 */
public record SteeringLines(Vec3 middle, double tilt, WheelLines wheel, ColumnLines column) {

    /** The place {@code down} the shaft from the wheel's middle, {@code out} and {@code ahead} square to it. */
    public Vec3 at(final double out, final double down, final double ahead) {
        final double turn = Math.toRadians(tilt);
        return middle.plus(new Vec3(out, ahead * Math.sin(turn) - down * Math.cos(turn),
                ahead * Math.cos(turn) + down * Math.sin(turn)));
    }
}
