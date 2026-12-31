package melons.innocent.core.flying;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;

/**
 * What lifts itself by rotors going along the ground on its wheels: its rotors carry some of its weight and are tilted
 * the way it is to go, and turn it about; to go slower, its wheels are braked. By how it is asked to go, as in the
 * air, only slowly.
 *
 * @param craft it
 * @param asked what it is told
 */
record Rolling(Craft craft, Asked asked) {

    /** How fast it goes along the ground at the most, in metres a second, and back; how fast it is turned about. */
    private static final double AHEAD = 8;
    private static final double BACK = 2;
    private static final double TURNS = 0.6;
    /** And how hard it goes round a bend at the most, so as not to tip, in metres a second each second. */
    private static final double BEND = 1.3;
    /** How much of its weight its rotors carry, and how much more for turning about, which
     * they do by lifting: as long as it goes slower than this, for it stands the firmer the less they carry. */
    private static final double CARRIES = 0.35;
    private static final double ABOUT = 0.25;
    private static final double SLOW = 3;
    /** How quickly it comes to how it is told to go, a second; how far its rotors are tilted for that at the most. */
    private static final double COMES = 0.8;
    private static final double TILTS = 0.2;
    /** So much too fast, in metres a second, it is braked as hard as may be while it rolls, which is so hard. */
    private static final double FAST = 2;
    private static final double EASY = 0.45;
    /** How hard its wheel on the inside of a bend is, for it to turn that way. */
    private static final double INNER = 0.7;
    /** Slower than this it is held as hard as its brakes hold. */
    private static final double STOPS = 0.4;

    /** Whether it is to roll. */
    boolean rolls(final Supply supply) {
        return !craft.legs().isEmpty() && !(craft.by() instanceof MovedBy.Floating) && asked.climbs() <= 0 && (asked.ahead() != 0 || asked.turns() != 0) && supply
                .steady() > 0;
    }

    private double to() {
        return asked.ahead() * (asked.ahead() > 0 ? AHEAD : BACK);
    }

    private double carries(final double goes) {
        return CARRIES + ABOUT * Math.abs(asked.turns()) * Math.max(0, 1 - Math.abs(goes) / SLOW);
    }

    private double goes(final Body body) {
        return body.goes().dot(body.way(new Spot(0, 0, 1)));
    }

    /** How its wheels are braked: let go, till it stands; too fast, till it is not; and one side alone, to turn it. */
    Controls braked(final Body body, final boolean rolls) {
        final double slows = brakes(body, rolls);
        final double turns = rolls ? late(body) : 0;
        return slows > INNER * Math.abs(turns) ? new Controls(0, 0, 0, 0, 0, slows) : new Controls(0, 0, Math.signum(
                turns), 0, 0, INNER * Math.abs(turns));
    }

    /** How much it falls short of turning as fast as it is told, of that: to the right, or, less than nothing, left. */
    private double late(final Body body) {
        final double to = turns(goes(body));
        final double turns = body.spins().dot(body.way(new Spot(0, 1, 0)));
        return to == 0 || goes(body) < SLOW ? 0 : Math.signum(to) * Math.clamp(1 - turns / to, 0, 1);
    }

    private double turns(final double goes) {
        return asked.turns() * most(goes);
    }

    /** How fast it may be turned about, going so fast. */
    private double most(final double goes) {
        return Math.min(TURNS, BEND / Math.max(0.1, Math.abs(goes)));
    }

    private double brakes(final Body body, final boolean rolls) {
        final double goes = goes(body);
        if (!rolls) {
            return body.goes().length() < STOPS ? 1 : EASY;
        }
        final double over = asked.ahead() == 0 ? 0 : Math.signum(to()) * (goes - to());
        return EASY * Math.clamp(over / FAST, 0, 1);
    }

    /** What its rotors are to do for it, as {@code body} goes, the world pulling so, to turn about as {@code told}. */
    Computer.Wants wants(final Body body, final double pull, final double told) {
        final double goes = goes(body);
        final double tilts = Math.clamp(COMES * (to() - goes) / (carries(goes) * pull), -TILTS, TILTS);
        final double round = asked.turns() == 0 ? Math.clamp(told, -most(goes), most(goes)) : turns(goes);
        final double turns = body.spins().dot(body.way(new Spot(0, 1, 0)));
        return new Computer.Wants(carries(goes) * pull * craft.mass(), craft.steadied(body).plus(new Spot(0,
                craft.turning() .up() * craft.nimble().turns() * (round - turns), 0)), tilts);
    }
}
