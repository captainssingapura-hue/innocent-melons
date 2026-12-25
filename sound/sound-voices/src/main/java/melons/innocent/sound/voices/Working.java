package melons.innocent.sound.voices;

import java.util.ArrayList;
import java.util.List;

/**
 * A piston engine's voice being worked through a step: a copy of its state, changed sample by sample, and kept again
 * at the step's end. Its own, never shared: made afresh from the state each step.
 */
final class Working {

    /** The most pulses under way at once; more are let go. */
    private static final int MOST = 24;

    double crank;
    /** What the engine is doing at the sample being worked. */
    double revs;
    double throttle;
    double load;
    double braking;
    final List<Rails.Running> pipes = new ArrayList<>();
    final Rails.Running tail;
    final Rails.Running intake;
    final double[] memory;
    final double[] into;
    private final Pulse.Of[] of = new Pulse.Of[MOST];
    private final int[] cylinder = new int[MOST];
    private final int[] age = new int[MOST];
    private final int[] width = new int[MOST];
    private final double[] strength = new double[MOST];
    private int count;

    /** {@code state}, to be worked. */
    Working(final PistonState state) {
        crank = state.crank();
        state.pipes().forEach(rails -> pipes.add(rails.running()));
        tail = state.tail().running();
        intake = state.intake().running();
        memory = state.memory();
        into = new double[pipes.size()];
        state.pulses().forEach(p -> started(p.of(), p.cylinder(), p.age(), p.width(), p.strength()));
    }

    /** What the engine does {@code share} of the way from what it did, {@code was}, to what it does {@code now}. */
    void told(final EngineFacts was, final EngineFacts now, final double share) {
        revs = was.revs() + (now.revs() - was.revs()) * share;
        throttle = was.throttle() + (now.throttle() - was.throttle()) * share;
        load = was.load() + (now.load() - was.load()) * share;
        braking = now.braking();
    }

    /** A pulse begun: {@code of}, cylinder {@code which}'s, so old, so long and so strong. */
    void started(final Pulse.Of what, final int which, final int old, final int lasts, final double strong) {
        if (count < MOST && lasts > 0) {
            of[count] = what;
            cylinder[count] = which;
            age[count] = old;
            width[count] = lasts;
            strength[count] = strong;
            count++;
        }
    }

    /** How many pulses are under way. */
    int pulses() {
        return count;
    }

    Pulse.Of of(final int p) {
        return of[p];
    }

    int cylinder(final int p) {
        return cylinder[p];
    }

    double strength(final int p) {
        return strength[p];
    }

    /** How many samples pulse {@code p} lasts. */
    int width(final int p) {
        return width[p];
    }

    /** How far through pulse {@code p} is, from nought at its start. */
    double through(final int p) {
        return (double) age[p] / width[p];
    }

    /** Every pulse a sample older, those over let go: a firing's gush rasps on for half as long again. */
    void aged() {
        int kept = 0;
        for (int p = 0; p < count; p++) {
            age[p]++;
            final double lasts = of[p] == Pulse.Of.FIRING || of[p] == Pulse.Of.BRAKED ? 1.5 * width[p] : width[p];
            if (age[p] < lasts) {
                of[kept] = of[p];
                cylinder[kept] = cylinder[p];
                age[kept] = age[p];
                width[kept] = width[p];
                strength[kept] = strength[p];
                kept++;
            }
        }
        count = kept;
    }

    /** It as it now stands, kept. */
    PistonState kept() {
        final List<Pulse> under = new ArrayList<>();
        for (int p = 0; p < count; p++) {
            under.add(new Pulse(of[p], cylinder[p], age[p], width[p], strength[p]));
        }
        return new PistonState(crank, under, pipes.stream().map(Rails.Running::kept).toList(), tail.kept(),
                intake.kept(), memory);
    }
}
