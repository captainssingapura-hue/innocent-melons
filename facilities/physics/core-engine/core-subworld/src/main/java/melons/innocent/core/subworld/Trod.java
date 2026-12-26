package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

/**
 * A walker on its feet: where its feet are, and how it is going over the ground, in centimetres a second. Its feet
 * are on its surface; it goes along it, and never up or down but as the surface does.
 *
 * @param feet  where its feet are
 * @param going how it is going, across and along
 */
public record Trod(Spot feet, Spot going) {

    /** Standing still with its feet at {@code feet}. */
    public Trod(final Spot feet) {
        this(feet, new Spot(0, 0, 0));
    }

    /** How fast it is going over the ground. */
    public double speed() {
        return Math.hypot(going.across(), going.along());
    }
}
