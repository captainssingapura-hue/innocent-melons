package melons.innocent.sound.voices;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Chance;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;

/**
 * The voice of gas turbines, worked out sample by sample from what they are ({@link GasTurbine}) and what they are told
 * of themselves, as any engine is ({@link EngineFacts}): how fast their cores spin and how hard they work.
 *
 * <ul>
 *   <li>Each whines at a note its core's speed sets, higher and louder as that spins faster, with a faint one far over
 *       it from the blades that take the air in. No two spin quite alike, so they beat against each other.</li>
 *   <li>What burns rumbles and what streams out rushes, a little with nothing asked and much more the harder they
 *       work.</li>
 *   <li>The air they take in hisses, as fast as they spin.</li>
 * </ul>
 *
 * <p>Facts are eased across a step's samples and chance is drawn from the seed, the step and the sample, as in every
 * voice.
 */
public final class GasTurbineVoice implements Voice<EngineFacts, GasTurbineState> {

    private static final int RUMBLE = 0;
    private static final int RUSH = 2;
    private static final int HISS = 4;
    private static final int WAVER = 6;
    private static final int MEMORY = 8;
    /** How much slower each spins than the one before. */
    private static final double APART = 0.006;
    /** How many blades take the air in, and how loud they are beside the whine. */
    private static final int BLADES = 16;
    private static final double TAKING = 0.05;
    /** How much of the roar there is with nothing asked of them, and how much of the whine. */
    private static final double IDLES = 0.22;
    private static final double SINGS = 0.55;
    /** How the roar is made up. */
    private static final double RUSHES = 0.7;
    private static final double HISSES = 0.1;
    /** How much the whine comes and goes, as the air does. */
    private static final double WAVERS = 14;
    private static final double TURN = 2 * StrictMath.PI;

    private final GasTurbine spec;
    private final Rate rate;
    private final Chance chance;
    private final Filter rumble;
    private final Filter rush;
    private final Filter hiss;
    private final Filter waver;

    /** The voice of {@code spec} at {@code rate}, its chances drawn from {@code seed}. */
    public GasTurbineVoice(final GasTurbine spec, final Rate rate, final long seed) {
        this.spec = spec;
        this.rate = rate;
        this.chance = new Chance(seed);
        this.rumble = new Filter(210, 0.6, rate);
        this.rush = new Filter(900, 0.5, rate);
        this.hiss = new Filter(3_000, 0.7, rate);
        this.waver = new Filter(7, 0.7, rate);
    }

    /** The voice of {@code spec} at 48,000 samples a second, its chances from {@code seed}. */
    public GasTurbineVoice(final GasTurbine spec, final long seed) {
        this(spec, new Rate(), seed);
    }

    @Override
    public GasTurbineState rest() {
        final double[] rounds = new double[spec.many()];
        for (int k = 0; k < rounds.length; k++) {
            rounds[k] = chance.unit(0, k, 1);
        }
        return new GasTurbineState(rounds, new double[MEMORY]);
    }

    @Override
    public Sounded<GasTurbineState> sounded(final GasTurbineState before, final EngineFacts was, final EngineFacts now,
                                            final Tick tick) {
        if (tick.rate() != rate.steps()) {
            throw new IllegalArgumentException("a voice of " + rate.steps() + " steps a second, not " + tick.rate());
        }
        final int n = rate.perStep();
        final double[] rounds = before.rounds();
        final double[] memory = before.memory();
        final double[] samples = new double[n];
        for (int i = 0; i < n; i++) {
            final double share = (i + 1.0) / n;
            final double revs = was.revs() + (now.revs() - was.revs()) * share;
            final double load = was.load() + (now.load() - was.load()) * share;
            final double fast = revs / spec.turns();
            final double noise = chance.signed(tick.count(), i, 0);
            final double wavers = Math.max(0, 1 + WAVERS * waver.low(chance.signed(tick.count(), i, 1), memory,
                    WAVER));
            final double streams = IDLES + (1 - IDLES) * load;
            final double sings = SINGS + (1 - SINGS) * load;
            final double roars = streams * (rumble.band(noise, memory, RUMBLE) + RUSHES * rush.band(noise, memory,
                    RUSH)) + HISSES * fast * hiss.band(noise, memory, HISS);
            samples[i] = fast * fast * (spec.whine() * fast * sings * wavers * whined(rounds, revs) + spec.roar()
                    * roars);
        }
        return new Sounded<>(new GasTurbineState(rounds, memory), new Block(samples));
    }

    /** All of them turned on by a sample, and what they whine together. */
    private double whined(final double[] rounds, final double revs) {
        double all = 0;
        for (int k = 0; k < rounds.length; k++) {
            rounds[k] += revs * (1 - APART * k) / 60 / rate.samples();
            rounds[k] -= StrictMath.floor(rounds[k]);
            final double at = TURN * rounds[k];
            all += StrictMath.sin(spec.sings() * at) + 0.35 * StrictMath.sin(2 * spec.sings() * at) + TAKING
                    * StrictMath.sin(BLADES * at);
        }
        return all / Math.sqrt(rounds.length);
    }
}
