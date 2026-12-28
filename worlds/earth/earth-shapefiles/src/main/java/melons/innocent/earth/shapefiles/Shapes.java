package melons.innocent.earth.shapefiles;

import melons.innocent.earth.globe.Spot;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/**
 * The shapes in a shapefile, each of closed lines, by degrees.
 *
 * @param file its bytes
 */
record Shapes(byte[] file) {

    private static final int BEGINS = 9994;
    private static final int HEADER = 100;
    private static final int NONE = 0;
    private static final int CLOSED = 5;
    private static final int LINES = 36;
    private static final int POINT = 16;

    /** All of them, in the order they are in; one there is nothing of has no lines. */
    List<List<List<Spot>>> all() {
        final ByteBuffer bytes = ByteBuffer.wrap(file);
        if (bytes.getInt(0) != BEGINS || 2L * bytes.getInt(24) != file.length) {
            throw new IllegalStateException("not a whole shapefile: " + file.length + " bytes");
        }
        final List<List<List<Spot>>> all = new ArrayList<>();
        for (int at = HEADER; at < file.length; ) {
            final int words = bytes.order(ByteOrder.BIG_ENDIAN).getInt(at + 4);
            all.add(lines(bytes.order(ByteOrder.LITTLE_ENDIAN), at + 8));
            at += 8 + 2 * words;
        }
        return all;
    }

    private List<List<Spot>> lines(final ByteBuffer bytes, final int at) {
        final int kind = bytes.getInt(at);
        if (kind == NONE) {
            return List.of();
        }
        if (kind != CLOSED) {
            throw new IllegalStateException("a shape of a kind not read here: " + kind);
        }
        final int lines = bytes.getInt(at + LINES);
        final int points = bytes.getInt(at + LINES + 4);
        final int first = at + LINES + 8 + 4 * lines;
        final List<List<Spot>> all = new ArrayList<>();
        for (int line = 0; line < lines; line++) {
            final int from = bytes.getInt(at + LINES + 8 + 4 * line);
            final int to = line + 1 < lines ? bytes.getInt(at + LINES + 12 + 4 * line) : points;
            final List<Spot> corners = new ArrayList<>();
            for (int point = from; point < to; point++) {
                corners.add(new Spot(bytes.getDouble(first + POINT * point + 8), bytes.getDouble(first + POINT
                        * point)));
            }
            all.add(corners);
        }
        return all;
    }
}
