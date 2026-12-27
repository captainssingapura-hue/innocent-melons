package melons.innocent.earth.heights;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * A grid of numbers in an HDF5 file, kept there in blocks, each packed by itself.
 *
 * @param bytes  the file's bytes
 * @param high   how many rows it has
 * @param wide   how many columns
 * @param down   how many rows a block has
 * @param across how many columns
 * @param size   how many bytes a number is: 4 or 8
 * @param all    its blocks
 */
record Blocks(Bytes bytes, int high, int wide, int down, int across, int size, List<Block> all) {

    /**
     * One of them.
     *
     * @param row    its first row in the grid
     * @param column its first column
     * @param at     where it is in the file
     * @param packed how many bytes it is there
     */
    record Block(int row, int column, long at, int packed) {
    }

    Blocks {
        all = List.copyOf(all);
        if (size != Float.BYTES && size != Double.BYTES) {
            throw new IllegalStateException("numbers of " + size + " bytes are not read here");
        }
        final long needed = (long) Math.ceilDiv(high, down) * Math.ceilDiv(wide, across);
        if (all.size() != needed) {
            throw new IllegalStateException("the grid has " + all.size() + " blocks of the " + needed + " it is of");
        }
    }

    /** A block's numbers, by rows; those of a block that goes over the grid's edge are there as the others are. */
    double[] numbers(final Block block) {
        final byte[] loose = loose(block);
        final int many = down * across;
        // the first bytes of all the numbers are together, then the second ones, and so on
        final byte[] number = new byte[size];
        final ByteBuffer read = ByteBuffer.wrap(number).order(ByteOrder.LITTLE_ENDIAN);
        final double[] numbers = new double[many];
        for (int one = 0; one < many; one++) {
            for (int part = 0; part < size; part++) {
                number[part] = loose[part * many + one];
            }
            numbers[one] = size == Float.BYTES ? read.getFloat(0) : read.getDouble(0);
        }
        return numbers;
    }

    private byte[] loose(final Block block) {
        final byte[] loose = new byte[Math.multiplyExact(down * across, size)];
        try (Inflater inflater = new Inflater()) {
            inflater.setInput(bytes.some(block.at(), block.packed()));
            int done = 0;
            while (done < loose.length) {
                final int more = inflater.inflate(loose, done, loose.length - done);
                if (more == 0) {
                    throw new IllegalStateException("a block ends before it is full: " + block);
                }
                done += more;
            }
            return loose;
        } catch (final DataFormatException spoilt) {
            throw new IllegalStateException("a block is spoilt: " + block, spoilt);
        }
    }
}
