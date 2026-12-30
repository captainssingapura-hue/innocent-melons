package melons.innocent.core.flying;

import melons.innocent.core.free.Moves;
import melons.innocent.core.motion.Spot;

/**
 * An aircraft at a moment, as whatever helps whoever flies it sees it.
 *
 * @param craft what it is
 * @param moves where it is and how it goes
 * @param kept  what is kept in mind from tick to tick
 * @param high  how high it is over what is under it, as far as that is looked for
 * @param pull  how hard the world pulls
 */
public record Moment(Craft craft, Moves moves, Kept kept, double high, double pull) {

    /** Which way it points over the ground, one long. */
    public Spot ahead() {
        final Spot nose = moves.turned().turned(new Spot(0, 0, 1));
        final double far = Math.max(1e-6, Math.hypot(nose.across(), nose.along()));
        return new Spot(nose.across() / far, 0, nose.along() / far);
    }

    /** And which way its right is. */
    public Spot right() {
        final Spot ahead = ahead();
        return new Spot(ahead.along(), 0, -ahead.across());
    }

    /** Which way it points, in radians to the right of the way along. */
    public double heading() {
        return Math.atan2(ahead().across(), ahead().along());
    }

    /** How fast the way it points goes round to its right, in radians a second: rolling alone turns it nowhere. */
    public double round() {
        final Spot nose = moves.turned().turned(new Spot(0, 0, 1));
        final Spot moved = moves.spins().cross(nose);
        final double far = Math.max(1e-6, Math.hypot(nose.across(), nose.along()));
        return moved.dot(right()) / far;
    }

    /** How it goes over the ground. */
    public Spot level() {
        return new Spot(moves.goes().across(), 0, moves.goes().along());
    }
}
