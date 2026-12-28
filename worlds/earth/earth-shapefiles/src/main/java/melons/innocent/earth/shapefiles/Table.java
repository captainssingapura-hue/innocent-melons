package melons.innocent.earth.shapefiles;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** A table in a dBASE file, as shapefiles have beside them: what is said of each shape, by the names of the columns. */
public final class Table {

    private static final int COLUMN = 32;
    private static final int NAME = 11;
    private static final byte END = 13;

    /** Where in a row a column is, and how many letters it has. */
    private record Column(int at, int wide) {
    }

    private final ByteBuffer bytes;
    private final int rows;
    private final int first;
    private final int row;
    private final Map<String, Column> columns = new HashMap<>();

    Table(final byte[] file) {
        bytes = ByteBuffer.wrap(file).order(ByteOrder.LITTLE_ENDIAN);
        rows = bytes.getInt(4);
        first = Short.toUnsignedInt(bytes.getShort(8));
        row = Short.toUnsignedInt(bytes.getShort(10));
        if (file.length < first + (long) rows * row) {
            throw new IllegalStateException("the table is not whole: " + file.length + " bytes");
        }
        int at = 1;
        for (int one = COLUMN; bytes.get(one) != END; one += COLUMN) {
            final int wide = Byte.toUnsignedInt(bytes.get(one + 16));
            columns.put(words(bytes, one, NAME).toLowerCase(Locale.ROOT), new Column(at, wide));
            at += wide;
        }
    }

    /** How many shapes it says something of. */
    public int rows() {
        return rows;
    }

    /** What a row has in a column. */
    public String said(final int of, final String column) {
        final Column one = column(column);
        return words(bytes, first + of * row + one.at(), one.wide());
    }

    /** What a row that is not among them has in a column. */
    String said(final byte[] other, final String column) {
        final Column one = column(column);
        return words(ByteBuffer.wrap(other), one.at(), one.wide());
    }

    private Column column(final String called) {
        final Column one = columns.get(called);
        if (one == null) {
            throw new IllegalStateException("the table has no " + called);
        }
        return one;
    }

    private String words(final ByteBuffer in, final int at, final int most) {
        final byte[] words = new byte[most];
        in.get(at, words);
        int wide = 0;
        while (wide < most && words[wide] != 0) {
            wide++;
        }
        return new String(words, 0, wide, StandardCharsets.UTF_8).strip();
    }
}
