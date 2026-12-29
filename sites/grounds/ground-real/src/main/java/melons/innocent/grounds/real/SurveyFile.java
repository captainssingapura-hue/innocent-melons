package melons.innocent.grounds.real;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * A file of a country's own survey, read whole: a tiled TIFF of one 32-bit height to a point, not packed, whichever
 * byte it is written with first, on the grid of a UTM zone it names. Anything else a TIFF may be is refused.
 */
final class SurveyFile {

    private static final int PLACED = 34264;
    private static final int KEYS = 34735;
    /** The key a grid is named under, and the numbers UTM's northern zones are named by, less the zone. */
    private static final int GRID = 3072;
    private static final int EUROPE = 25_800;
    private static final int WORLD = 32_600;
    private static final int ZONES = 60;
    private static final int SHORT = 3;
    private static final int LONG = 4;
    private static final int DOUBLE = 12;

    private final Path file;
    private final Map<Integer, double[]> said = new HashMap<>();
    private final int width;
    private final int height;
    private final float[] metres;

    SurveyFile(final Path file) {
        this.file = file;
        final ByteBuffer all;
        try {
            all = ByteBuffer.wrap(Files.readAllBytes(file));
        } catch (final IOException failed) {
            throw new UncheckedIOException(failed);
        }
        all.order(all.get(0) == 'I' ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
        if (all.getShort(2) != 42) {
            throw new IllegalArgumentException(file + " is no TIFF");
        }
        final int at = all.getInt(4);
        for (int entry = 0; entry < all.getShort(at); entry++) {
            said.put(all.getShort(at + 2 + entry * 12) & 0xffff, values(all, at + 2 + entry * 12));
        }
        if (one(Contents.COMPRESSION, 0) != 1 || one(Contents.BITS, 0) != 32) {
            throw new IllegalArgumentException(file + " is not 32-bit heights as they are");
        }
        this.width = (int) one(Contents.WIDTH, 0);
        this.height = (int) one(Contents.HEIGHT, 0);
        this.metres = read(all);
    }

    private double[] values(final ByteBuffer all, final int at) {
        final int type = all.getShort(at + 2);
        final int count = all.getInt(at + 4);
        final int size = type == SHORT ? 2 : type == LONG ? 4 : type == DOUBLE ? 8 : 0;
        final double[] values = new double[size == 0 ? 0 : count];
        final int from = count * size <= 4 ? at + 8 : all.getInt(at + 8);
        for (int value = 0; value < values.length; value++) {
            values[value] = size == 2 ? all.getShort(from + value * 2) & 0xffff : size == 4 ? all.getInt(from + value
                    * 4) : all.getDouble(from + value * 8);
        }
        return values;
    }

    private double one(final int tag, final int which) {
        final double[] values = said.get(tag);
        if (values == null || values.length <= which) {
            throw new IllegalArgumentException(file + " does not say its tag " + tag);
        }
        return values[which];
    }

    private float[] read(final ByteBuffer all) {
        final int wide = (int) one(Contents.TILE_WIDTH, 0);
        final int high = (int) one(Contents.TILE_HEIGHT, 0);
        final int beside = (width + wide - 1) / wide;
        final float[] read = new float[width * height];
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                read[row * width + column] = all.getFloat((int) one(Contents.TILE_OFFSETS, row / high * beside + column
                        / wide) + 4 * (row % high * wide + column % wide));
            }
        }
        return read;
    }

    /** The zone its grid is of: refused, where that is no northern UTM zone. */
    Utm grid() {
        final double[] keys = said.get(KEYS);
        for (int key = 4; key + 3 < keys.length; key += 4) {
            final int zone = (int) keys[key + 3] - (keys[key + 3] < WORLD ? EUROPE : WORLD);
            if (keys[key] == GRID && zone >= 1 && zone <= ZONES) {
                return new Utm(zone);
            }
        }
        throw new IllegalArgumentException(file + " is on no grid that is known here");
    }

    /** How many points across from its left a spot of the grid is, from the middle of the first. */
    double across(final Utm.On on) {
        return (on.east() - one(PLACED, 3)) / one(PLACED, 0) - 0.5;
    }

    /** And down from its top. */
    double down(final Utm.On on) {
        return (on.north() - one(PLACED, 7)) / one(PLACED, 5) - 0.5;
    }

    /** How far apart its points are, in metres. */
    double apart() {
        return one(PLACED, 0);
    }

    int width() {
        return width;
    }

    int height() {
        return height;
    }

    /** How high it is between its points, in metres; it is to be within them. */
    double metres(final double across, final double down) {
        final int column = Math.clamp((int) across, 0, width - 2);
        final int row = Math.clamp((int) down, 0, height - 2);
        final double x = across - column;
        final double y = down - row;
        final int at = row * width + column;
        return (1 - y) * ((1 - x) * metres[at] + x * metres[at + 1]) + y * ((1 - x) * metres[at + width] + x
                * metres[at + width + 1]);
    }
}
