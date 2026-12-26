package melons.innocent.sound.core;

import java.util.Arrays;

/**
 * A stretch of sound: its samples, one after another, each between minus one and one where it is heard; a step's,
 * most often. A value: what it was made with is copied in, and what it gives out is a copy.
 *
 * @param samples the samples
 */
public record Block(double[] samples) {

    public Block {
        samples = samples.clone();
    }

    /** {@code count} samples of nothing. */
    public Block(final int count) {
        this(new double[count]);
    }

    @Override
    public double[] samples() {
        return samples.clone();
    }

    /** How many samples it has. */
    public int size() {
        return samples.length;
    }

    /** Sample {@code i}. */
    public double at(final int i) {
        return samples[i];
    }

    /** Its samples copied into {@code into} from {@code from}. */
    public void copied(final double[] into, final int from) {
        System.arraycopy(samples, 0, into, from, samples.length);
    }

    /** The loudest it is, by the furthest any sample is from nothing. */
    public double loudest() {
        double most = 0;
        for (final double s : samples) {
            most = Math.max(most, Math.abs(s));
        }
        return most;
    }

    /** How loud it is on the whole: the root of its samples' mean square. */
    public double level() {
        double sum = 0;
        for (final double s : samples) {
            sum += s * s;
        }
        return samples.length == 0 ? 0 : Math.sqrt(sum / samples.length);
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Block block && Arrays.equals(samples, block.samples);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(samples);
    }

    @Override
    public String toString() {
        return "a block of " + samples.length + " samples";
    }
}
