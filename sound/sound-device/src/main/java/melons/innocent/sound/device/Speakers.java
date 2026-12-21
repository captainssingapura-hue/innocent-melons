package melons.innocent.sound.device;

import java.util.concurrent.atomic.AtomicBoolean;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Rate;

/**
 * The machine's speakers, by Java's own plain line of samples: 16-bit, one channel, at the sound's rate. The run's
 * samples go into a {@link Cushion}; a thread of the speakers' own takes them out a little at a time and writes them
 * to the line, which takes them as fast as they are heard. So the run is never held up by the speakers, and what
 * they hear is faded where the run falls behind or gets ahead. Refused, as the line is, where there is none.
 */
public final class Speakers implements Destination {

    /** How much of the sound is taken to the line at a time, and how much the line itself holds, in seconds. */
    private static final double PIECE = 0.005;
    private static final double LINE = 0.02;
    private static final double FULL = 32_767;

    private final SourceDataLine line;
    private final Cushion cushion;
    private final Thread feeding;
    private final AtomicBoolean going = new AtomicBoolean(true);
    private long samples;

    /** The speakers at {@code rate}, some {@code cushioned} seconds waiting before they are heard. */
    public Speakers(final Rate rate, final double cushioned) throws LineUnavailableException {
        final AudioFormat format = new AudioFormat(rate.samples(), 16, 1, true, false);
        this.line = AudioSystem.getSourceDataLine(format);
        line.open(format, 2 * rate.of(LINE));
        line.start();
        this.cushion = new Cushion(rate.of(cushioned), rate.of(0.002));
        this.feeding = Thread.ofPlatform().daemon().name("the speakers").start(() -> fed(rate.of(PIECE)));
    }

    /** At 48,000 samples a second, some 50 ms waiting: three frames. */
    public Speakers() throws LineUnavailableException {
        this(new Rate(), 0.05);
    }

    private void fed(final int piece) {
        final double[] taken = new double[piece];
        final byte[] bytes = new byte[2 * piece];
        while (going.get()) {
            cushion.take(taken);
            for (int i = 0; i < piece; i++) {
                final int s = (int) Math.round(Math.clamp(taken[i], -1, 1) * FULL);
                bytes[2 * i] = (byte) s;
                bytes[2 * i + 1] = (byte) (s >> 8);
            }
            line.write(bytes, 0, bytes.length);
        }
    }

    @Override
    public synchronized void played(final Block block) {
        cushion.put(block.samples());
        samples += block.size();
    }

    @Override
    public synchronized long samples() {
        return samples;
    }

    @Override
    public boolean paced() {
        return true;
    }

    @Override
    public int waiting() {
        return cushion.waiting();
    }

    @Override
    public long dry() {
        return cushion.dry();
    }

    @Override
    public String said() {
        return "the speakers: " + line.getLineInfo() + "; dry " + cushion.dry() + " times, "
                + cushion.dropped() + " samples let go";
    }

    @Override
    public void close() {
        going.set(false);
        try {
            feeding.join(500);
        } catch (final InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
        line.stop();
        line.flush();
        line.close();
    }
}
