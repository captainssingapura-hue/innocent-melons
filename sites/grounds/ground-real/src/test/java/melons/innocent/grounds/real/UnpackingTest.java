package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Bytes packed by the plainest LZW there is and unpacked again are the bytes they were. */
class UnpackingTest {

    /** What is packed so far, the highest bit of each code first. */
    private static final class Packing {

        private final ByteArrayOutputStream out = new ByteArrayOutputStream();
        private int held;
        private int holds;

        private void code(final int code, final int bits) {
            held = held << bits | code;
            holds += bits;
            while (holds >= 8) {
                holds -= 8;
                out.write(held >>> holds);
                held &= (1 << holds) - 1;
            }
        }

        private byte[] packed(final byte[] bytes) {
            Map<String, Integer> codes = new HashMap<>();
            int bits = 9;
            code(256, bits);
            String run = "";
            for (final byte one : bytes) {
                final char next = (char) (one & 0xff);
                if (run.isEmpty() || codes.containsKey(run + next)) {
                    run += next;
                    continue;
                }
                code(run.length() == 1 ? run.charAt(0) : codes.get(run), bits);
                codes.put(run + next, 258 + codes.size());
                final int last = 257 + codes.size();
                run = "" + next;
                if (last == 4_094) {
                    code(256, bits);
                    codes = new HashMap<>();
                    bits = 9;
                } else if (last + 1 == 1 << bits) {
                    bits++;
                }
            }
            code(run.length() == 1 ? run.charAt(0) : codes.get(run), bits);
            code(257, bits);
            code(0, 7);
            return out.toByteArray();
        }
    }

    private byte[] bytes(final int size, final int sorts) {
        final Random chance = new Random(3);
        final byte[] bytes = new byte[size];
        for (int at = 0; at < size; at++) {
            bytes[at] = (byte) (chance.nextInt(sorts) * 37);
        }
        return bytes;
    }

    @Test
    void theyAreTheBytesTheyWere() {
        for (final byte[] bytes : new byte[][] {bytes(1, 1), new byte[70_000], bytes(100_000, 2), bytes(60_000, 256)}) {
            assertArrayEquals(bytes, new Unpacking(new Packing().packed(bytes), bytes.length).all());
        }
    }

    @Test
    void tooFewOfThemOrACodeThatStandsForNothingIsRefused() {
        final byte[] packed = new Packing().packed(bytes(500, 9));
        assertThrows(IllegalArgumentException.class, () -> new Unpacking(packed, 501).all());
        final Packing wrong = new Packing();
        wrong.code(256, 9);
        wrong.code(65, 9);
        wrong.code(300, 9);
        wrong.code(0, 9);
        assertThrows(IllegalArgumentException.class, () -> new Unpacking(wrong.out.toByteArray(), 50).all());
    }
}
