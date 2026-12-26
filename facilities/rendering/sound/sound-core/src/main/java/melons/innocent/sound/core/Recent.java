package melons.innocent.sound.core;

/**
 * The last so many samples of a sound, kept as they come, for whoever wants to look at it: a window that draws its
 * wave and its spectrum, say. Given steps on one thread and read on another, so each of its two is held to one at a
 * time.
 */
public final class Recent {

    private final double[] kept;
    private int at;
    private long taken;

    /** The last {@code most} samples. */
    public Recent(final int most) {
        if (most < 1) {
            throw new IllegalArgumentException("some samples kept: " + most);
        }
        this.kept = new double[most];
    }

    /** {@code block} added after what came before. */
    public synchronized void added(final Block block) {
        for (int i = 0; i < block.size(); i++) {
            kept[at] = block.at(i);
            at = (at + 1) % kept.length;
        }
        taken += block.size();
    }

    /** The samples kept, oldest first; nothing where fewer have come. */
    public synchronized double[] samples() {
        final double[] out = new double[kept.length];
        for (int i = 0; i < kept.length; i++) {
            out[i] = kept[(at + i) % kept.length];
        }
        return out;
    }

    /**
     * What it looks like now: its last {@code shown} samples as the wave, and the spectrum of as many of its last as
     * {@code fourier} takes, at {@code rate} samples a second.
     */
    public Glimpse glimpse(final int shown, final Fourier fourier, final int rate) {
        final double[] all = samples();
        final double[] wave = new double[Math.min(shown, all.length)];
        System.arraycopy(all, all.length - wave.length, wave, 0, wave.length);
        return new Glimpse(wave, fourier.spectrum(all, rate));
    }

    /** How many samples have come, all told. */
    public synchronized long taken() {
        return taken;
    }
}
