package melons.innocent.sound.device;

import melons.innocent.sound.core.Block;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Another destination, what goes to it made louder or quieter by a knob: nought is silent, one as it was made.
 * The other outlives it: closed, it lets that be, so another engine can be heard there.
 */
public final class Louder implements Destination {

    private final Destination to;
    private final AtomicReference<Double> knob;

    /** {@code to}, turned up as {@code knob} is at the time. */
    public Louder(final Destination to, final AtomicReference<Double> knob) {
        this.to = to;
        this.knob = knob;
    }

    @Override
    public void played(final Block block) {
        final double loud = knob.get();
        final double[] samples = block.samples();
        for (int k = 0; k < samples.length; k++) {
            samples[k] *= loud;
        }
        to.played(new Block(samples));
    }

    @Override
    public long samples() {
        return to.samples();
    }

    @Override
    public String said() {
        return to.said();
    }

    @Override
    public boolean paced() {
        return to.paced();
    }

    @Override
    public int waiting() {
        return to.waiting();
    }

    @Override
    public long dry() {
        return to.dry();
    }

    @Override
    public void close() {
        // the one it goes to is its owner's to close
    }
}
