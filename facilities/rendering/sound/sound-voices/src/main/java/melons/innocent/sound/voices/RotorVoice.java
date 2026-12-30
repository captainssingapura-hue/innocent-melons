package melons.innocent.sound.voices;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Chance;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;

/**
 * One rotor's voice, worked out sample by sample from what it is ({@link RotorSpec}) and what it is told
 * ({@link RotorFacts}).
 *
 * <ul>
 *   <li>Each blade going by is a beat, stronger the harder the rotor pushes and the faster its tips go, and sharper
 *       with air going past it from the side, which one blade meets and the other runs from. No two blades are quite
 *       alike, so there is a little of every turn in it.</li>
 *   <li>The air comes off the blades with a rush, which grows as the third power of how fast the tips go, and comes and
 *       goes as they pass.</li>
 *   <li>Its motor sings, so many times a turn, as hard as it works.</li>
 * </ul>
 *
 * <p>Several rotors are several such voices added: no two turn quite as fast, so they beat against each other by
 * themselves. How loud each part is is Claude's estimate. Facts are eased across a step's samples and chance is drawn
 * from the seed, the step and the sample, as in every voice.
 */
public final class RotorVoice implements Voice<RotorFacts, RotorState> {

    private static final int LOW = 0;
    private static final int HIGH = 2;
    private static final int MEMORY = 4;
    /** How many times as quick as the beat what is heard in it goes, at the most; and how much less each is heard. */
    private static final int OVER = 14;
    private static final double SOFTER = 1.15;
    /** How fast tips go, in metres a second, and how hard a rotor pushes, in newtons, where the shares below hold. */
    private static final double TIPS = 130;
    private static final double PUSH = 1_000;
    private static final double BEAT = 0.075;
    private static final double RUSH = 0.16;
    private static final double SINGS = 0.006;
    /** Air going past it so fast makes its beat as strong again. */
    private static final double SIDE = 30;
    /** How unlike its blades are, a share. */
    private static final double UNLIKE = 0.12;
    private static final double TURN = 2 * StrictMath.PI;

    private final RotorSpec spec;
    private final Rate rate;
    private final Chance chance;
    private final Filter low;
    private final Filter high;
    private final double[] shares = new double[OVER];

    /** {@code spec}'s voice at {@code rate}, its chances, and how it stands at first, drawn from {@code seed}. */
    public RotorVoice(final RotorSpec spec, final Rate rate, final long seed) {
        this.spec = spec;
        this.rate = rate;
        this.chance = new Chance(seed);
        this.low = new Filter(520, 0.7, rate);
        this.high = new Filter(1_900, 0.6, rate);
        for (int k = 0; k < OVER; k++) {
            shares[k] = StrictMath.pow(k + 1, -SOFTER);
        }
    }

    /** {@code spec}'s voice at 48,000 samples a second, its chances from {@code seed}. */
    public RotorVoice(final RotorSpec spec, final long seed) {
        this(spec, new Rate(), seed);
    }

    @Override
    public RotorState rest() {
        return new RotorState(chance.unit(0, 0, 1), new double[MEMORY]);
    }

    @Override
    public Sounded<RotorState> sounded(final RotorState before, final RotorFacts was, final RotorFacts now,
                                       final Tick tick) {
        if (tick.rate() != rate.steps()) {
            throw new IllegalArgumentException("a voice of " + rate.steps() + " steps a second, not " + tick.rate());
        }
        final int n = rate.perStep();
        final double[] memory = before.memory();
        final double[] samples = new double[n];
        double round = before.round();
        for (int i = 0; i < n; i++) {
            final double share = (i + 1.0) / n;
            final double revs = was.revs() + (now.revs() - was.revs()) * share;
            final double pushes = (was.pushes() + (now.pushes() - was.pushes()) * share) / PUSH;
            final double past = was.past() + (now.past() - was.past()) * share;
            round += revs / 60 / rate.samples();
            round -= StrictMath.floor(round);
            final double tips = revs / 60 * TURN * spec.reach() / TIPS;
            final double noise = chance.signed(tick.count(), i, 0);
            final double air = low.band(noise, memory, LOW) + 0.6 * high.band(noise, memory, HIGH);
            final double passing = TURN * spec.blades() * round;
            samples[i] = (BEAT * pushes * tips * (1 + past / SIDE) * (1 + UNLIKE * StrictMath.sin(TURN * round))
                    * beat(passing)
                    + RUSH * tips * tips * tips * Math.sqrt(spec.reach() * spec.wide())
                            * (0.65 + 0.35 * StrictMath.cos(passing)) * air
                    + SINGS * pushes * sung(round)) / spec.far();
        }
        return new Sounded<>(new RotorState(round, memory), new Block(samples));
    }

    /** One blade after another going by, {@code passing} round from one to the next: each over from the two before. */
    private double beat(final double passing) {
        final double twice = 2 * StrictMath.cos(passing);
        double before = 0;
        double now = StrictMath.sin(passing);
        double all = 0;
        for (int k = 0; k < OVER; k++) {
            all += shares[k] * now;
            final double next = twice * now - before;
            before = now;
            now = next;
        }
        return all;
    }

    private double sung(final double round) {
        final double at = TURN * spec.sings() * round;
        return StrictMath.sin(at) + 0.5 * StrictMath.sin(2 * at);
    }
}
