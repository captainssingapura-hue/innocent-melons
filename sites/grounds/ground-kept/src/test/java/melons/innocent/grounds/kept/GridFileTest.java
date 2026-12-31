package melons.innocent.grounds.kept;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A grid as bytes and back: whatever its numbers are they come back, and bytes that are not a grid's are refused. */
class GridFileTest {

    private static final Parting PARTING = new Parting(-37, 5, 70, 41, 16);

    private int[] numbers(final int most) {
        final Random random = new Random(3);
        return random.ints(PARTING.columns() * PARTING.rows(), -most, most).toArray();
    }

    @Test
    void itsSquaresAreCutWhereWholeOnesLieAndHoldAllOfIt() {
        final List<Parting.Square> squares = PARTING.squares();
        assertEquals(new Parting.Square(0, 0, 5, 11), squares.getFirst());
        assertEquals(new Parting.Square(5, 0, 16, 11), squares.get(1));
        assertEquals(70 * 41, squares.stream().mapToInt(Parting.Square::count).sum());
    }

    @Test
    void whateverNumbersThereAreComeBack() {
        for (final int most : new int[] {1, 100, 40_000, Integer.MAX_VALUE}) {
            final int[] numbers = numbers(most);
            numbers[7] = Integer.MIN_VALUE;
            numbers[8] = Integer.MAX_VALUE;
            assertArrayEquals(numbers, new GridFile(PARTING).numbers(new GridFile(PARTING).bytes(numbers)));
        }
        final int[] none = new int[PARTING.columns() * PARTING.rows()];
        assertArrayEquals(none, new GridFile(PARTING).numbers(new GridFile(PARTING).bytes(none)));
    }

    @Test
    void evenGroundTakesNextToNothing() {
        final Parting large = new Parting(0, 0, 512, 512, 64);
        final int[] even = new int[512 * 512];
        Arrays.setAll(even, at -> 40_000 + at % 512 * 13 - at / 512 * 7);
        assertTrue(new GridFile(large).bytes(even).length < even.length / 20);
    }

    @Test
    void oneNumberChangedIsOneSquareChanged() {
        final int[] numbers = numbers(900);
        final List<ByteBuffer> was = squares(new GridFile(PARTING).bytes(numbers));
        numbers[20 * 70 + 30] += 1;
        final List<ByteBuffer> now = squares(new GridFile(PARTING).bytes(numbers));
        final List<Parting.Square> changed = IntStream.range(0, was.size()).filter(at -> !was.get(at).equals(now.get(
                at))).mapToObj(PARTING.squares()::get).toList();
        assertEquals(List.of(new Parting.Square(21, 11, 16, 16)), changed);
    }

    /** The bytes of each of its squares. */
    private List<ByteBuffer> squares(final byte[] file) {
        final ByteBuffer bytes = ByteBuffer.wrap(file);
        bytes.getInt();
        final int[] lengths = PARTING.squares().stream().mapToInt(square -> bytes.getInt()).toArray();
        return Arrays.stream(lengths).mapToObj(length -> {
            final byte[] square = new byte[length];
            bytes.get(square);
            return ByteBuffer.wrap(square);
        }).toList();
    }

    @Test
    void bytesThatAreNotAGridsAreRefused() {
        final byte[] bytes = new GridFile(PARTING).bytes(numbers(900));
        for (int length = 0; length < bytes.length; length += 97) {
            final byte[] cut = Arrays.copyOf(bytes, length);
            assertThrows(IllegalArgumentException.class, () -> new GridFile(PARTING).numbers(cut));
        }
        assertThrows(IllegalArgumentException.class, () -> new GridFile(PARTING).numbers(Arrays.copyOf(bytes,
                bytes.length + 1)));
        assertThrows(IllegalArgumentException.class, () -> new GridFile(new Parting(-37, 5, 71, 41, 16)).numbers(
                bytes));
        final Random random = new Random(5);
        for (int one = 0; one < 2_000; one++) {
            final byte[] changed = bytes.clone();
            changed[random.nextInt(bytes.length)] ^= (byte) (1 << random.nextInt(8));
            try {
                assertEquals(70 * 41, new GridFile(PARTING).numbers(changed).length);
            } catch (final IllegalArgumentException refused) {
                assertTrue(refused.getMessage() != null, "it is refused and nothing else");
            }
        }
    }

    @Test
    void noGridIsLargerThanAnyPlaceNeeds() {
        assertThrows(IllegalArgumentException.class, () -> new Parting(0, 0, 100_000, 100_000, 64));
        assertThrows(IllegalArgumentException.class, () -> new Parting(Integer.MAX_VALUE, 0, 10, 10, 64));
        assertThrows(IllegalArgumentException.class, () -> new Parting(0, Integer.MIN_VALUE, 10, 10, 64));
        assertThrows(IllegalArgumentException.class, () -> new Parting(0, 0, 10, 10, 0));
        assertThrows(IllegalArgumentException.class, () -> new Parting(0, 0, 10, 0, 64));
    }
}
