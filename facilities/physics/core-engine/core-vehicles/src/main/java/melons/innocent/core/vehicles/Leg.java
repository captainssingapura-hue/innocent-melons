package melons.innocent.core.vehicles;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.motion.Spot;

/**
 * A leg an aircraft stands on, with a wheel, or two beside one another, at its foot; or with several such pairs, one
 * behind another, which bear alike and give as one. In metres.
 *
 * @param at     the middle of its wheel, from the aircraft's own nought, as it stands on it
 * @param radius how large that is
 * @param stands how far it is pressed in as it stands
 * @param gives  how far it can be pressed in from there
 * @param steers whether the pedals steer it
 * @param brakes whether it has a brake
 * @param folds  how it folds away in the air, if it does
 * @param axles  where each of its axles is, how far before its middle
 * @param counters how far it is turned the other way in a sharp bend, going slowly, for its wheels not to be dragged
 *                 round: of how far one is turned that the pedals steer; nought, it is not
 */
public record Leg(Spot at, double radius, double stands, double gives, boolean steers, boolean brakes,
                  Optional<Folds> folds, List<Double> axles, double counters) {

    /** One that stays out. */
    public Leg(final Spot at, final double radius, final double stands, final double gives, final boolean steers,
               final boolean brakes) {
        this(at, radius, stands, gives, steers, brakes, Optional.empty(), List.of(0.0), 0);
    }

    public Leg {
        axles = List.copyOf(axles);
        if (!(radius > 0 && stands > 0 && gives > 0) || axles.isEmpty()) {
            throw new IllegalArgumentException("a leg has a wheel, and gives: " + radius + ", " + stands + ", "
                    + gives);
        }
    }

    /** The same, folding so. */
    public Leg folding(final Folds how) {
        return new Leg(at, radius, stands, gives, steers, brakes, Optional.of(how), axles, counters);
    }

    /** The same with its axles there. */
    public Leg axled(final Double... along) {
        return new Leg(at, radius, stands, gives, steers, brakes, folds, List.of(along), counters);
    }

    /** The same, turned the other way by that much of it. */
    public Leg countering(final double much) {
        return new Leg(at, radius, stands, gives, steers, brakes, folds, axles, much);
    }

    /** The same, all of it from {@code middle}. */
    public Leg from(final Spot middle) {
        return new Leg(at.minus(middle), radius, stands, gives, steers, brakes, folds.map(one -> one.from(middle)),
                axles, counters);
    }
}
