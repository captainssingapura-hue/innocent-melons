package melons.innocent.sound.core;

/**
 * What a stretch of sound is made of: how strong it is at each of the transform's frequencies, from nothing to half
 * the rate, a full-scale sine coming to one. In hertz.
 *
 * @param strengths how strong it is at each frequency, by bin
 * @param rate      the samples a second it was taken at
 * @param size      how many samples it was taken of
 */
public record Spectrum(double[] strengths, int rate, int size) {

    /** The weakest a strength is taken to be, in decibels: under it is nothing. */
    private static final double FLOOR = -160;

    public Spectrum {
        strengths = strengths.clone();
    }

    @Override
    public double[] strengths() {
        return strengths.clone();
    }

    /** How many bins it has. */
    public int bins() {
        return strengths.length;
    }

    /** How many hertz apart its bins are. */
    public double apart() {
        return (double) rate / size;
    }

    /** The frequency of bin {@code k}. */
    public double hertz(final int k) {
        return k * apart();
    }

    /** The bin nearest {@code hertz}. */
    public int bin(final double hertz) {
        return (int) Math.clamp(Math.round(hertz / apart()), 0, strengths.length - 1);
    }

    /** How strong it is at bin {@code k}, in decibels under full scale. */
    public double decibels(final int k) {
        return Math.max(FLOOR, 20 * StrictMath.log10(Math.max(strengths[k], 1e-12)));
    }

    /** The strongest it is within a bin of {@code hertz}, in decibels, so a line between two bins is not missed. */
    public double near(final double hertz) {
        final int k = bin(hertz);
        double most = FLOOR;
        for (int i = Math.max(0, k - 1); i <= Math.min(strengths.length - 1, k + 1); i++) {
            most = Math.max(most, decibels(i));
        }
        return most;
    }

    /** The bin it is strongest at from {@code from} to {@code to} hertz. */
    public int strongest(final double from, final double to) {
        int best = bin(from);
        for (int k = bin(from); k <= bin(to); k++) {
            if (strengths[k] > strengths[best]) {
                best = k;
            }
        }
        return best;
    }
}
