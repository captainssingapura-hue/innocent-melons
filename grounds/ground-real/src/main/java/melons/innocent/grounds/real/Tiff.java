package melons.innocent.grounds.real;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * One elevation file read as it is needed: a tiled TIFF of one 32-bit height to a point, deflated, with the
 * floating-point predictor, written with the low byte first. It reads only its first picture, the full one, and only
 * the tiles asked of; a tile once read is kept. Nothing else a TIFF may be is understood, and anything else is
 * refused when the file is opened.
 */
final class Tiff {

    private static final int WIDTH = 256;
    private static final int HEIGHT = 257;
    private static final int BITS = 258;
    private static final int COMPRESSION = 259;
    private static final int PREDICTOR = 317;
    private static final int TILE_WIDTH = 322;
    private static final int TILE_HEIGHT = 323;
    private static final int TILE_OFFSETS = 324;
    private static final int TILE_COUNTS = 325;

    private final Path file;
    private final Map<Integer, long[]> tags = new HashMap<>();
    private final Map<Integer, float[]> tiles = new HashMap<>();

    Tiff(final Path file) {
        this.file = file;
        try (RandomAccessFile in = new RandomAccessFile(file.toFile(), "r")) {
            final ByteBuffer head = read(in, 0, 8);
            if (head.getShort(0) != 0x4949 || head.getShort(2) != 42) {
                throw new IllegalArgumentException(file + " is no TIFF written low byte first");
            }
            final long at = head.getInt(4) & 0xffffffffL;
            final int entries = read(in, at, 2).getShort(0) & 0xffff;
            final ByteBuffer all = read(in, at + 2, entries * 12);
            for (int entry = 0; entry < entries; entry++) {
                tags.put(all.getShort(entry * 12) & 0xffff, values(in, all, entry * 12));
            }
        } catch (final IOException failed) {
            throw new UncheckedIOException(failed);
        }
        if (one(COMPRESSION) != 8 || one(PREDICTOR) != 3 || one(BITS) != 32) {
            throw new IllegalArgumentException(file + " is not deflated 32-bit heights with the floating predictor");
        }
    }

    private ByteBuffer read(final RandomAccessFile in, final long at, final int bytes) throws IOException {
        final byte[] read = new byte[bytes];
        in.seek(at);
        in.readFully(read);
        return ByteBuffer.wrap(read).order(ByteOrder.LITTLE_ENDIAN);
    }

    /** An entry's values: shorts or longs, held in the entry itself where they fit and elsewhere where not. */
    private long[] values(final RandomAccessFile in, final ByteBuffer all, final int at) throws IOException {
        final int type = all.getShort(at + 2) & 0xffff;
        final int count = all.getInt(at + 4);
        final int size = type == 3 ? 2 : type == 4 ? 4 : 0;
        if (size == 0) {
            return new long[0];
        }
        final ByteBuffer held = count * size <= 4 ? all.slice(at + 8, 4).order(ByteOrder.LITTLE_ENDIAN)
                : read(in, all.getInt(at + 8) & 0xffffffffL, count * size);
        final long[] values = new long[count];
        for (int value = 0; value < count; value++) {
            values[value] = size == 2 ? held.getShort(value * 2) & 0xffff : held.getInt(value * 4) & 0xffffffffL;
        }
        return values;
    }

    private int one(final int tag) {
        final long[] values = tags.get(tag);
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException(file + " does not say its tag " + tag);
        }
        return (int) values[0];
    }

    int width() {
        return one(WIDTH);
    }

    int height() {
        return one(HEIGHT);
    }

    /** The height at a point of it, so far across from its left and down from its top. */
    float at(final int across, final int down) {
        final int wide = one(TILE_WIDTH);
        final int high = one(TILE_HEIGHT);
        final int tile = (down / high) * ((width() + wide - 1) / wide) + across / wide;
        return tiles.computeIfAbsent(tile, this::tile)[(down % high) * wide + across % wide];
    }

    private float[] tile(final int which) {
        final int wide = one(TILE_WIDTH);
        final int high = one(TILE_HEIGHT);
        final byte[] packed = new byte[(int) tags.get(TILE_COUNTS)[which]];
        final byte[] bytes = new byte[wide * high * 4];
        try (RandomAccessFile in = new RandomAccessFile(file.toFile(), "r")) {
            in.seek(tags.get(TILE_OFFSETS)[which]);
            in.readFully(packed);
            final Inflater inflater = new Inflater();
            inflater.setInput(packed);
            int filled = 0;
            while (filled < bytes.length && !inflater.finished()) {
                filled += inflater.inflate(bytes, filled, bytes.length - filled);
            }
            inflater.end();
        } catch (final IOException failed) {
            throw new UncheckedIOException(failed);
        } catch (final DataFormatException failed) {
            throw new IllegalArgumentException(file + ": tile " + which + " is not deflated data", failed);
        }
        final float[] heights = new float[wide * high];
        for (int row = 0; row < high; row++) {
            // each row is its bytes' differences, the most significant bytes of all its heights first
            final int from = row * wide * 4;
            for (int index = 1; index < wide * 4; index++) {
                bytes[from + index] += bytes[from + index - 1];
            }
            for (int column = 0; column < wide; column++) {
                heights[row * wide + column] = Float.intBitsToFloat((bytes[from + column] & 0xff) << 24
                        | (bytes[from + wide + column] & 0xff) << 16 | (bytes[from + 2 * wide + column] & 0xff) << 8
                        | bytes[from + 3 * wide + column] & 0xff);
            }
        }
        return heights;
    }
}
