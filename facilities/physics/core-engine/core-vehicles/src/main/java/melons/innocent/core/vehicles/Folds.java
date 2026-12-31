package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

/**
 * How a leg that is not left out in the air folds away.
 *
 * @param hinge what it turns about, in metres, as the leg's wheel is said
 * @param about which way that lies, one long: turned to the right about it, the leg goes up
 * @param round how far it turns, in radians
 * @param drag  how large a plate holds the aircraft back as much as the leg does, let down, in square metres
 */
public record Folds(Spot hinge, Spot about, double round, double drag) {

    public Folds {
        if (!(round > 0 && drag >= 0)) {
            throw new IllegalArgumentException("it folds some way: " + round + ", " + drag);
        }
    }

    /** The same, all of it from {@code middle}. */
    public Folds from(final Spot middle) {
        return new Folds(hinge.minus(middle), about, round, drag);
    }
}
