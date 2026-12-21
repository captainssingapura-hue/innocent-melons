package melons.innocent.sound.device;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Rate;

/**
 * A WAV file, written as the sound is made: one channel of 16-bit samples at the sound's rate, a sample going to the
 * nearest of the 65,535 steps between minus one and one, its header written first with no length and put right when
 * it is closed. Our own writing: the format's header is 44 bytes, every number in it little-endian.
 */
public final class WavFile implements Destination {

    private static final int HEADER = 44;
    private static final int BYTES = 2;
    private static final double FULL = 32_767;

    private final Path path;
    private final Rate rate;
    private final FileChannel channel;
    private long samples;

    /** A file at {@code path} at {@code rate}, made afresh. */
    public WavFile(final Path path, final Rate rate) {
        this.path = path.toAbsolutePath();
        this.rate = rate;
        try {
            if (this.path.getParent() != null) {
                Files.createDirectories(this.path.getParent());
            }
            this.channel = FileChannel.open(this.path, StandardOpenOption.CREATE, StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING);
            written(header(0), 0);
        } catch (final IOException failed) {
            throw new UncheckedIOException("the sound's file could not be made at " + this.path, failed);
        }
    }

    /** At 48,000 samples a second. */
    public WavFile(final Path path) {
        this(path, new Rate());
    }

    @Override
    public synchronized void played(final Block block) {
        final ByteBuffer bytes = ByteBuffer.allocate(block.size() * BYTES).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < block.size(); i++) {
            bytes.putShort((short) Math.round(Math.clamp(block.at(i), -1, 1) * FULL));
        }
        bytes.flip();
        try {
            written(bytes, HEADER + samples * BYTES);
        } catch (final IOException failed) {
            throw new UncheckedIOException("the sound could not be written to " + path, failed);
        }
        samples += block.size();
    }

    @Override
    public synchronized long samples() {
        return samples;
    }

    @Override
    public String said() {
        return "a file: " + path;
    }

    @Override
    public synchronized void close() {
        try (channel) {
            written(header(samples * BYTES), 0);
        } catch (final IOException failed) {
            throw new UncheckedIOException("the sound's file could not be finished at " + path, failed);
        }
    }

    private void written(final ByteBuffer bytes, final long at) throws IOException {
        long to = at;
        while (bytes.hasRemaining()) {
            to += channel.write(bytes, to);
        }
    }

    /** The header for {@code data} bytes of samples. */
    private ByteBuffer header(final long data) {
        final ByteBuffer head = ByteBuffer.allocate(HEADER).order(ByteOrder.LITTLE_ENDIAN);
        head.put("RIFF".getBytes(java.nio.charset.StandardCharsets.US_ASCII)).putInt((int) (36 + data));
        head.put("WAVEfmt ".getBytes(java.nio.charset.StandardCharsets.US_ASCII)).putInt(16);
        head.putShort((short) 1).putShort((short) 1).putInt(rate.samples()).putInt(rate.samples() * BYTES);
        head.putShort((short) BYTES).putShort((short) 16);
        head.put("data".getBytes(java.nio.charset.StandardCharsets.US_ASCII)).putInt((int) data);
        return head.flip();
    }
}
