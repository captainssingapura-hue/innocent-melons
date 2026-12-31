package melons.innocent.grounds.kept;

import java.io.ByteArrayOutputStream;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * The whole numbers of one square of a grid, packed: each as it is, or by how much it is off what the three before it
 * lead to expect, whichever comes out shorter. Their lowest bytes stand together, then the next, as many as are
 * needed; and all of it is deflated.
 *
 * @param wide how many numbers are in a row
 * @param deep how many rows there are
 */
record PackedSquare(int wide, int deep) {

    private static final int EXPECTED = 0x10;
    private static final int BYTES = 0x0F;
    private static final int MOST = 4;

    byte[] packed(final int[] numbers) {
        final byte[] plain = deflated(numbers, 0);
        final byte[] off = deflated(offExpected(numbers), EXPECTED);
        return off.length < plain.length ? off : plain;
    }

    /** The numbers again; refused, where the bytes are not wholly those of such a square. */
    int[] unpacked(final byte[] packed) {
        final byte[] head = new byte[1];
        final Inflater inflater = new Inflater();
        try {
            inflater.setInput(packed);
            filled(inflater, head);
            final int bytes = head[0] & BYTES;
            if (bytes > MOST || (head[0] & ~(BYTES | EXPECTED)) != 0) {
                throw new IllegalArgumentException("no square is packed as " + head[0]);
            }
            final byte[] all = new byte[bytes * wide * deep];
            filled(inflater, all);
            if (inflater.inflate(new byte[1]) != 0 || !inflater.finished() || inflater.getRemaining() != 0) {
                throw new IllegalArgumentException("a square has more in it than its numbers");
            }
            final int[] numbers = numbers(all, bytes);
            return (head[0] & EXPECTED) == 0 ? numbers : asExpected(numbers);
        } catch (final DataFormatException wrong) {
            throw new IllegalArgumentException("a square is not to be unpacked", wrong);
        } finally {
            inflater.end();
        }
    }

    private void filled(final Inflater inflater, final byte[] wanted) throws DataFormatException {
        int filled = 0;
        while (filled < wanted.length) {
            final int now = inflater.inflate(wanted, filled, wanted.length - filled);
            if (now == 0) {
                throw new IllegalArgumentException("a square is cut short");
            }
            filled += now;
        }
    }

    private byte[] deflated(final int[] numbers, final int how) {
        int all = 0;
        for (final int one : numbers) {
            all |= folded(one);
        }
        final int bytes = (Integer.SIZE - Integer.numberOfLeadingZeros(all) + Byte.SIZE - 1) / Byte.SIZE;
        final byte[] plain = new byte[1 + bytes * numbers.length];
        plain[0] = (byte) (how | bytes);
        for (int at = 0; at < numbers.length; at++) {
            for (int part = 0; part < bytes; part++) {
                plain[1 + part * numbers.length + at] = (byte) (folded(numbers[at]) >>> part * Byte.SIZE);
            }
        }
        final Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        try {
            deflater.setInput(plain);
            deflater.finish();
            final ByteArrayOutputStream packed = new ByteArrayOutputStream();
            final byte[] some = new byte[8_192];
            while (!deflater.finished()) {
                packed.write(some, 0, deflater.deflate(some));
            }
            return packed.toByteArray();
        } finally {
            deflater.end();
        }
    }

    private int[] numbers(final byte[] all, final int bytes) {
        final int[] numbers = new int[wide * deep];
        for (int at = 0; at < numbers.length; at++) {
            int folded = 0;
            for (int part = 0; part < bytes; part++) {
                folded |= (all[part * numbers.length + at] & 0xff) << part * Byte.SIZE;
            }
            numbers[at] = folded >>> 1 ^ -(folded & 1);
        }
        return numbers;
    }

    /** A number, whether more or less than nothing, as one that is small where it is near nothing. */
    private int folded(final int number) {
        return number << 1 ^ number >> Integer.SIZE - 1;
    }

    private int[] offExpected(final int[] numbers) {
        final int[] off = new int[numbers.length];
        for (int at = 0; at < numbers.length; at++) {
            off[at] = numbers[at] - expected(numbers, at);
        }
        return off;
    }

    private int[] asExpected(final int[] off) {
        for (int at = 0; at < off.length; at++) {
            off[at] += expected(off, at);
        }
        return off;
    }

    /** What the number at a place would be, were the ground even from those before it on. */
    private int expected(final int[] numbers, final int at) {
        final boolean first = at % wide == 0;
        if (at < wide) {
            return first ? 0 : numbers[at - 1];
        }
        return first ? numbers[at - wide] : numbers[at - 1] + numbers[at - wide] - numbers[at - wide - 1];
    }
}
