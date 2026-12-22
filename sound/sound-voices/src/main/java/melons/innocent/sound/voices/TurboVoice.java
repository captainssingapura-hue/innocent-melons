package melons.innocent.sound.voices;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Chance;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;

/**
 * A turbocharger's own voice, beside its engine's ({@link PistonVoice}, whose exhaust its turbine already blunts):
 * worked out sample by sample from what it is ({@link Turbocharger}) and what it is told ({@link TurboFacts}).
 *
 * <ul>
 *   <li>Its shaft spins as fast as the boost asks, the pressure it makes going as the square of its speed: so up to
 *       the square root of the boost, quickly, and coasting down slowly, its wheel's own lag on top of the
 *       boost's.</li>
 *   <li>Its compressor whistles at a note that follows the shaft, louder as it spins faster, and nothing at all with
 *       no boost; a little rush of air comes with it.</li>
 *   <li>When the throttle is shut on boost, its valve lets the boost go: a hiss that rises in a few thousandths of a
 *       second, so with no click, flutters a little and dies away.</li>
 * </ul>
 *
 * <p>The facts are eased across a step's samples, and chance is drawn from the seed, the step and the sample, so the
 * same state and facts give the same samples whoever works them out and however the steps are grouped. Only the strict
 * functions are used, and the square root and the floor, which every machine rounds alike.
 */
public final class TurboVoice implements Voice<TurboFacts, TurboState> {

    private static final int RUSH = 0;
    private static final int HISS = 2;
    private static final int WHOOSH = 4;
    private static final int MEMORY = 6;
    /** How long the hiss takes to rise, in seconds: quick, but no click. */
    private static final double ATTACK = 0.004;
    /** How many times a second the hiss flutters. */
    private static final double FLUTTER = 20;
    /** How faint the hiss may be before it is taken as gone. */
    private static final double QUIET = 1e-4;
    /** How much of the hiss is the low whoosh under it. */
    private static final double LOW = 0.5;

    private final Turbocharger spec;
    private final Rate rate;
    private final Chance chance;
    private final Filter rush;
    private final Filter hiss;
    private final Filter whoosh;
    private final double up;
    private final double down;
    private final double fades;

    /** {@code spec}'s voice at {@code rate}, its chances drawn from {@code seed}. */
    public TurboVoice(final Turbocharger spec, final Rate rate, final long seed) {
        this.spec = spec;
        this.rate = rate;
        this.chance = new Chance(seed);
        this.rush = new Filter(1_800, 0.8, rate);
        this.hiss = new Filter(2_300, 0.9, rate);
        this.whoosh = new Filter(700, 1.0, rate);
        this.up = 1 - StrictMath.exp(-1 / (spec.spinUp() * rate.samples()));
        this.down = 1 - StrictMath.exp(-1 / (spec.spinDown() * rate.samples()));
        this.fades = StrictMath.exp(-1 / (spec.hiss() * rate.samples()));
    }

    /** {@code spec}'s voice at 48,000 samples a second, its chances from {@code seed}. */
    public TurboVoice(final Turbocharger spec, final long seed) {
        this(spec, new Rate(), seed);
    }

    /** The turbocharger it is the voice of. */
    public Turbocharger spec() {
        return spec;
    }

    @Override
    public TurboState rest() {
        return new TurboState(0, 0, 0, 0, new double[MEMORY]);
    }

    @Override
    public Sounded<TurboState> sounded(final TurboState before, final TurboFacts was, final TurboFacts now,
                                       final Tick tick) {
        if (tick.rate() != rate.steps()) {
            throw new IllegalArgumentException("a voice of " + rate.steps() + " steps a second, not " + tick.rate());
        }
        final Spinning spinning = new Spinning(before);
        final int n = rate.perStep();
        final double[] samples = new double[n];
        for (int i = 0; i < n; i++) {
            final double share = (i + 1.0) / n;
            final double throttle = was.throttle() + (now.throttle() - was.throttle()) * share;
            final double shutting = was.throttle() + (now.throttle() - was.throttle()) * i / n;
            final double boost = was.boost() + (now.boost() - was.boost()) * share;
            if (shutting >= spec.shut() && throttle < spec.shut() && boost > spec.blows()) {
                spinning.blown(boost);
            }
            samples[i] = spinning.whistled(boost) + spinning.rushed(tick.count(), i)
                    + spinning.vented(tick.count(), i);
        }
        return new Sounded<>(spinning.kept(), new Block(samples));
    }

    /** The turbocharger spinning through a step, from where the last left it. */
    private final class Spinning {

        private double shaft;
        private double phase;
        private double venting;
        private long vented;
        private final double[] memory;

        private Spinning(final TurboState state) {
            this.shaft = state.shaft();
            this.phase = state.phase();
            this.venting = state.venting();
            this.vented = state.vented();
            this.memory = state.memory();
        }

        /** Its valve let go of {@code boost}: the hiss begun, or kept as strong as the stronger. */
        private void blown(final double boost) {
            if (venting > QUIET) {
                venting = Math.max(venting, boost);
            } else {
                venting = boost;
                vented = 0;
            }
        }

        /** The shaft a sample on, toward what {@code boost} asks, and its whistle. */
        private double whistled(final double boost) {
            final double asked = Math.sqrt(boost);
            shaft += (asked - shaft) * (asked > shaft ? up : down);
            phase += spec.note(shaft) / rate.samples();
            phase -= Math.floor(phase);
            final double strong = spec.sings() * shaft * shaft * shaft;
            return strong * (StrictMath.sin(2 * StrictMath.PI * phase) + 0.3 * StrictMath.sin(4 * StrictMath.PI
                    * phase));
        }

        /** The rush of air through it, as fast as the shaft spins. */
        private double rushed(final long step, final int at) {
            return spec.rushes() * shaft * shaft * rush.band(chance.signed(step, at, 0), memory, RUSH);
        }

        /** The hiss of boost let go, a sample on: rising, fluttering a little, dying away; nothing once it is gone. */
        private double vented(final long step, final int at) {
            if (venting <= QUIET) {
                venting = 0;
                return 0;
            }
            final double rise = Math.min(1, vented / (ATTACK * rate.samples()));
            final double flutters = 1 - spec.flutter() * 0.5 * (1 - StrictMath.cos(2 * StrictMath.PI * FLUTTER
                    * vented / rate.samples()));
            final double noise = chance.signed(step, at, 1);
            final double heard = hiss.band(noise, memory, HISS) + LOW * whoosh.band(noise, memory, WHOOSH);
            final double out = spec.dump() * venting * rise * flutters * heard;
            venting *= fades;
            vented++;
            return out;
        }

        private TurboState kept() {
            return new TurboState(shaft, phase, venting, vented, memory);
        }
    }
}
