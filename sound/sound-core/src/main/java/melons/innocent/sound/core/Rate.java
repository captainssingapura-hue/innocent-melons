package melons.innocent.sound.core;

/**
 * The sound's own time: how many samples there are to a second, and how many steps the simulation takes in one, so a
 * step of sound is a whole number of samples. Sound is counted in samples from the steps and never by a clock: the
 * same run gives the same samples, however fast or slowly it was worked out. In samples and steps a second.
 *
 * @param samples how many samples to a second
 * @param steps   how many steps of the simulation to a second
 */
public record Rate(int samples, int steps) {

    public Rate {
        if (samples < 1 || steps < 1 || samples % steps != 0) {
            throw new IllegalArgumentException("a step of sound is a whole number of samples: " + samples + " a second"
                    + " over " + steps + " steps");
        }
    }

    /** 48,000 samples a second over the walks' 120 steps: 400 to a step. */
    public Rate() {
        this(48_000, 120);
    }

    /** How many samples there are to a step. */
    public int perStep() {
        return samples / steps;
    }

    /** How long a sample is, in seconds. */
    public double sample() {
        return 1.0 / samples;
    }

    /** How many samples so many {@code seconds} are, to the nearest. */
    public int of(final double seconds) {
        return (int) Math.round(seconds * samples);
    }
}
