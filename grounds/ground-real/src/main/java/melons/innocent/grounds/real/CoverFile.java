package melons.innocent.grounds.real;

import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * One file of the land-cover map read as it is needed: a tiled TIFF of one byte to a point, deflated, with no
 * predictor, each byte the number of a kind of cover. It reads only the tiles asked of; a tile once read is kept.
 * Anything else a TIFF may be is refused when the file is opened. It knows nothing of heights: the elevation files
 * have a reader of their own.
 */
final class CoverFile {

    private static final int DEFLATED = 8;

    private final Contents contents;
    private final Map<Integer, byte[]> tiles = new ConcurrentHashMap<>();

    CoverFile(final Path file) {
        this.contents = new Contents(file);
        if (contents.one(Contents.COMPRESSION) != DEFLATED || contents.one(Contents.BITS) != 8 || contents.one(
                Contents.PREDICTOR, 1) != 1) {
            throw new IllegalArgumentException(file + " is not deflated bytes of cover with no predictor");
        }
    }

    /** The number written at a latitude and longitude; nothing, 0, outside the file. */
    int written(final double north, final double east) {
        final int across = (int) Math.floor(contents.across(east));
        final int down = (int) Math.floor(contents.down(north));
        if (across < 0 || down < 0 || across >= contents.width() || down >= contents.height()) {
            return 0;
        }
        return tiles.computeIfAbsent(contents.tile(across, down), this::tile)[contents.within(across, down)] & 0xff;
    }

    private byte[] tile(final int which) {
        final byte[] bytes = new byte[contents.one(Contents.TILE_WIDTH) * contents.one(Contents.TILE_HEIGHT)];
        final Inflater inflater = new Inflater();
        try {
            inflater.setInput(contents.packed(which));
            int filled = 0;
            while (filled < bytes.length && !inflater.finished()) {
                filled += inflater.inflate(bytes, filled, bytes.length - filled);
            }
        } catch (final DataFormatException failed) {
            throw new IllegalArgumentException(contents.file() + ": tile " + which + " is not deflated data", failed);
        } finally {
            inflater.end();
        }
        return bytes;
    }
}
