package melons.innocent.earth.shapefiles;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Of a table with very many rows only those wanted are kept, wherever in its archive it is. */
class SieveTest {

    private static final int HEAD = 65;
    private static final int ROW = 9;

    @TempDir
    private Path folder;

    /** A table of one column, a size, with those in it. */
    private byte[] sizes(final String... sizes) {
        final ByteBuffer bytes = ByteBuffer.allocate(HEAD + ROW * sizes.length).order(ByteOrder.LITTLE_ENDIAN);
        bytes.putInt(4, sizes.length).putShort(8, (short) HEAD).putShort(10, (short) ROW);
        bytes.put(32, letters("Size")).put(48, (byte) (ROW - 1)).put(64, (byte) 13);
        for (int row = 0; row < sizes.length; row++) {
            bytes.put(HEAD + ROW * row + 1, letters(sizes[row]));
        }
        return bytes.array();
    }

    private byte[] letters(final String words) {
        return words.getBytes(StandardCharsets.UTF_8);
    }

    private Shapefile published(final byte[] table) throws IOException {
        final Path archive = folder.resolve("some.zip");
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(archive))) {
            zip.putNextEntry(new ZipEntry("deeper/called otherwise.dbf"));
            zip.write(table);
        }
        return new Shapefile(archive);
    }

    @Test
    void onlyTheLargeOnesAreKept() throws IOException {
        final Table table = published(sizes("2.5", "30", "0.1", "3")).table("size", 3);
        assertEquals(2, table.rows());
        assertEquals("30", table.said(0, "size"));
        assertEquals("3", table.said(1, "size"));
    }

    @Test
    void aTableCutShortIsRefused() throws IOException {
        final byte[] whole = sizes("2.5", "30");
        final Shapefile cut = published(Arrays.copyOf(whole, whole.length - 3));
        assertThrows(IllegalStateException.class, () -> cut.table("size", 0));
    }
}
