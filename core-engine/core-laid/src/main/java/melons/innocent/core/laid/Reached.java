package melons.innocent.core.laid;

import melons.innocent.core.motion.Spot;

/**
 * How far a solid laid along a line reaches, found once when it is made: the furthest it is from where its frame
 * begins, and the least and the most it is across, up and along. A spot outside those is in no part of it, which
 * is told by six comparisons before its line is asked anything.
 *
 * @param far   the furthest it reaches from where its frame begins
 * @param least the least it is across, up and along
 * @param most  the most
 */
public record Reached(double far, Spot least, Spot most) {

    /** Whether {@code spot} is between the least and the most it is, every way. */
    boolean holds(final Spot spot) {
        return over(spot) && spot.up() >= least.up() && spot.up() <= most.up();
    }

    /** Whether {@code spot} is over or under some part of where it reaches, seen from above. */
    boolean over(final Spot spot) {
        return spot.across() >= least.across() && spot.across() <= most.across()
                && spot.along() >= least.along() && spot.along() <= most.along();
    }
}
