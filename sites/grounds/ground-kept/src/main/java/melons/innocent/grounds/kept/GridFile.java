package melons.innocent.grounds.kept;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A grid of whole numbers as the bytes of a file: what kind of file it is, how long each of its squares is, and the
 * squares one after another. Where the grid lies and what its numbers mean is not in it. Any square may be had without
 * the others, and one can be put in the place of what it was.
 *
 * @param parting how the grid is parted
 */
record GridFile(Parting parting) {

    /** How every such file begins; another, whenever one of before could not be read any more. */
    private static final int FORM = 0x4C454131;

    byte[] bytes(final int[] numbers) {
        final List<Parting.Square> squares = parting.squares();
        final List<byte[]> packed = squares.parallelStream().map(square -> new PackedSquare(square.wide(), square
                .deep()).packed(cut(numbers, square))).toList();
        final ByteBuffer bytes = ByteBuffer.allocate(Integer.BYTES * (1 + packed.size()) + packed.stream().mapToInt(
                one -> one.length).sum()).putInt(FORM);
        packed.forEach(one -> bytes.putInt(one.length));
        packed.forEach(bytes::put);
        return bytes.array();
    }

    /** The numbers again; refused, where the bytes are not wholly those of such a grid. */
    int[] numbers(final byte[] from) {
        final List<Parting.Square> squares = parting.squares();
        final ByteBuffer bytes = ByteBuffer.wrap(from);
        try {
            if (bytes.getInt() != FORM) {
                throw new IllegalArgumentException("it is no grid of a form that is known");
            }
            final int[] begins = new int[squares.size() + 1];
            begins[0] = Integer.BYTES * (1 + squares.size());
            for (int at = 0; at < squares.size(); at++) {
                final int length = bytes.getInt();
                if (length <= 0 || length > from.length - begins[at]) {
                    throw new IllegalArgumentException("square " + at + " is said to be " + length + " long");
                }
                begins[at + 1] = begins[at] + length;
            }
            if (begins[squares.size()] != from.length) {
                throw new IllegalArgumentException("it is longer than its squares are");
            }
            final int[] numbers = new int[parting.columns() * parting.rows()];
            IntStream.range(0, squares.size()).parallel().forEach(at -> put(numbers, squares.get(at), new PackedSquare(
                    squares.get(at).wide(), squares.get(at).deep()).unpacked(Arrays.copyOfRange(from,
                            begins[at], begins[at + 1]))));
            return numbers;
        } catch (final BufferUnderflowException shorter) {
            throw new IllegalArgumentException("it is cut short", shorter);
        }
    }

    private int[] cut(final int[] numbers, final Parting.Square square) {
        final int[] cut = new int[square.count()];
        for (int row = 0; row < square.deep(); row++) {
            System.arraycopy(numbers, (square.row() + row) * parting.columns() + square.column(), cut, row * square
                    .wide(), square.wide());
        }
        return cut;
    }

    private void put(final int[] numbers, final Parting.Square square, final int[] cut) {
        for (int row = 0; row < square.deep(); row++) {
            System.arraycopy(cut, row * square.wide(), numbers, (square.row() + row) * parting.columns() + square
                    .column(), square.wide());
        }
    }
}
