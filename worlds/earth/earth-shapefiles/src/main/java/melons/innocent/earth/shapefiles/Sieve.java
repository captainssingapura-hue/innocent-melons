package melons.innocent.earth.shapefiles;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * A table let through row by row, only those rows kept that have at least so much in a column: some tables are larger
 * than all that is wanted of them by a hundred times.
 *
 * @param column the column
 * @param least  how much
 */
record Sieve(String column, double least) {

    /** The least of a table there is: what is before its columns. */
    private static final int HEAD = 32;

    /** The table with those rows. */
    byte[] of(final InputStream table) throws IOException {
        final byte[] first = table.readNBytes(HEAD);
        final ByteBuffer about = ByteBuffer.wrap(first).order(ByteOrder.LITTLE_ENDIAN);
        final int rows = about.getInt(4);
        final int head = Short.toUnsignedInt(about.getShort(8));
        final byte[] row = new byte[Short.toUnsignedInt(about.getShort(10))];
        final ByteArrayOutputStream kept = new ByteArrayOutputStream();
        kept.write(about.putInt(4, 0).array());
        kept.write(table.readNBytes(head - HEAD));
        final Table columns = new Table(kept.toByteArray());
        int many = 0;
        for (int one = 0; one < rows; one++) {
            if (table.readNBytes(row, 0, row.length) < row.length) {
                throw new IllegalStateException("the table is not whole: " + one + " rows of " + rows);
            }
            if (Double.parseDouble(columns.said(row, column)) >= least) {
                kept.write(row);
                many++;
            }
        }
        final byte[] all = kept.toByteArray();
        ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN).putInt(4, many);
        return all;
    }
}
