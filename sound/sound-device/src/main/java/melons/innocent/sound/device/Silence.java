package melons.innocent.sound.device;

import java.util.Arrays;
import melons.innocent.sound.core.Block;

/**
 * Silence: what it is given goes nowhere. It counts it, and, kept, keeps it all, for a test to read; and it says why
 * it is silent, where there are no speakers to be had or none were wanted.
 */
public final class Silence implements Destination {

    private final boolean keeping;
    private final String why;
    private double[] kept = new double[0];
    private long samples;

    /** Silent for {@code why}, keeping what it is given or not. */
    public Silence(final boolean keeping, final String why) {
        this.keeping = keeping;
        this.why = why;
    }

    /** Silent, keeping what it is given: for tests. */
    public Silence() {
        this(true, "kept, for a test");
    }

    @Override
    public synchronized void played(final Block block) {
        if (keeping) {
            final int from = (int) samples;
            if (from + block.size() > kept.length) {
                kept = Arrays.copyOf(kept, Math.max(kept.length * 2, from + block.size()));
            }
            block.copied(kept, from);
        }
        samples += block.size();
    }

    @Override
    public synchronized long samples() {
        return samples;
    }

    /** Every sample it was given, in order, where it keeps them. */
    public synchronized double[] heard() {
        return Arrays.copyOf(kept, keeping ? (int) samples : 0);
    }

    @Override
    public String said() {
        return "silence: " + why;
    }

    @Override
    public void close() {
        // nothing is held
    }
}
