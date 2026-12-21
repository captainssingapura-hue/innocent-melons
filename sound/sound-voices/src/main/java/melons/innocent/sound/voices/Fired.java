package melons.innocent.sound.voices;

import melons.innocent.sound.core.Chance;

/**
 * How a cylinder fires, each time it does, as chance and the engine's state have it. Worked hard it fires strongly,
 * revving free less so, idling weakly: its gush as strong as the charge it burnt, which the throttle lets in and the
 * load makes it burn hard. Off the throttle with the revs well up, the overrun: a cylinder fires weakly and unevenly or
 * not at all, and now and then the unburnt gas is lit in the pipe and bangs. At its limit, the fuel is cut from most
 * firings. Every chance is drawn where it falls, from the voice's seed, the step and the sample.
 *
 * @param spec   the engine
 * @param chance its chances
 */
record Fired(PistonSpec spec, Chance chance) {

    /** Under this much throttle, with the revs this many times the idle and more, the overrun begins and is full. */
    private static final double SHUT = 0.05;
    private static final double OVER = 1.25;
    private static final double FULL = 0.5;
    /** Off the throttle, how often a cylinder misses and how often it bangs, at the full overrun. */
    private static final double MISSES = 0.3;
    private static final double BANGS = 0.05;
    /** At the limit, how often the fuel is cut. */
    private static final double CUT = 0.6;
    /** How unlike one firing is to the next, at most, as a share. */
    private static final double UNEVEN = 0.06;

    /**
     * How strongly cylinder {@code c} fires at sample {@code at} of step {@code step}, at {@code revs} with the
     * throttle {@code throttle} and the load {@code load}: nought where it does not; a pop, if it bangs, in place of
     * its firing.
     */
    Shot shot(final int c, final double revs, final double throttle, final double load, final long step,
              final int at) {
        final double charge = 0.25 + 0.75 * (0.35 * throttle + 0.65 * load);
        final double uneven = 1 + UNEVEN * chance.signed(step, at, 10 + c);
        final double usual = spec.cylinders().get(c).strength() * charge * uneven;
        final double roll = chance.unit(step, at, 20 + c);
        if (revs >= spec.limit()) {
            return roll < CUT ? new Shot(0, 0) : new Shot(usual, 0);
        }
        final double overrun = overrun(revs, throttle);
        if (overrun <= 0) {
            return new Shot(usual, 0);
        }
        if (roll < BANGS * overrun && revs > 1.6 * spec.idle()) {
            return new Shot(0, 1.1 + 0.5 * chance.unit(step, at, 30 + c));
        }
        if (roll < (BANGS + MISSES) * overrun) {
            return new Shot(0, 0);
        }
        final double weak = (1 - 0.6 * overrun) * (0.6 + 0.8 * chance.unit(step, at, 40 + c));
        return new Shot(usual * weak, 0);
    }

    /** How far into the overrun it is, from nought to one: off the throttle, the revs up off the idle. */
    double overrun(final double revs, final double throttle) {
        final double shut = Math.clamp((SHUT - throttle) / SHUT, 0, 1);
        final double up = Math.clamp((revs / spec.idle() - OVER) / FULL, 0, 1);
        return shut * up;
    }

    /**
     * What a firing comes to: the gush into its pipe, and a bang in the pipe, either nought.
     *
     * @param gush how strong the gush is
     * @param bang how strong the bang is
     */
    record Shot(double gush, double bang) {
    }
}
