package melons.innocent.core.flying;

import melons.innocent.core.free.Moves;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Flown;

/**
 * An aircraft at a moment, as whatever helps whoever flies it sees it.
 *
 * @param craft what it is
 * @param moves where it is and how it goes
 * @param kept  what is kept in mind from tick to tick
 * @param high  how high it is over what is under it, as far as that is looked for
 * @param pull  how hard the world pulls
 * @param borne what is known of what hangs from its hook
 */
public record Moment(Craft craft, Moves moves, Kept kept, double high, double pull, Borne borne) {

    /** From how much slower than it is let go it is let go faster less and less, in metres a second. */
    private static final double NEAR = 5;

    /** One that bears nothing. */
    public Moment(final Craft craft, final Moves moves, final Kept kept, final double high, final double pull) {
        this(craft, moves, kept, high, pull, new Borne());
    }

    /** {@code now}, going as {@code moves} says; what hangs from it is under it, and so is what that comes down on. */
    Moment(final Flight now, final Moves moves, final Kept kept, final double high) {
        this(now.craft(), moves, kept, now.slung().filter(one -> one.hangs(now.gravity())).map(one -> Math.min(one
                .high(), high)).orElse(high), now.gravity(), now.slung().filter(one -> one.hangs(now.gravity())).map(
                        one -> new Borne(one, now)).orElseGet(
                        Borne::new));
    }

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

    /**
     * How much of what it is {@code asked} to its right and ahead is left to it: all of it, till it goes nearly as
     * fast that way as it is let go, and then less and less.
     */
    Spot left(final Asked asked) {
        final Flown flown = craft.flown();
        final double ahead = level().dot(ahead());
        final double aside = level().dot(right());
        return new Spot(asked.aside() * Math.clamp((flown.aside() - Math.signum(asked.aside()) * aside) / NEAR, 0, 1),
                0, asked.ahead() * Math.clamp((asked.ahead() > 0 ? flown.ahead() - ahead : flown.back() + ahead) / NEAR,
                        0, 1));
    }

    /** How it goes over the ground. */
    public Spot level() {
        return new Spot(moves.goes().across(), 0, moves.goes().along());
    }
}
