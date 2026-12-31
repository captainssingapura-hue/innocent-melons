package melons.innocent.core.flying;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;

/**
 * How an airship is to be pushed and turned for what it is told: fast enough, by pointing its nose up or down; slowly,
 * by its propellers. Let go in a wind it comes round into that, since only so can it stay where it is.
 *
 * @param craft it
 * @param now   it at that moment, over the ground
 * @param wind  how the air goes over the ground
 * @param heavy how heavy it is to hurry each of its ways, with the air that goes along
 * @param sinks how much heavier it is than what holds it up, in newtons
 * @param air   what the air does to it as it is: how it pushes it, in the world, and how it turns it, its own way
 * @param lifts how much harder it is lifted for each radian its nose is up, for each newton a square metre of the air's
 *              push
 * @param thick how heavy a cubic metre of the air is
 * @param high  how high it is over what is under it
 */
record Course(Craft craft, Moment now, Spot wind, Spot heavy, double sinks, Hull.Does air, double lifts, double thick,
              double high) {

    /** From how fast on it is lifted by its nose being up, in metres a second, and from how fast on fully. */
    private static final double BEGINS = 6;
    private static final double FULLY = 14;
    /** How far its nose may be up for the way it climbs, and besides, to be lifted harder, in radians. */
    private static final double CLIMBS = 0.35;
    private static final double MORE = 0.1;
    /** From how strong a wind on it comes round into it, in metres a second; and how quickly, a second. */
    private static final double WINDS = 1.5;
    private static final double ROUND = 0.25;
    /**
     * What holds it up points no further back than up; so slowly, to stop, its nose is brought up no further than this.
     */
    private static final double STOPS = 0.2;
    /** How quickly it is kept from rolling, a second. */
    private static final double STEADIES = 0.8;
    /** How quickly it goes back to its spot, a second, and how fast at the most. */
    private static final double BACK = 0.12;
    private static final double FAST = 3;
    /** So high over the ground it is to have stopped sinking, in metres, all but so fast. */
    private static final double SOFTLY = 0.4;
    private static final double SLOWLY = 0.45;
    /** Which is seen to only once it takes so much, in metres a second each second. */
    private static final double SLOWS = 0.15;

    /**
     * What is wanted.
     *
     * @param pushed how hard it is to be pushed, in the world, by its propellers
     * @param turned how hard it is to be turned beside what the air does, about its own ways
     * @param flies  how much of its steering is its fins', going as fast as it does: nought to one
     */
    record Wanted(Spot pushed, Spot turned, double flies) {
    }

    Wanted wanted(final Body body, final Computer computer, final Asked asked) {
        final Spot hurries = computer.hurried(now, asked);
        final double fast = body.goes().dot(body.way(new Spot(0, 0, 1)));
        final double flies = Math.clamp((fast - BEGINS) / (FULLY - BEGINS), 0, 1);
        final double up = Math.max(hurries.up(), slows() > SLOWS ? slows() : hurries.up());
        // all that holds it back is reckoned with here, and so not made up for besides
        final double ahead = hurries.dot(now.ahead()) - now.kept().makes().along();
        final Spot pushed = now.ahead().times(heavy.along() * ahead + 0.5 * thick * craft.drag()
                * fast * Math.abs(fast)).plus(new Spot(0, heavy.up() * up + sinks - air.pushed().up(), 0));
        return new Wanted(pushed, turned(body, nose(fast, flies, up) + (1 - flies) * Math.clamp(-heavy.along() * ahead
                / Math .max(1, Math.max(sinks, pushed.up())), 0, STOPS), round(computer, asked)), flies);
    }

    /** How hard it has to be slowed down, coming down, to touch the ground softly. */
    private double slows() {
        final double sinks = Math.max(SLOWLY, -now.moves().goes().up());
        return (sinks * sinks - SLOWLY * SLOWLY) / 2 / Math.max(SOFTLY, high - SOFTLY);
    }

    /** How far its nose is to be up. */
    private double nose(final double fast, final double flies, final double up) {
        final double climbs = now.moves().goes().up() + up / craft.nimble().rises();
        final double path = Math.clamp(Math.atan2(climbs, Math.max(BEGINS, fast)), -CLIMBS, CLIMBS);
        return flies * (path + Math.clamp((sinks + heavy.up() * up) / Math.max(1, 0.5 * thick * lifts * fast * fast),
                -MORE, MORE));
    }

    /** How fast it is to turn about, to the right. */
    private double round(final Computer computer, final Asked asked) {
        final double told = computer.helped().round().turns(now, asked);
        if (asked.ahead() != 0 || asked.aside() != 0 || asked.turns() != 0) {
            return told;
        }
        // back to its spot over the ground, however the air goes over that
        final Spot far = now.kept().there().map(there -> there.minus(now.moves().at())).orElse(new Spot(0, 0, 0));
        final Spot back = new Spot(far.across(), 0, far.along()).times(BACK);
        final Spot through = (back.length() > FAST ? back.unit().times(FAST) : back).minus(wind);
        // in still air it goes ahead or back to that, and only comes round to it from far off
        if (Math.hypot(wind.across(), wind.along()) < WINDS && Math.hypot(far.across(), far.along()) < craft.reach()) {
            return told;
        }
        final double off = Math.IEEEremainder(Math.atan2(through.across(), through.along()) - now.heading(), 2
                * Math.PI);
        return Math.clamp(ROUND * off, -craft.flown().turns(), craft.flown().turns());
    }

    /** What turns it so that its nose is so far up, and it goes round so fast, beside what the air does. */
    private Spot turned(final Body body, final double nose, final double round) {
        final double quick = craft.nimble().leans();
        final double up = Math.asin(Math.clamp(body.way(new Spot(0, 0, 1)).up(), -1, 1));
        final double tips = body.spins().dot(body.way(new Spot(1, 0, 0)));
        final double turns = body.spins().dot(body.way(new Spot(0, 1, 0)));
        return new Spot(craft.turning().across() * (quick * quick * (up - nose) - 2 * quick * tips) - air.turned()
                .across(), craft.turning().up() * craft.nimble().turns() * (round - turns) - air.turned().up(),
                        -craft.turning() .along() * STEADIES * body.spins().dot(body.way(new Spot(0, 0, 1))));
    }
}
