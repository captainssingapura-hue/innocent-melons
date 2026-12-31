package melons.innocent.core.onboard;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.motion.Spot;

/**
 * How an aircraft far too high over where it is to come down gets lower: round it in circles, going ahead all the
 * while. Straight down so quickly it would sink into its own wash, which holds nothing up.
 */
record Circles() {

    /** How far off they go round, in metres, and how fast, in metres a second. */
    private static final double ROUND = 130;
    static final double FAST = 16;
    /** They begin so near, so much too high; and end so low over it, or so near what they go over, in metres. */
    private static final double NEAR = 350;
    private static final double HIGH = 90;
    private static final double LOW = 60;
    private static final double CLOSE = 8;
    /** How long it takes to have looked all round, in seconds. */
    private static final double SEEN = 2;
    /** How much it turns in or out, that much too far off or near. */
    private static final double KEEPS = 0.7;

    /** Whether they are called for, the ground where {@code trip} ends being so {@code low}. */
    boolean begin(final Trip trip, final Flight now, final double low) {
        return trip.clearing().found() && off(trip, now).length() < NEAR && now.nought().up() - low > HIGH;
    }

    /** Whether it is as low as they bring it. */
    boolean end(final Trip trip, final Flight now, final double low) {
        final double high = now.nought().up();
        return high - low < LOW || trip.since() > SEEN && high - trip.sweep().high() < CLOSE;
    }

    /** Which way it points on them, to the right of the way along: with the spot on its right. */
    double way(final Trip trip, final Flight now) {
        final Spot off = off(trip, now);
        final double out = Math.clamp((off.length() - ROUND) / ROUND, -1, 1);
        return Math.atan2(off.across(), off.along()) - Math.PI / 2 + KEEPS * out;
    }

    /** The spot so far {@code on} along them from where it is, in metres; at its own height. */
    Spot ahead(final Trip trip, final Flight now, final double on) {
        final Spot off = off(trip, now);
        final double round = Math.atan2(-off.across(), -off.along()) + on / ROUND;
        final Spot from = trip.to();
        return new Spot(from.across() + ROUND * Math.sin(round), now.nought().up(), from.along() + ROUND * Math.cos(
                round));
    }

    private Spot off(final Trip trip, final Flight now) {
        final Spot off = trip.to().minus(now.nought());
        return new Spot(off.across(), 0, off.along());
    }
}
