package melons.innocent.sound.voices;

import melons.innocent.sound.core.Chance;
import melons.innocent.sound.core.Rate;

import java.util.Optional;

/**
 * An engine's crank going round under its voice, sample by sample: each cylinder's pulses begun as it passes their
 * places in the cycle, a petrol engine's as {@link Fired} has them and a diesel's as {@link Diesel} does.
 *
 * @param spec   the engine
 * @param rate   how many samples to a second
 * @param fired  how a petrol engine's cylinders fire
 * @param chance its chances
 */
record Cranked(PistonSpec spec, Rate rate, Fired fired, Chance chance) {

    /** The shortest a gush is, and the longest, in seconds; the longest of a diesel's; and of an intake's pull. */
    private static final double SHORTEST = 0.0006;
    private static final double LONGEST = 0.006;
    private static final double SLOWEST = 0.04;
    private static final double PULL = 0.02;
    /**
     * A gush of the usual length, in seconds: a shorter one, the revs higher, is stronger, its gas out more quickly,
     * though not as much stronger as it is shorter, the pipe's walls taking some of it.
     */
    private static final double GUSH = 0.003;
    private static final double SHARPER = 0.7;
    /** How long a bang in the pipe lasts, in seconds, and a diesel's knock. */
    private static final double BANGING = 0.008;
    private static final double KNOCKING = 0.0012;
    /** How unlike one of a diesel's firings is to the next, at most, as a share; and one knock to the next. */
    private static final double UNEVEN = 0.05;
    private static final double RATTLES = 0.25;
    /** How many of the chances are drawn for other things, and how many there may be for each of a cylinder's. */
    private static final int FIRST = 60;
    private static final int APIECE = 16;

    /** The crank a sample on, as fast as {@code working} has it: each cylinder's place that it passes. */
    void turned(final Working working, final long step, final int at) {
        if (working.revs <= 0) {
            return;
        }
        final double was = working.crank;
        working.crank = (was + 6 * working.revs / rate.samples()) % spec.cycle();
        final Optional<Diesel> diesel = spec.diesel();
        for (int c = 0; c < spec.cylinders().size(); c++) {
            if (diesel.isPresent()) {
                burnt(diesel.get(), c, was, working, step, at);
            } else {
                sparked(c, was, working, step, at);
            }
        }
    }

    /** How far up its range {@code revs} is, from nought at its idle to one at its limit. */
    double share(final double revs) {
        return Math.clamp((revs - spec.idle()) / (spec.limit() - spec.idle()), 0, 1);
    }

    /** A petrol engine's cylinder {@code c}: its firing, and its intake opening, where the crank has passed them. */
    private void sparked(final int c, final double was, final Working working, final long step, final int at) {
        final double revs = working.revs;
        if (passed(was, working.crank, spec.cylinders().get(c).fires())) {
            final Fired.Shot shot = fired.shot(c, revs, working.throttle, working.load, step, at);
            final double lasts = Math.clamp(spec.blowdown() / (6 * revs), SHORTEST, LONGEST);
            final double gush = shot.gush() * StrictMath.pow(GUSH / lasts, SHARPER);
            working.started(Pulse.Of.FIRING, c, 0, rate.of(lasts), gush);
            working.started(Pulse.Of.POP, c, 0, rate.of(BANGING), shot.bang());
        }
        breathed(c, was, working, working.throttle);
    }

    /** A diesel's: its knock as its fuel lights, what goes through its exhaust valves, and its intake opening. */
    private void burnt(final Diesel diesel, final int c, final double was, final Working working, final long step,
                       final int at) {
        final double fires = spec.cylinders().get(c).fires();
        final double strength = spec.cylinders().get(c).strength();
        final boolean burning = fired.overrun(working.revs, working.throttle) < chance.unit(step, at,
                FIRST + c);
        final double fuel = diesel.fuel(working.throttle, working.load);
        if (passed(was, working.crank, fires)) {
            final double uneven = 1 + RATTLES * chance.signed(step, at, FIRST + APIECE + c);
            working.started(Pulse.Of.KNOCK, c, 0, rate.of(KNOCKING), strength * uneven * diesel.knock().strikes(
                    working.revs / spec.limit(), burning, fuel));
        }
        if (working.braking > 0 && !(working.throttle > 0) && diesel.brakes(c, working.braking)) {
            diesel.braked().forEach(gust -> let(Pulse.Of.BRAKED, gust, c, was, working, strength));
        } else {
            final double uneven = 1 + UNEVEN * chance.signed(step, at, FIRST + 2 * APIECE + c);
            let(Pulse.Of.FIRING, diesel.fired(), c, was, working, strength * uneven * diesel.lets(burning, fuel));
        }
        breathed(c, was, working, 1);
    }

    /** {@code gust} begun, {@code strong} times as strong as it is, if the crank has come to it. */
    private void let(final Pulse.Of of, final Gust gust, final int c, final double was, final Working working,
                     final double strong) {
        if (passed(was, working.crank, (spec.cylinders().get(c).fires() + gust.after()) % spec.cycle())) {
            final double lasts = Math.clamp(gust.lasts() / (6 * working.revs), SHORTEST, SLOWEST);
            working.started(of, c, 0, rate.of(lasts), strong * gust.strength(share(working.revs)));
        }
    }

    /** Cylinder {@code c}'s intake opening, its way in {@code open}. */
    private void breathed(final int c, final double was, final Working working, final double open) {
        if (passed(was, working.crank, (spec.cylinders().get(c).fires() + spec.intakeOpen()) % spec.cycle())) {
            final double pulls = Math.min(PULL, 180 / (6 * working.revs));
            working.started(Pulse.Of.INTAKE, c, 0, rate.of(pulls), open * (0.3 + 0.7 * share(working.revs)));
        }
    }

    /** Whether the crank, going from {@code was} to {@code is}, has passed {@code mark}, round the cycle's end too. */
    private boolean passed(final double was, final double is, final double mark) {
        return is >= was ? mark > was && mark <= is : mark > was || mark <= is;
    }
}
