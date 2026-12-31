package melons.innocent.core.flying;

import melons.innocent.core.motion.Spot;

/**
 * Large rotors that are kept turning at one speed, at a moment: how hard what turns them is to turn them, and what the
 * aircraft can be let do with them turning as they do.
 *
 * @param turns how fast they turn, a second
 * @param kept  how fast they are to
 * @param heavy how hard they are to get turning
 * @param drags how hard the air turns them, in newton metres: less than nothing, it holds them back
 */
record Governed(double turns, double kept, double heavy, double drags) {

    /** How quickly what turns them brings them back to their speed, a second. */
    private static final double QUICK = 2;
    /** From what share of that speed on they can be counted on to lift at all, and from what share on fully. */
    private static final double SLOW = 0.9;
    private static final double RIGHT = 0.99;
    /** Below what share of it the aircraft is let lean less and less to go faster, and till what. */
    private static final double TIRES = 0.995;
    private static final double TIRED = 0.96;
    /** And to go slower, which drives them, from what share on, and till what; and how far ahead that is seen. */
    private static final double FAST = 1.005;
    private static final double RUNS = 1.06;
    private static final double SEEN = 0.8;
    /** With no power, till what they may be let run for a moment. */
    private static final double FLARED = 1.14;
    /**
     * How fast the air may come up through one, as a share of its tips' speed, for the aircraft leaning back: more than
     * that lifts harder than it weighs, however far its blades are let down.
     */
    private static final double THROUGH = 0.045;
    /** With no power, how much of what it weighs it lifts more or less for how fast they turn, and gains on that. */
    private static final double SAVES = 2.5;
    private static final double AHEAD = 10;
    /** Lower than this it no longer saves itself, in metres. */
    private static final double LOW = 6;
    /** Slower than this, a second, nothing turning them, they are braked, this hard, in newton metres. */
    private static final double BRAKED = 8;
    private static final double BRAKES = 6_000;

    /**
     * How far {@code craft} may lean, one of them reaching so far and going as {@code goes} says. With no power,
     * leaning
     * back is what stops it, and what they turn faster by then holds it up: it is held only from their running away.
     */
    Lifting.Leans leans(final Craft craft, final Supply supply, final Spot goes, final double reach) {
        final double share = turns / kept;
        final double soon = share + SEEN * Math.max(0, drags) / heavy / kept;
        final double ahead = Math.clamp((share - TIRED) / (TIRES - TIRED), 0, 1);
        if (supply.steady() <= 0) {
            return new Lifting.Leans(ahead, Math.clamp((FLARED - soon) / (FLARED - FAST), 0, 1));
        }
        return new Lifting.Leans(ahead, Math.min(backs(craft, goes, reach), Math.clamp((RUNS - soon) / (RUNS - FAST), 0,
                1)));
    }

    /** How much of how far it may lean it may lean back, going as fast as it does. */
    private double backs(final Craft craft, final Spot goes, final double reach) {
        final double past = new Spot(goes.across(), 0, goes.along()).length();
        final double through = THROUGH * kept * reach + goes.up();
        final double leans = Math.asin(Math.clamp(through / Math.max(1, past), 0, 1));
        return Math.min(1, Math.tan(Math.min(leans, craft.flown().leans())) / Math.tan(craft.flown().leans()));
    }

    /**
     * How hard they can be counted on to lift what weighs {@code weighs}, so {@code high}, their blades good for
     * {@code stalls}. Those are let down as they turn too slowly, however much power there is. With none, they are let
     * down as far as keeps the air coming up through them turning them, till the aircraft is low: what they turn with
     * is spent on coming down softly.
     */
    double most(final Supply supply, final double high, final double weighs, final double stalls) {
        final double share = turns / kept;
        if (supply.steady() > 0 || high < LOW) {
            return Math.clamp((share - SLOW) / (RIGHT - SLOW), high < LOW ? 0.8 : 0, 1) * stalls;
        }
        final double quickens = drags / heavy / kept;
        return Math.clamp(1 + SAVES * (share - 1) + AHEAD * quickens, 0.2, 1.6) * weighs;
    }

    /** How hard they are to be turned, no harder than {@code most}. */
    double wrings(final double most) {
        return Math.clamp(heavy * QUICK * (kept - turns) - drags, 0, most);
    }

    /** How fast they turn, turned so hard for {@code seconds}: braked, where the aircraft {@code stands} unpowered. */
    double on(final double given, final boolean stands, final double seconds) {
        final double brakes = stands && given == 0 && turns < BRAKED ? BRAKES : 0;
        return Math.max(0, turns + (given + drags - brakes) / heavy * seconds);
    }
}
