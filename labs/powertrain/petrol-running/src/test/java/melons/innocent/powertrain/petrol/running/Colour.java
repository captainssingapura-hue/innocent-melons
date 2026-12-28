package melons.innocent.powertrain.petrol.running;

import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Spectrum;

/**
 * How loud a run of samples is and what colour it is: its level over its last three quarters, and from the spectrum
 * of its last 65,536 samples its centre, the mean of its frequencies weighted by their power, and the share of its
 * power over a frequency.
 *
 * @param samples what is measured
 */
record Colour(double[] samples) {

    private static final int RATE = 48_000;

    /** Its level: the root of its mean square, over its last three quarters. */
    double level() {
        double sum = 0;
        for (int i = samples.length / 4; i < samples.length; i++) {
            sum += samples[i] * samples[i];
        }
        return Math.sqrt(sum / (samples.length - samples.length / 4));
    }

    /** Its centre, in hertz. */
    double centre() {
        final Spectrum s = spectrum();
        final double[] strong = s.strengths();
        double weighted = 0;
        double all = 0;
        for (int k = 1; k < s.bins(); k++) {
            final double power = strong[k] * strong[k];
            weighted += power * s.hertz(k);
            all += power;
        }
        return weighted / all;
    }

    /** The share of its power over {@code hertz}. */
    double over(final double hertz) {
        final Spectrum s = spectrum();
        final double[] strong = s.strengths();
        double high = 0;
        double all = 0;
        for (int k = 1; k < s.bins(); k++) {
            final double power = strong[k] * strong[k];
            all += power;
            if (s.hertz(k) > hertz) {
                high += power;
            }
        }
        return high / all;
    }

    private Spectrum spectrum() {
        return new Fourier(65_536).spectrum(samples, RATE);
    }
}
