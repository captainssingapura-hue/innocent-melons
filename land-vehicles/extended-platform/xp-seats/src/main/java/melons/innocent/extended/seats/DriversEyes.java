package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A driver's eyes in a car or a truck, in its own frame: looking ahead or turned to either side, up or down; and turned
 * further than to the side, leant over to its middle, for them to look back between the seats and not at their
 * own head rest.
 *
 * @param ahead between their eyes as they look ahead
 */
public record DriversEyes(Vec3 ahead) {

    /** Where they are, turned {@code round} degrees to the right from looking ahead. */
    public Vec3 turned(final double round) {
        final double leant = Math.max(0, -Math.cos(Math.toRadians(round)));
        return new Vec3(ahead.x() * (1 - leant), ahead.y(), ahead.z());
    }

    /** The way they look, turned {@code round} degrees to the right and {@code down} degrees under level. */
    public Vec3 looking(final double round, final double down) {
        final double turn = Math.toRadians(round);
        final double under = Math.toRadians(down);
        return new Vec3(Math.sin(turn) * Math.cos(under), -Math.sin(under), Math.cos(turn) * Math.cos(under));
    }
}
