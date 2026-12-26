package melons.innocent.sound.voices;

import melons.innocent.sound.core.Chance;

/**
 * How a cylinder fires, each time it does, as chance and the engine's state have it. Worked hard it fires strongly,
 * revving free less so, idling weakly: its gush as strong as the charge it burnt, which the throttle lets in and the
 * load makes it burn hard. Off the throttle with the revs well up, the overrun: each cylinder fires weakly, a little
 * unevenly, its beat going on as the revs fall. At its limit, the fuel is cut from most firings. Every chance is drawn
 * where it falls, from the voice's seed, the step and the sample.
 *
 * @param spec   the engine
 * @param chance its chances
 */
record Fired(PistonSpec spec, Chance chance) {

    /** Under this much throttle, with the revs this many times the idle and more, the overrun begins and is full. */
    private static final double SHUT = 0.05;
    private static final double OVER = 1.25;
    private static final double FULL = 0.5;
    /** How weakly it fires there, and how unlike one is to the next, at most. */
    private static final double WEAK = 0.8;
    private static final double UNLIKE = 0.1;
    /** At the limit, how often the fuel is cut. */
    private static final double CUT = 0.6;
    /** How unlike one firing is to the next, at most, as a share. */
    private static final double UNEVEN = 0.06;

    /**
     * How strongly cylinder {@code c} fires at sample {@code at} of step {@code step}, the engine {@code working} so:
     * nought where it does not.
     */
    double gush(final int c, final Working working, final long step, final int at) {
        final double revs = working.revs;
        final double charge = 0.25 + 0.75 * (0.35 * working.throttle + 0.65 * working.load);
        final double uneven = 1 + UNEVEN * chance.signed(step, at, 10 + c);
        final double usual = spec.cylinders().get(c).strength() * charge * uneven;
        if (revs >= spec.limit()) {
            return chance.unit(step, at, 20 + c) < CUT ? 0 : usual;
        }
        final double weak = WEAK * (1 + UNLIKE * chance.signed(step, at, 40 + c));
        return usual * (1 + overrun(revs, working.throttle) * (weak - 1));
    }

    /** How far into the overrun it is, from nought to one: off the throttle, the revs up off the idle. */
    double overrun(final double revs, final double throttle) {
        final double shut = Math.clamp((SHUT - throttle) / SHUT, 0, 1);
        final double up = Math.clamp((revs / spec.idle() - OVER) / FULL, 0, 1);
        return shut * up;
    }
}
