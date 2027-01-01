package melons.innocent.core.onboard;

import java.util.OptionalDouble;

/**
 * Where the controls stand for an aeroplane to go on as it is to with nothing asked of it, as that has been found out
 * on the way.
 *
 * @param pitch the stick to and fro
 * @param roll  and to either side
 * @param yaw   the pedals
 * @param power the power
 * @param went  how steeply it went up a moment ago, in radians; nothing, before it is flown
 * @param slowing how it slows along the ground
 */
public record Trims(double pitch, double roll, double yaw, double power, OptionalDouble went,
                    Slowing slowing) {

    public Trims(final double pitch, final double roll, final double yaw, final double power) {
        this(pitch, roll, yaw, power, OptionalDouble.empty(), new Slowing());
    }

    /** Nothing found out yet: half the power is a good guess. */
    public Trims() {
        this(0, 0, 0, 0.5);
    }

    /** The same, with so much power. */
    Trims powered(final double other) {
        return new Trims(pitch, roll, yaw, other, went, slowing);
    }

    /** The same, it having gone up so steeply. */
    Trims gone(final double path) {
        return new Trims(pitch, roll, yaw, power, OptionalDouble.of(path), slowing);
    }

    /** The same, it slowing so. */
    Trims slowed(final Slowing other) {
        return new Trims(pitch, roll, yaw, power, went, other);
    }
}
