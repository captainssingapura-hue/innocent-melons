package melons.innocent.core.flying;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;

/**
 * How what has rotors that swivel, and wings, is to be flown at a moment, standing in the air, flying on its wings or
 * anywhere between: how far its nose is to be up, how hard its rotors are to pull and how far its pods are to be
 * turned. All of it is worked out one way. It is wanted to be pushed so; its wings do of that what they can, the
 * steeper the more; and its nose is brought to where what is left lies the way its rotors pull. The pods go where that
 * nose would be as whoever sits in it likes it, but no further than is safe going so fast.
 *
 * @param craft  it
 * @param by     how it is moved
 * @param now    it at that moment, over the ground
 * @param supply what its rotors have their power from
 * @param most   how hard those can be counted on to pull
 * @param half   half of how heavy a cubic metre of the air is
 */
record Between(Craft craft, MovedBy.Swivelled by, Moment now, Supply supply, double most, double half) {

    /** How hard it gathers speed at the most, and slows down, in metres a second each second. */
    private static final double GATHERS = 2.6;
    private static final double SLOWS = 1.7;
    /** From how fast on its wings are flown by at all, and from how fast on fully, in metres a second. */
    private static final double BEGINS = 15;
    private static final double FULLY = 40;
    /** How steeply its wings like to meet the air, how steeply they may, and how little, in radians. */
    private static final double LIKES = 0.1;
    private static final double STEEP = 0.19;
    private static final double FLAT = -0.12;
    /** How far its nose may be up and down, standing in the air; and at all. */
    private static final double UP = 0.2;
    private static final double DOWN = -0.17;
    private static final double EVER = 0.45;
    /** How far it leans at the most in a bend, going slowly. */
    private static final double BANKS = 0.4;
    /** Its pods are no further ahead than this going slower than that, and may be all the way from so fast on. */
    private static final double LEAST = 1.3;
    private static final double SLOW = 15;
    private static final double QUICK = 62;
    /** And may be all the way up no faster than this, and not at all from so fast on. */
    private static final double TILL = 52;
    private static final double NEVER = 98;
    /** How much of its power goes to getting it along. */
    private static final double DOES = 0.8;
    private static final int HALVES = 24;

    /**
     * What it comes to.
     *
     * @param wants what is wanted of its rotors, and to turn it
     * @param pods  how far its pods are to be turned up from ahead
     */
    record Does(Computer.Wants wants, double pods) {
    }

    /**
     * What is wanted, seen from its right: how hard it is to be pushed beside what its wings do as it is, ahead and up
     * as it leans; how fast it goes through the air so; how far its nose is up; and how much harder its wings push it
     * for each radian that is more.
     */
    private record Seen(double ahead, double up, double goes, double climbs, double nose, double more) {

        private double fast() {
            return Math.hypot(goes, climbs);
        }

        /** What is left for its rotors to push it with, its nose so far up. */
        private double leftAhead(final double to) {
            return ahead + (to - nose) * more * climbs / Math.max(1, fast());
        }

        private double leftUp(final double to) {
            return up - (to - nose) * more * goes / Math.max(1, fast());
        }

        /** How far that lies ahead of where its rotors point, turned so far up from its nose. */
        private double off(final double to, final double pods) {
            return leftUp(to) * Math.cos(to + pods) - leftAhead(to) * Math.sin(to + pods);
        }

        private double along(final double to, final double pods) {
            return leftUp(to) * Math.sin(to + pods) + leftAhead(to) * Math.cos(to + pods);
        }
    }

    /**
     * What it comes to for {@code body}, its wings pushing it with {@code wings}, wanted to go so much faster and to
     * turn about as fast as {@code round} says.
     */
    Does does(final Body body, final Spot wings, final Spot hurries, final double round) {
        final Spot goes = body.goes();
        final Spot ahead = now.ahead();
        final double fast = goes.dot(ahead);
        final double flies = Math.clamp((fast - BEGINS) / (FULLY - BEGINS), 0, 1);
        final double gathers = Math.min(GATHERS, supply.steady() * DOES / craft.mass() / Math.max(20, fast));
        final double up = now.pull() + hurries.up();
        final double banks = BANKS + (Math.max(BANKS, craft.flown().banks()) - BANKS) * flies;
        final double leans = Math.clamp(Math.atan2(hurries.dot(now.right()), Math.max(1, up)), -banks, banks);
        final Spot over = new Spot(0, Math.cos(leans), 0).plus(now.right().times(Math.sin(leans)));
        // held up as it leans, whatever that turns it aside with
        final Spot wanted = ahead.times(Math.clamp(hurries.dot(ahead), -SLOWS, gathers)).plus(over.times(up / Math.cos(
                leans))).times(craft.mass()).plus(goes.times(half * craft.drag() * goes.length())).minus(wings);
        final Spot nose = body.way(new Spot(0, 0, 1));
        final Seen seen = new Seen(wanted.dot(ahead), wanted.dot(over), fast, goes.dot(over), Math.atan2(nose.dot(over),
                nose.dot(ahead)), half * goes.dot(goes) * by.lifts());
        final double path = flies * Math.atan2(seen.climbs(), Math.max(BEGINS, fast));
        final double to = nosed(seen, path, flies);
        final double pulls = Math.clamp(seen.along(to, by.up()), 0, most);
        return new Does(new Computer.Wants(pulls, turned(body, over.times(Math.cos(to)).minus(ahead.times(Math.sin(
                to))), round)), pods(seen, Math.clamp(path + LIKES * flies, -EVER, EVER), fast));
    }

    /** How far its nose is to be up, so that its rotors pull the way they are to. */
    private double nosed(final Seen seen, final double path, final double flies) {
        double low = Math.max(-EVER, DOWN + (path + FLAT - DOWN) * flies);
        double high = Math.min(EVER, UP + (path + STEEP - UP) * flies);
        for (int half = 0; half < HALVES; half++) {
            final double between = (low + high) / 2;
            if (seen.off(between, by.up()) > 0) {
                low = between;
            } else {
                high = between;
            }
        }
        return (low + high) / 2;
    }

    /** How far its pods are to be turned up, its nose to be so far up and it going so fast. */
    private double pods(final Seen seen, final double nose, final double fast) {
        final double to = Math.atan2(Math.max(0, seen.leftUp(nose)), seen.leftAhead(nose)) - nose;
        final double least = LEAST * Math.clamp((QUICK - fast) / (QUICK - SLOW), 0, 1);
        return Math.clamp(to, least, Math.max(least, by.tilts() * Math.clamp((NEVER - fast) / (NEVER - TILL), 0, 1)));
    }

    /** What turns it so that its top comes to face {@code to}, going round as it does. */
    private Spot turned(final Body body, final Spot to, final double round) {
        final double quick = craft.nimble().leans();
        final Spot over = body.way(new Spot(0, 1, 0));
        final Spot axis = over.cross(to);
        final Spot about = axis.length() < 1e-9 ? new Spot(0, 0, 0) : axis.unit().times(Math.atan2(axis.length(), over
                .dot(to)));
        final Spot spins = body.spins().minus(new Spot(0, round, 0));
        final double turns = spins.dot(over);
        final Spot gathers = about.times(quick * quick).minus(spins.minus(over.times(turns)).times(2 * quick)).minus(
                over.times(craft.nimble().turns() * turns));
        return new Spot(gathers.dot(body.way(new Spot(1, 0, 0))) * craft.turning().across(), gathers.dot(over) * craft
                .turning().up(), gathers.dot(body.way(new Spot(0, 0, 1))) * craft.turning().along());
    }
}
