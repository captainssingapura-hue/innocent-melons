package melons.innocent.core.driving;

/**
 * The layer before any driving engine that makes held keys into an amount: a key held brings the amount toward all
 * the way at one rate, and let go back to nought at another; the two keys of a pair held together cancel. It is no
 * part of an engine, which is told only the amount.
 *
 * @param toward how fast a held key brings the amount toward one, a second
 * @param back   how fast it comes back to nought when nothing is held, a second
 */
public record Easing(double toward, double back) {

    public Easing {
        if (!(toward > 0 && back > 0)) {
            throw new IllegalArgumentException("an amount comes and goes at some pace: " + toward + ", " + back);
        }
    }

    /** As a rider leans a motorcycle from a key: all the way in 0.4 s, back upright in a quarter. */
    public Easing() {
        this(2.5, 4);
    }

    /**
     * The amount a tick on from {@code now}, {@code less} or {@code more} held, for {@code seconds}: minus one to one,
     * to the side of {@code more} as it is more.
     */
    public double eased(final double now, final boolean less, final boolean more, final double seconds) {
        final int asked = (more ? 1 : 0) - (less ? 1 : 0);
        if (asked == 0) {
            return now > 0 ? Math.max(0, now - back * seconds) : Math.min(0, now + back * seconds);
        }
        // turning from one side to the other comes back at the faster of the two
        final double rate = Math.signum(now) == -asked ? Math.max(toward, back) : toward;
        return Math.clamp(now + asked * rate * seconds, -1, 1);
    }

    /** The same for an amount that runs from nought to one, {@code held} or not. */
    public double eased(final double now, final boolean held, final double seconds) {
        return Math.clamp(held ? now + toward * seconds : now - back * seconds, 0, 1);
    }
}
