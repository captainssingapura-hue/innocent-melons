package melons.innocent.core.onboard;

import melons.innocent.core.motion.Spot;

/**
 * The looking for a spot to come down on, level, dry and with nothing on it: about one, further and further out, a few
 * spots a tick.
 *
 * @param about where, in metres
 * @param tried how many have been looked at
 * @param found whether the last of them will do
 */
public record Clearing(Spot about, int tried, boolean found) {

    /** How far out the spots go, by how many there have been, in metres; and how far round from one to the next. */
    private static final double OUT = 7;
    private static final double ROUND = 2.39996;
    /** How many are looked at round one, and by how much of how far off they are one may be higher than another. */
    private static final int SIDES = 8;
    private static final double SLOPES = 0.1;
    /** How much room there is to be round it besides, in metres. */
    private static final double ROOM = 3;

    /** Begun about there. */
    Clearing(final Spot about) {
        this(about, 0, false);
    }

    /** The one looked at last; none yet, the one it is about. */
    Spot at() {
        final int number = Math.max(0, tried - 1);
        final double off = OUT * Math.sqrt(number);
        return about.plus(new Spot(off * Math.sin(ROUND * number), 0, off * Math.cos(ROUND * number)));
    }

    /** So many more looked at, or till one is found. */
    Clearing looked(final Lookout sees, final double reach, final int many) {
        Clearing now = this;
        for (int k = 0; k < many && !now.found; k++) {
            now = now.looked(sees, reach);
        }
        return now;
    }

    /** One more looked at, by {@code sees}, for what reaches so far; as it is, once one was found. */
    Clearing looked(final Lookout sees, final double reach) {
        if (found) {
            return this;
        }
        final Clearing next = new Clearing(about, tried + 1, false);
        return next.does(sees, reach) ? new Clearing(about, tried + 1, true) : next;
    }

    private boolean does(final Lookout sees, final double reach) {
        final Spot at = at();
        if (!sees.clear(at)) {
            return false;
        }
        final double high = sees.tops(at);
        for (int side = 0; side < 2 * SIDES; side++) {
            final double off = side < SIDES ? reach / 2 : reach + ROOM;
            final double round = 2 * Math.PI * side / SIDES;
            final Spot beside = at.plus(new Spot(off * Math.sin(round), 0, off * Math.cos(round)));
            if (!sees.clear(beside) || Math.abs(sees.tops(beside) - high) > SLOPES * off) {
                return false;
            }
        }
        return true;
    }
}
