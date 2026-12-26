package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

/**
 * A thing held up by its propellers, as one tick leaves it.
 *
 * @param feet  the spot under its middle that its feet would stand at, were it level
 * @param yaw   which way it faces, in degrees
 * @param going how it goes, every way, in centimetres a second
 * @param up    the way up through its back, one long: the way its propellers push
 */
public record Hovering(Spot feet, double yaw, Spot going, Spot up) {

    /** The way to its right, square to its back, one long. */
    public Spot right() {
        final double round = Math.toRadians(yaw);
        return up.cross(new Spot(Math.sin(round), 0, Math.cos(round))).unit();
    }

    /** The way ahead along its back, one long. */
    public Spot ahead() {
        return right().cross(up);
    }

    /** How far it leans from level, in degrees. */
    public double leans() {
        return Math.toDegrees(Math.acos(Math.clamp(up.up(), -1, 1)));
    }
}
