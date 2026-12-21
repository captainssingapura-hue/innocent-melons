package melons.innocent.sound.device;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import melons.innocent.sound.core.Block;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A WAV file reads back as the samples it was given, each one of the 65,535 steps between minus one and one, read by
 * the format's own header: one channel, 16 bits, 48,000 a second, its length right once it is closed.
 */
class WavFileTest {

    @Test
    void theFileWrittenReadsBackAsTheSamplesGiven(@TempDir final Path folder) throws IOException {
        final double[] given = new double[1_234];
        for (int i = 0; i < given.length; i++) {
            given[i] = Math.round(32_767 * StrictMath.sin(i * 0.05) * (i % 7 == 0 ? 1 : 0.6)) / 32_767.0;
        }
        final Path path = folder.resolve("given.wav");
        try (WavFile file = new WavFile(path)) {
            file.played(new Block(java.util.Arrays.copyOf(given, 400)));
            file.played(new Block(java.util.Arrays.copyOfRange(given, 400, given.length)));
            assertEquals(given.length, file.samples());
        }
        final ByteBuffer bytes = ByteBuffer.wrap(Files.readAllBytes(path)).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals("RIFF", text(bytes, 0));
        assertEquals(36 + 2 * given.length, bytes.getInt(4));
        assertEquals("WAVEfmt ", text(bytes, 8) + text(bytes, 12));
        assertEquals(1, bytes.getShort(20));
        assertEquals(1, bytes.getShort(22));
        assertEquals(48_000, bytes.getInt(24));
        assertEquals(16, bytes.getShort(34));
        assertEquals("data", text(bytes, 36));
        assertEquals(2 * given.length, bytes.getInt(40));
        final double[] read = new double[given.length];
        for (int i = 0; i < read.length; i++) {
            read[i] = bytes.getShort(44 + 2 * i) / 32_767.0;
        }
        assertArrayEquals(given, read);
    }

    private String text(final ByteBuffer bytes, final int at) {
        final byte[] four = new byte[4];
        bytes.get(at, four);
        return new String(four, StandardCharsets.US_ASCII);
    }
}
