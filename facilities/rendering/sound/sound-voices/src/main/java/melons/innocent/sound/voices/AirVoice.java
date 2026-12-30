package melons.innocent.sound.voices;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Chance;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;

/**
 * The air going past something that flies, as whoever is in it hears it: a rush, which grows faster than its speed and
 * brighter with it, and never quite steady; and a reed in the edge of its wing, which is blown when the air comes at
 * that so steeply that it is about to stall. How loud each is is Claude's estimate.
 */
public final class AirVoice implements Voice<AirFacts, AirState> {

    private static final int LOW = 0;
    private static final int HIGH = 2;
    private static final int SLOWLY = 4;
    private static final int MEMORY = 6;
    /** How fast, in metres a second, the shares below hold, and how much faster than that the rush grows. */
    private static final double FAST = 60;
    private static final double GROWS = 2.4;
    private static final double RUSH = 0.28;
    private static final double BRIGHT = 0.3;
    /** How much it comes and goes. */
    private static final double UNSTEADY = 9;
    /** The reed's note, a second, how loud it is, and how many of its overtones are heard. */
    private static final double NOTE = 465;
    private static final double REED = 0.045;
    private static final int OVER = 5;
    private static final double TURN = 2 * StrictMath.PI;

    private final Rate rate;
    private final Chance chance;
    private final Filter low;
    private final Filter high;
    private final Filter slowly;

    /** It at {@code rate}, its chances drawn from {@code seed}. */
    public AirVoice(final Rate rate, final long seed) {
        this.rate = rate;
        this.chance = new Chance(seed);
        this.low = new Filter(340, 0.5, rate);
        this.high = new Filter(1_500, 0.5, rate);
        this.slowly = new Filter(1.4, 0.7, rate);
    }

    /** It at 48,000 samples a second. */
    public AirVoice(final long seed) {
        this(new Rate(), seed);
    }

    @Override
    public AirState rest() {
        return new AirState(0, new double[MEMORY]);
    }

    @Override
    public Sounded<AirState> sounded(final AirState before, final AirFacts was, final AirFacts now, final Tick tick) {
        if (tick.rate() != rate.steps()) {
            throw new IllegalArgumentException("a voice of " + rate.steps() + " steps a second, not " + tick.rate());
        }
        final int n = rate.perStep();
        final double[] memory = before.memory();
        final double[] samples = new double[n];
        double round = before.round();
        for (int i = 0; i < n; i++) {
            final double share = (i + 1.0) / n;
            final double fast = (was.speed() + (now.speed() - was.speed()) * share) / FAST;
            final double warns = was.warns() + (now.warns() - was.warns()) * share;
            final double noise = chance.signed(tick.count(), i, 0);
            final double gusts = 1 + UNSTEADY * slowly.low(chance.signed(tick.count(), i, 1), memory, SLOWLY);
            final double rush = low.band(noise, memory, LOW) + BRIGHT * fast * high.band(noise, memory, HIGH);
            round += NOTE / rate.samples();
            round -= StrictMath.floor(round);
            samples[i] = RUSH * StrictMath.pow(fast, GROWS) * gusts * rush + (warns > 0 ? REED * warns * blown(round)
                    : 0);
        }
        return new Sounded<>(new AirState(round, memory), new Block(samples));
    }

    private double blown(final double round) {
        double all = 0;
        for (int k = 1; k <= OVER; k++) {
            all += StrictMath.sin(TURN * k * round) / StrictMath.sqrt(k);
        }
        return all;
    }
}
