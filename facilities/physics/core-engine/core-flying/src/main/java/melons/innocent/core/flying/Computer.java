package melons.innocent.core.flying;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Flown;

/**
 * What keeps an aircraft upright on its rotors, as whoever flies one could not: from how it is to go, which way it is
 * to lean and how hard it is to be lifted; from how it leans, how it is to be turned; and from both, what each rotor
 * does. It keeps nothing: handed the same, it wants the same.
 *
 * @param craft what it flies
 * @param pull  how hard the world pulls
 * @param most  how hard its rotors can be counted on to lift, for each kilogram: with less power, less
 */
record Computer(Craft craft, double pull, double most) {

    /** How quickly it comes to go as it is told along the ground, and up and down, a second. */
    private static final double GOES = 0.9;
    private static final double RISES = 2;
    /** How hard it is made to rise or sink for that at the most, in metres a second each second. */
    private static final double HARD = 2.5;
    /** How quickly it is brought to lean as it is to, and to turn as fast, a second. */
    private static final double QUICK = 4.5;
    private static final double TURNS = 2;
    /** How fast it comes down at the most as it is about to stand, and how much faster for each metre over that. */
    private static final double SOFTLY = 0.45;
    private static final double SOFTER = 0.5;

    /**
     * What it wants of the rotors.
     *
     * @param lifts how hard they are to lift together
     * @param turns how hard they are to turn it, about each of its own ways
     */
    record Wants(double lifts, Spot turns) {
    }

    /** What it wants, {@code body} so high over what is under it and told {@code asked}. */
    Wants wants(final Body body, final Asked asked, final double high) {
        final Spot over = body.way(new Spot(0, 1, 0));
        final Spot hurries = hurries(body, asked, high);
        // what there is goes to holding it up first, and what is left of that to going anywhere
        final Spot all = new Spot(hurries.across(), Math.clamp(hurries.up() + pull, 0, most), hurries.along());
        final double level = Math.hypot(all.across(), all.along());
        final double leans = Math.min(Math.tan(craft.flown().leans()) * all.up(), Math.sqrt(most * most - all.up()
                * all.up()));
        final double less = level > leans ? leans / level : 1;
        final Spot to = new Spot(all.across() * less, Math.max(1e-3, all.up()), all.along() * less);
        final double lifts = craft.mass() * Math.max(0, to.dot(over));
        return new Wants(lifts, turned(body, over, to.unit(), asked.turns() * craft.flown().turns()));
    }

    /** How it is to go faster, or slower, to go as it is told: what the air holds it back with made up for. */
    private Spot hurries(final Body body, final Asked asked, final double high) {
        final Flown flown = craft.flown();
        final Spot nose = body.way(new Spot(0, 0, 1));
        final double far = Math.max(1e-6, Math.hypot(nose.across(), nose.along()));
        final Spot ahead = new Spot(nose.across() / far, 0, nose.along() / far);
        final Spot right = new Spot(ahead.along(), 0, -ahead.across());
        final double up = asked.climbs() * (asked.climbs() > 0 ? flown.climbs() : flown.sinks());
        final Spot to = ahead.times(asked.ahead() * (asked.ahead() > 0 ? flown.ahead() : flown.back())).plus(right
                .times(asked.aside() * flown.aside()));
        final Spot goes = body.goes();
        final double holds = 0.5 * Craft.AIR * craft.drag() * goes.length() / craft.mass();
        return new Spot(GOES * (to.across() - goes.across()) + holds * goes.across(), Math.clamp(RISES * (Math.max(up,
                -SOFTLY - SOFTER * high) - goes.up()), -HARD, HARD) + holds * goes.up(), GOES * (to.along() - goes
                        .along()) + holds * goes.along());
    }

    /** What turns it so that its top comes to be {@code to}, and it goes round as fast as {@code round} says. */
    private Spot turned(final Body body, final Spot over, final Spot to, final double round) {
        final Spot axis = over.cross(to);
        final double off = Math.atan2(axis.length(), over.dot(to));
        final Spot about = axis.length() < 1e-9 ? new Spot(0, 0, 0) : axis.unit().times(off);
        final Spot spins = body.spins();
        final double turns = spins.dot(over);
        final Spot tips = spins.minus(over.times(turns));
        final Spot gathers = about.times(QUICK * QUICK).minus(tips.times(2 * QUICK)).plus(over.times(TURNS * (round
                - turns)));
        final Spot own = new Spot(gathers.dot(body.way(new Spot(1, 0, 0))), gathers.dot(over), gathers.dot(body.way(new
                Spot(0, 0, 1))));
        return new Spot(own.across() * craft.turning().across(), own.up() * craft.turning().up(), own.along() * craft
                .turning().along());
    }
}
