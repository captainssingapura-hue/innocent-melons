package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Bytes packed by the plainest LZW there is and unpacked again are the bytes they were. */
class UnpackingTest {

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
        assertThrows(IllegalArgumentException.class, () -> new Unpacking(wrong.bytes(), 50).all());
    }
}
