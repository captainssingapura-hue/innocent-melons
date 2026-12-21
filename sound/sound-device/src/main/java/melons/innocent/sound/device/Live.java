package melons.innocent.sound.device;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Recent;
import melons.innocent.sound.core.Voice;

/**
 * A voice played live from facts that may be changed at any moment, as a bench's controls change them: each step
 * the voice told the latest facts, its samples handed to a destination and to whatever looks at them. Stepped by
 * hand, or on a thread of its own that keeps as much waiting in a paced destination as it is to hold, and otherwise
 * goes at the steps' own pace.
 *
 * @param <F> what the voice is told
 * @param <S> its state
 */
public final class Live<F, S> implements AutoCloseable {

    private final Playing<F, S> playing;
    private final Destination to;
    private final Recent recent;
    private final Rate rate;
    private final AtomicReference<F> told;
    private final AtomicBoolean going = new AtomicBoolean();
    private Thread stepping;
    private long step;

    /** {@code voice}, first told {@code first}, into {@code to} and {@code recent}, at {@code rate}. */
    public Live(final Voice<F, S> voice, final F first, final Destination to, final Recent recent, final Rate rate) {
        this.playing = new Playing<>(voice, first);
        this.to = to;
        this.recent = recent;
        this.rate = rate;
        this.told = new AtomicReference<>(first);
    }

    /** From now on, {@code facts}. */
    public void told(final F facts) {
        told.set(facts);
    }

    /** One step, told the latest facts: its samples. */
    public synchronized Block stepped() {
        final Block block = playing.next(told.get(), new Tick(step, rate.steps()));
        step++;
        to.played(block);
        recent.added(block);
        return block;
    }

    /** Stepped on a thread of its own from now until it is closed. */
    public void started() {
        going.set(true);
        stepping = Thread.ofPlatform().daemon().name("a live voice").start(this::stepping);
    }

    private void stepping() {
        final long began = System.nanoTime();
        final int ahead = 3 * rate.perStep() * 2;
        while (going.get()) {
            if (to.paced() ? to.waiting() < ahead : step * 1e9 / rate.steps() < System.nanoTime() - began) {
                stepped();
            } else {
                try {
                    Thread.sleep(2);
                } catch (final InterruptedException interrupted) {
                    return;
                }
            }
        }
    }

    @Override
    public void close() {
        going.set(false);
        if (stepping != null) {
            try {
                stepping.join(500);
            } catch (final InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        }
        to.close();
    }
}
