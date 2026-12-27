package melons.innocent.earth.heights;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntToDoubleFunction;
import java.util.zip.Deflater;

/**
 * A small file written as the published one is, bytes for bytes the same way: a grid {@code z} of the whole Earth in
 * two-way blocks of four-byte numbers, and {@code lat}, how far north each row is, in one of eight-byte ones.
 */
final class Published {

    private static final int DOWN = 5;
    private static final int ACROSS = 12;

    private final ByteBuffer all = ByteBuffer.allocate(1 << 20).order(ByteOrder.LITTLE_ENDIAN);

    /** The height of a cell, rows counted from the south as the file has them. */
    interface Cell {

        double metres(int row, int column);
    }

    /** The bytes of one with so many rows, and twice as many columns. */
    byte[] file(final int high, final Cell cell) {
        final int wide = 2 * high;
        all.position(48);
        final List<long[]> blocks = new ArrayList<>();
        for (int row = 0; row < high; row += DOWN) {
            for (int column = 0; column < wide; column += ACROSS) {
                final int top = row;
                final int left = column;
                blocks.add(block(DOWN * ACROSS, 4, one -> top + one / ACROSS < high && left + one % ACROSS < wide ? cell
                        .metres(top + one / ACROSS, left + one % ACROSS) : -99_999, row, column));
            }
        }
        final long heights = grid(blocks, 4, new int[]{high, wide}, new int[]{DOWN, ACROSS});
        final long[] rows = block(high, 8, row -> -90 + (row + 0.5) * 180 / high, 0);
        final long north = grid(List.of(rows), 8, new int[]{high}, new int[]{high});
        final long root = header(List.of(message(6, link("lat", north)), message(6, link("z", heights))));
        final int size = all.position();
        all.put(0, new byte[]{(byte) 0x89, 'H', 'D', 'F', '\r', '\n', 0x1a, '\n', 2, 8, 8, 0});
        all.putLong(12, 0).putLong(20, -1).putLong(28, size).putLong(36, root);
        final byte[] file = new byte[size];
        all.get(0, file);
        return file;
    }

    /** One block written: where it is, how long, and which of the grid's cells is its first. */
    private long[] block(final int many, final int size, final IntToDoubleFunction numbers, final int... first) {
        final ByteBuffer plain = ByteBuffer.allocate(many * size).order(ByteOrder.LITTLE_ENDIAN);
        for (int one = 0; one < many; one++) {
            if (size == 4) {
                plain.putFloat((float) numbers.applyAsDouble(one));
            } else {
                plain.putDouble(numbers.applyAsDouble(one));
            }
        }
        final byte[] shuffled = new byte[many * size];
        for (int at = 0; at < shuffled.length; at++) {
            shuffled[at % size * many + at / size] = plain.get(at);
        }
        final byte[] packed = new byte[shuffled.length + 64];
        try (Deflater deflater = new Deflater()) {
            deflater.setInput(shuffled);
            deflater.finish();
            final int length = deflater.deflate(packed);
            final long at = all.position();
            all.put(packed, 0, length);
            return first.length == 1 ? new long[]{at, length, first[0]} : new long[]{at, length, first[0], first[1]};
        }
    }

    /** A grid's tree and its header written, and where the header is. */
    private long grid(final List<long[]> blocks, final int size, final int[] extent, final int[] block) {
        final long tree = all.position();
        words("TREE").put((byte) 1).put((byte) 0).putShort((short) blocks.size()).putLong(-1).putLong(-1);
        for (final long[] one : blocks) {
            all.putInt((int) one[1]).putInt(0);
            for (int way = 2; way < one.length; way++) {
                all.putLong(one[way]);
            }
            all.putLong(0).putLong(one[0]);
        }
        final ByteBuffer space = made(4 + 8 * extent.length).put((byte) 2).put((byte) extent.length)
                .putShort((short) 0);
        final ByteBuffer layout = made(15 + 4 * block.length).put((byte) 3).put((byte) 2).put((byte) (block.length + 1))
                .putLong(tree);
        for (int way = 0; way < extent.length; way++) {
            space.putLong(extent[way]);
            layout.putInt(block[way]);
        }
        layout.putInt(size);
        final ByteBuffer type = made(8).put((byte) 0x11).put(new byte[]{0x20, 0x1f, 0}).putInt(size);
        final ByteBuffer packing = made(22).put((byte) 2).put((byte) 2).putShort((short) 2).putShort((short) 1)
                .putShort((short) 1).putInt(size).putShort((short) 1).putShort((short) 0).putShort((short) 1).putInt(5);
        // the last two in a piece of their own, as a long header goes on elsewhere
        final byte[] more = joined(List.of(message(11, packing), message(8, layout)));
        final long there = all.position();
        words("OCHK").put(more).putInt(0);
        final ByteBuffer goesOn = made(16).putLong(there).putLong(more.length + 8L);
        return header(List.of(message(1, space), message(3, type), message(16, goesOn)));
    }

    private long header(final List<byte[]> messages) {
        final byte[] said = joined(messages);
        final long at = all.position();
        words("OHDR").put((byte) 2).put((byte) 0x0d).putShort((short) said.length).put(said).putInt(0);
        return at;
    }

    private byte[] message(final int kind, final ByteBuffer said) {
        return made(6 + said.capacity()).put((byte) kind).putShort((short) said.capacity()).put((byte) 0).putShort(
                (short) 0).put(said.array()).array();
    }

    private ByteBuffer link(final String name, final long to) {
        return made(11 + name.length() + 8).put((byte) 1).put((byte) 4).putLong(0).put((byte) name.length()).put(name
                .getBytes(StandardCharsets.UTF_8)).putLong(to);
    }

    private byte[] joined(final List<byte[]> parts) {
        final ByteArrayOutputStream joined = new ByteArrayOutputStream();
        parts.forEach(joined::writeBytes);
        return joined.toByteArray();
    }

    private ByteBuffer words(final String said) {
        return all.put(said.getBytes(StandardCharsets.UTF_8));
    }

    private ByteBuffer made(final int bytes) {
        return ByteBuffer.allocate(bytes).order(ByteOrder.LITTLE_ENDIAN);
    }
}
