package melons.innocent.grounds.real;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * What a tiled TIFF says of itself before any of its picture is read: how large it is, how it is cut into tiles and
 * where each lies in the file, and where on the Earth its corner is. It is the part every reader of such a file has
 * in common; how a tile is packed and what its numbers mean are each reader's own. It reads only the first picture of
 * a file, and nothing of the picture itself but a tile's bytes as they are packed.
 */
final class Contents {

    static final int WIDTH = 256;
    static final int HEIGHT = 257;
    static final int BITS = 258;
    static final int COMPRESSION = 259;
    static final int PREDICTOR = 317;
    static final int TILE_WIDTH = 322;
    static final int TILE_HEIGHT = 323;
    static final int TILE_OFFSETS = 324;
    static final int TILE_COUNTS = 325;
    static final int SCALE = 33550;
    static final int TIED = 33922;
    static final int PLACED = 34264;
    static final int KEYS = 34735;

    private static final int SHORT = 3;
    private static final int LONG = 4;
    private static final int DOUBLE = 12;

    private final Path file;
    private final Map<Integer, double[]> said = new HashMap<>();
    private final ByteOrder order;

    Contents(final Path file) {
        this.file = file;
        try (RandomAccessFile in = new RandomAccessFile(file.toFile(), "r")) {
            this.order = read(in, 0, 1, ByteOrder.LITTLE_ENDIAN).get(0) == 'M' ? ByteOrder.BIG_ENDIAN
                    : ByteOrder.LITTLE_ENDIAN;
            final ByteBuffer head = read(in, 0, 8);
            if (head.get(0) != head.get(1) || head.getShort(2) != 42) {
                throw new IllegalArgumentException(file + " is no TIFF");
            }
            final long at = head.getInt(4) & 0xffffffffL;
            final int entries = read(in, at, 2).getShort(0) & 0xffff;
            final ByteBuffer all = read(in, at + 2, entries * 12);
            for (int entry = 0; entry < entries; entry++) {
                said.put(all.getShort(entry * 12) & 0xffff, values(in, all, entry * 12));
            }
        } catch (final IOException failed) {
            throw new UncheckedIOException(failed);
        }
    }

    private ByteBuffer read(final RandomAccessFile in, final long at, final int bytes) throws IOException {
        return read(in, at, bytes, order);
    }

    private ByteBuffer read(final RandomAccessFile in, final long at, final int bytes, final ByteOrder first)
            throws IOException {
        final byte[] read = new byte[bytes];
        in.seek(at);
        in.readFully(read);
        return ByteBuffer.wrap(read).order(first);
    }

    /** An entry's values: shorts, longs or doubles, held in the entry itself where they fit and elsewhere where not. */
    private double[] values(final RandomAccessFile in, final ByteBuffer all, final int at) throws IOException {
        final int type = all.getShort(at + 2) & 0xffff;
        final int count = all.getInt(at + 4);
        final int size = type == SHORT ? 2 : type == LONG ? 4 : type == DOUBLE ? 8 : 0;
        if (size == 0) {
            return new double[0];
        }
        final ByteBuffer held = (long) count * size <= 4 ? all.slice(at + 8, 4).order(order)
                : read(in, all.getInt(at + 8) & 0xffffffffL, count * size);
        final double[] values = new double[count];
        for (int value = 0; value < count; value++) {
            values[value] = size == 2 ? held.getShort(value * 2) & 0xffff : size == 4 ? held.getInt(value * 4)
                    & 0xffffffffL : held.getDouble(value * 8);
        }
        return values;
    }

    /** The file it is of. */
    Path file() {
        return file;
    }

    /** Which byte of a number it is written with first. */
    ByteOrder order() {
        return order;
    }

    /** What it says under a key of where it lies: the number of its grid, say. Refused, where it does not say it. */
    int key(final int key) {
        final double[] keys = said.getOrDefault(KEYS, new double[0]);
        for (int at = 4; at + 3 < keys.length; at += 4) {
            if (keys[at] == key) {
                return (int) keys[at + 3];
            }
        }
        throw new IllegalArgumentException(file + " does not say its key " + key);
    }

    /** How far apart its points are, across, in what it is measured in. */
    double apart() {
        return scale()[0];
    }

    /** The first value said under a tag: refused, where the file does not say it. */
    int one(final int tag) {
        final double[] values = said.get(tag);
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException(file + " does not say its tag " + tag);
        }
        return (int) values[0];
    }

    /** The first value said under a tag, or {@code otherwise} where the file does not say it. */
    int one(final int tag, final int otherwise) {
        final double[] values = said.get(tag);
        return values == null || values.length == 0 ? otherwise : (int) values[0];
    }

    /** How many points it is across, and down. */
    int width() {
        return one(WIDTH);
    }

    int height() {
        return one(HEIGHT);
    }

    /** Which tile a point is in, so far across from the left and down from the top; and where in that tile. */
    int tile(final int across, final int down) {
        return (down / one(TILE_HEIGHT)) * ((width() + one(TILE_WIDTH) - 1) / one(TILE_WIDTH)) + across / one(
                TILE_WIDTH);
    }

    int within(final int across, final int down) {
        return (down % one(TILE_HEIGHT)) * one(TILE_WIDTH) + across % one(TILE_WIDTH);
    }

    /** A tile's bytes as they lie packed in the file. */
    byte[] packed(final int which) {
        final byte[] packed = new byte[(int) said.get(TILE_COUNTS)[which]];
        try (RandomAccessFile in = new RandomAccessFile(file.toFile(), "r")) {
            in.seek((long) said.get(TILE_OFFSETS)[which]);
            in.readFully(packed);
        } catch (final IOException failed) {
            throw new UncheckedIOException(failed);
        }
        return packed;
    }

    /**
     * How far across from its left a longitude is, in points and parts of one, and how far down from its top a
     * latitude, or metres east and north where it is on a grid of those: by the corner the file says it is tied to and
     * how much of a degree, or how many metres, it says a point is.
     */
    double across(final double east) {
        return tied()[0] + (east - tied()[3]) / scale()[0];
    }

    double down(final double north) {
        return tied()[1] + (tied()[4] - north) / scale()[1];
    }

    private double[] tied() {
        final double[] placed = said.get(PLACED);
        if (placed != null && placed.length > 7) {
            return new double[] {0, 0, 0, placed[3], placed[7]};
        }
        final double[] tied = said.get(TIED);
        if (tied == null || tied.length < 6) {
            throw new IllegalArgumentException(file + " does not say where on the Earth it lies");
        }
        return tied;
    }

    private double[] scale() {
        final double[] placed = said.get(PLACED);
        if (placed != null && placed.length > 7) {
            return new double[] {placed[0], -placed[5]};
        }
        final double[] scale = said.get(SCALE);
        if (scale == null || scale.length < 2) {
            throw new IllegalArgumentException(file + " does not say how large its points are");
        }
        return scale;
    }
}
