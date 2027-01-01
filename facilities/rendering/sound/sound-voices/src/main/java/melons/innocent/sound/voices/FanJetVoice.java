package melons.innocent.sound.voices;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Chance;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;

/**
 * The voice of an airliner's jets, worked out sample by sample from what they are ({@link FanJetSpec}) and what they
 * are
 * told of themselves, as any engine is ({@link EngineFacts}): how fast their fans turn and how hard they work.
 *
 * <ul>
 *   <li>The blades of each fan whine as they go by: all there is to hear of one that idles, or as it comes in to
 *       land.</li>
 *   <li>Near flat out the blades' tips go faster than sound, and each carries a small shock with it. No two of those
 * are
 *       alike, so they come round again once a turn, not once a blade: a buzz, as of a saw.</li>
 *   <li>What streams out roars, low, and far more the harder they work; and the air going in hisses.</li>
 * </ul>
 *
 * <p>Facts are eased across a step's samples and chance is drawn from the seed, the step and the sample, as in every
 * voice.
 */
public final class FanJetVoice implements Voice<EngineFacts, GasTurbineState> {

    private static final int RUMBLE = 0;
    private static final int RUSH = 2;
    private static final int HISS = 4;
    private static final int WAVER = 6;
    private static final int MEMORY = 8;
    /** How much slower each turns than the one before. */
    private static final double APART = 0.011;
    /** From how much of its most a fan's tips go as fast as sound; and how many times a turn the buzz is made up of. */
    private static final double SONIC = 0.8;
    private static final int FIRST = 3;
    private static final int LAST = 13;
    /** How much of the roar there is with nothing asked of them, and how it grows. */
    private static final double IDLES = 0.06;
    private static final double GROWS = 1.3;
    private static final double RUSHES = 0.6;
    private static final double HISSES = 0.09;
    private static final double WAVERS = 10;
    private static final double TURN = 2 * StrictMath.PI;
    private final FanJetSpec spec;
    private final Rate rate;
    private final Chance chance;
    private final Filter rumble;
    private final Filter rush;
    private final Filter hiss;
    private final Filter waver;
    private final double[] saw = new double[LAST + 1];

    /** The voice of {@code spec} at {@code rate}, its chances drawn from {@code seed}. */
    public FanJetVoice(final FanJetSpec spec, final Rate rate, final long seed) {
        this.spec = spec;
        this.rate = rate;
        this.chance = new Chance(seed);
        this.rumble = new Filter(120, 0.55, rate);
        this.rush = new Filter(480, 0.5, rate);
        this.hiss = new Filter(2_600, 0.6, rate);
        this.waver = new Filter(5, 0.7, rate);
        for (int k = FIRST; k <= LAST; k++) {
            saw[k] = (0.4 + 0.6 * chance.unit(1, k, 2)) / StrictMath.sqrt(k);
        }
    }

    /** The voice of {@code spec} at 48,000 samples a second, its chances from {@code seed}. */
    public FanJetVoice(final FanJetSpec spec, final long seed) {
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
            final double streams = fast * fast * IDLES + StrictMath.pow(load, GROWS);
            samples[i] = wavers * turned(rounds, revs, fast) + spec.roar() * (streams * (rumble.band(noise, memory,
                    RUMBLE) + RUSHES * rush.band(noise, memory, RUSH)) + HISSES * fast * fast * hiss.band(noise, memory,
                            HISS));
        }
        return new Sounded<>(new GasTurbineState(rounds, memory), new Block(samples));
    }

    /** All of them turned on by a sample, and what their fans whine and buzz together. */
    private double turned(final double[] rounds, final double revs, final double fast) {
        final double sonic = Math.clamp((fast - SONIC) / (1 - SONIC), 0, 1);
        double all = 0;
        for (int k = 0; k < rounds.length; k++) {
            rounds[k] += revs * (1 - APART * k) / 60 / rate.samples();
            rounds[k] -= StrictMath.floor(rounds[k]);
            final double passing = TURN * spec.blades() * rounds[k];
            all += spec.whine() * fast * fast * (StrictMath.sin(passing) + 0.4 * StrictMath.sin(2 * passing));
            for (int over = FIRST; sonic > 0 && over <= LAST; over++) {
                all += spec.buzz() * sonic * saw[over] * StrictMath.sin(TURN * over * rounds[k]);
            }
        }
        return all / Math.sqrt(rounds.length);
    }
}
