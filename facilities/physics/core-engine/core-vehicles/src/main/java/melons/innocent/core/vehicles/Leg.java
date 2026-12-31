package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

/**
 * A leg an aircraft stands on, with a wheel, or two beside one another, at its foot. In metres.
 *
 * @param at     the middle of its wheel, from the aircraft's own nought, as it stands on it
 * @param radius how large that is
 * @param stands how far it is pressed in as it stands
 * @param gives  how far it can be pressed in from there
 * @param steers whether the pedals steer it
 * @param brakes whether it has a brake
 */
public record Leg(Spot at, double radius, double stands, double gives, boolean steers, boolean brakes) {

    public Leg {
        if (!(radius > 0 && stands > 0 && gives > 0)) {
            throw new IllegalArgumentException("a leg has a wheel, and gives: " + radius + ", " + stands + ", "
                    + gives);
        }
    }
}
