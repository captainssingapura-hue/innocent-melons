package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.Deflater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * A land-cover file is read point by point by where on the Earth it says it lies, each byte a kind of cover; a file
 * packed any other way is refused; where there is no file nothing is said; and, where the cache has it, the real map
 * has water in the tarns under Mount Taibai and none on the summit beside them.
 */
class LandCoverTest {

    /** A file of 4 by 4 points in one tile, three degrees each way from 33 N 105 E, as the real ones are named. */
    private Path written(final Path folder, final int compression, final byte[] points) throws IOException {
        final Deflater deflater = new Deflater();
        deflater.setInput(points);
        deflater.finish();
        final byte[] room = new byte[256];
        final int packed = deflater.deflate(room);
        deflater.end();
        final int entries = 10;
        final int table = 8;
        final int after = table + 2 + entries * 12 + 4;
        final ByteBuffer file = ByteBuffer.allocate(after + 24 + 48 + packed).order(ByteOrder.LITTLE_ENDIAN);
        file.putShort((short) 0x4949).putShort((short) 42).putInt(table).putShort((short) entries);
        entry(file, 256, 3, 1, 4);
        entry(file, 257, 3, 1, 4);
        entry(file, 258, 3, 1, 8);
        entry(file, 259, 3, 1, compression);
        entry(file, 322, 3, 1, 4);
        entry(file, 323, 3, 1, 4);
        entry(file, 324, 4, 1, after + 72);
        entry(file, 325, 4, 1, packed);
        entry(file, 33550, 12, 3, after);
        entry(file, 33922, 12, 6, after + 24);
        file.putInt(0);
        // a point is three quarters of a degree; its top left corner is tied to 36 N, 105 E
        file.putDouble(0.75).putDouble(0.75).putDouble(0);
        file.putDouble(0).putDouble(0).putDouble(0).putDouble(105).putDouble(36).putDouble(0);
        file.put(room, 0, packed);
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(file.array(), 0, file.position());
        final Path path = folder.resolve("ESA_WorldCover_10m_2021_v200_N33E105_Map.tif");
        Files.write(path, out.toByteArray());
        return path;
    }

    private void entry(final ByteBuffer file, final int tag, final int type, final int count, final int value) {
        file.putShort((short) tag).putShort((short) type).putInt(count);
        if (type == 3) {
            file.putShort((short) value).putShort((short) 0);
        } else {
            file.putInt(value);
        }
    }

    private byte[] points() {
        return new byte[] {10, 10, 30, 30, 10, 80, 80, 30, 60, 80, 80, 70, 60, 60, 70, (byte) 100};
    }

    @Test
    void aFileIsReadPointByPointByWhereItSaysItLies(@TempDir final Path folder) throws IOException {
        written(folder, 8, points());
        System.setProperty("cover.cache", folder.toString());
        try {
            final LandCover cover = new LandCover();
            assertTrue(cover.had(34.5, 106.2));
            assertEquals(Cover.TREES, cover.at(35.9, 105.1), "the top left point");
            assertEquals(Cover.GRASS, cover.at(35.9, 107.9), "the top right");
            assertEquals(Cover.WATER, cover.at(34.9, 106.0), "the second row's second");
            assertEquals(Cover.SNOW, cover.at(34.2, 107.6), "the third row's last");
            assertEquals(Cover.MOSS, cover.at(33.1, 107.9), "the bottom right");
            assertEquals(Cover.BARE, cover.at(33.1, 105.1), "the bottom left");
            assertFalse(cover.had(30.5, 106.2), "another file's ground");
            assertEquals(Cover.NONE, cover.at(30.5, 106.2));
        } finally {
            System.clearProperty("cover.cache");
        }
    }

    @Test
    void aFilePackedAnotherWayIsRefused(@TempDir final Path folder) throws IOException {
        final Path file = written(folder, 5, points());
        assertThrows(IllegalArgumentException.class, () -> new CoverFile(file));
    }

    @Test
    void theRealMapHasWaterInTheTarnsUnderTaibaiAndNoneOnTheSummit() {
        final LandCover cover = new LandCover();
        assumeTrue(cover.had(33.95, 107.76), "the land-cover file is not in the cache");
        assertEquals(Cover.WATER, cover.at(33.94520, 107.76747), "the largest tarn's middle");
        assertEquals(Cover.WATER, cover.at(33.95726, 107.76063), "the highest tarn's middle");
        assertFalse(cover.at(33.9550, 107.7750) == Cover.WATER, "the mountain beside them");
        assertFalse(cover.at(33.9550, 107.7750) == Cover.NONE, "and something is said of it");
    }
}
