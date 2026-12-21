package melons.innocent.sound.core;

/**
 * What a sound looks like, just now: its last few hundredths of a second as a wave, and what its last stretch is
 * made of, for a window to draw and a test to read. Worked out from the samples alone ({@link Recent#glimpse}).
 *
 * @param wave     the last samples, oldest first
 * @param spectrum what the last stretch is made of
 */
public record Glimpse(double[] wave, Spectrum spectrum) {

    public Glimpse {
        wave = wave.clone();
    }

    @Override
    public double[] wave() {
        return wave.clone();
    }
}
