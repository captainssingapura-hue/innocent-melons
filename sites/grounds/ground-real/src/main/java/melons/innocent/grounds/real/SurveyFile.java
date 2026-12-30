package melons.innocent.grounds.real;

import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.stream.IntStream;

/**
 * A file of a country's own survey: a tiled TIFF of one 32-bit height to a point, as it is or packed by LZW, whichever
 * byte it is written with first, on a grid it names. Anything else a TIFF may be is refused when the file is opened.
 * Its heights are read when the first of them is asked for, and then all of them, so a file that lies elsewhere costs
 * next to nothing.
 */
final class SurveyFile {

    private static final int AS_IT_IS = 1;
    private static final int LZW = 5;
    /** The key a grid is named under. */
    private static final int GRID = 3072;
    /** How nearly another's points are to lie where this one's would, as a part of how far they are apart. */
    private static final double NEARLY = 1e-3;

    private final Contents contents;
    private volatile float[] metres;

    SurveyFile(final Path file) {
        this.contents = new Contents(file);
        final int packing = contents.one(Contents.COMPRESSION, AS_IT_IS);
        if (packing != AS_IT_IS && packing != LZW || contents.one(Contents.BITS) != 32 || contents.one(
                Contents.PREDICTOR, 1) != 1) {
            throw new IllegalArgumentException(file + " is not 32-bit heights as they are, or packed by LZW");
        }
    }

    /** The grid it is on: refused, where that is none known here. */
    Grid grid() {
        return new GridNumber(contents.key(GRID)).grid().orElseThrow(() -> new IllegalArgumentException(contents.file()
                + " is on no grid that is known here"));
    }

    /** How many points across from its left a spot of the grid is, from the middle of the first. */
    double across(final Grid.On on) {
        return contents.across(on.east()) - 0.5;
    }

    /** And down from its top. */
    double down(final Grid.On on) {
        return contents.down(on.north()) - 0.5;
    }

    /** How far apart its points are, in metres. */
    double apart() {
        return contents.apart();
    }

    int width() {
        return contents.width();
    }

    int height() {
        return contents.height();
    }

    /** Whether it is a sheet of the same survey as another: on its grid, its points in line with the other's. */
    boolean besides(final SurveyFile other) {
        final Grid.On on = new Grid.On(0, 0);
        return apart() == other.apart() && grid().equals(other.grid()) && whole(across(on) - other.across(on)) && whole(
                down(on) - other.down(on));
    }

    private boolean whole(final double points) {
        return Math.abs(points - Math.rint(points)) < NEARLY;
    }

    /** How high it is at a point of it, in metres. */
    float at(final int across, final int down) {
        float[] all = metres;
        if (all == null) {
            all = read();
        }
        return all[down * width() + across];
    }

    /** Reads all of it, once, whoever asks first. */
    private synchronized float[] read() {
        if (metres == null) {
            final int wide = contents.one(Contents.TILE_WIDTH);
            final int high = contents.one(Contents.TILE_HEIGHT);
            final int tiles = contents.tile(width() - 1, height() - 1) + 1;
            final int beside = contents.tile(width() - 1, 0) + 1;
            final float[] read = new float[width() * height()];
            IntStream.range(0, tiles).parallel().forEach(tile -> tile(tile, new int[] {tile % beside * wide, tile
                    / beside * high}, read));
            metres = read;
        }
        return metres;
    }

    /** Puts a tile, its first point so far across and down, where it is to be in all that is read. */
    private void tile(final int which, final int[] from, final float[] read) {
        final int wide = contents.one(Contents.TILE_WIDTH);
        final int high = contents.one(Contents.TILE_HEIGHT);
        final byte[] packed = contents.packed(which);
        final ByteBuffer bytes = ByteBuffer.wrap(contents.one(Contents.COMPRESSION, AS_IT_IS) == LZW ? new Unpacking(
                packed, wide * high * 4).all() : packed).order(contents.order());
        for (int row = 0; row < Math.min(high, height() - from[1]); row++) {
            for (int column = 0; column < Math.min(wide, width() - from[0]); column++) {
                read[(from[1] + row) * width() + from[0] + column] = bytes.getFloat(4 * (row * wide + column));
            }
        }
    }
}
