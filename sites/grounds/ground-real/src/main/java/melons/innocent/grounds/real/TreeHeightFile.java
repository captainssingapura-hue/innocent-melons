package melons.innocent.grounds.real;

import java.nio.file.Path;
import java.util.Map;
import java.util.OptionalInt;
import java.util.concurrent.ConcurrentHashMap;

/**
 * One file of the map of tree heights read as it is needed: a tiled TIFF of one byte to a point, packed by LZW, each
 * byte written as how much more it is than the one before it in its row; and it is how many metres high the trees
 * are. It may be a file as it is published or a piece cut out of one. Anything else a TIFF may be is refused when the
 * file is opened. It reads only the tiles asked of; a tile once read is kept.
 */
final class TreeHeightFile {

    private static final int LZW = 5;
    private static final int DIFFERENCES = 2;
    /** What is written where nothing is known. */
    private static final int UNKNOWN = 255;

    private final Contents contents;
    private final Map<Integer, byte[]> tiles = new ConcurrentHashMap<>();

    TreeHeightFile(final Path file) {
        this.contents = new Contents(file);
        if (contents.one(Contents.COMPRESSION) != LZW || contents.one(Contents.BITS) != 8 || contents.one(
                Contents.PREDICTOR, 1) != DIFFERENCES) {
            throw new IllegalArgumentException(file + " is not bytes of tree height packed by LZW as differences");
        }
    }

    /** Whether a latitude and longitude is in the file. */
    boolean holds(final double north, final double east) {
        final double across = contents.across(east);
        final double down = contents.down(north);
        return across >= 0 && down >= 0 && across < contents.width() && down < contents.height();
    }

    /** How many metres high the trees are at a latitude and longitude; nothing, where that is not known. */
    OptionalInt metres(final double north, final double east) {
        if (!holds(north, east)) {
            return OptionalInt.empty();
        }
        final int across = (int) contents.across(east);
        final int down = (int) contents.down(north);
        final int metres = tiles.computeIfAbsent(contents.tile(across, down), this::tile)[contents.within(across,
                down)] & 0xff;
        return metres == UNKNOWN ? OptionalInt.empty() : OptionalInt.of(metres);
    }

    private byte[] tile(final int which) {
        final int wide = contents.one(Contents.TILE_WIDTH);
        final byte[] bytes = new Unpacking(contents.packed(which), wide * contents.one(Contents.TILE_HEIGHT)).all();
        for (int point = 0; point < bytes.length; point++) {
            bytes[point] += point % wide == 0 ? 0 : bytes[point - 1];
        }
        return bytes;
    }
}
