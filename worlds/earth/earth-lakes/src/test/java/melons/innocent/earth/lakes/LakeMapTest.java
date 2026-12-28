package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The published map is read as it is published, and refused where it is not whole. */
class LakeMapTest {

    private static final List<Spot> SHORE = List.of(new Spot(60, 25), new Spot(61, 25), new Spot(61, 26), new Spot(60,
            25));

    @TempDir
    private Path folder;

    /** A shapefile of one closed line. */
    private byte[] shapes(final List<Spot> line) {
        final int content = 48 + 16 * line.size();
        final ByteBuffer bytes = ByteBuffer.allocate(108 + content);
        bytes.putInt(0, 9994).putInt(24, bytes.capacity() / 2).putInt(100, 1).putInt(104, content / 2);
        bytes.order(ByteOrder.LITTLE_ENDIAN).putInt(108, 5).putInt(144, 1).putInt(148, line.size()).putInt(152, 0);
        for (int one = 0; one < line.size(); one++) {
            bytes.putDouble(156 + 16 * one, line.get(one).east()).putDouble(164 + 16 * one, line.get(one).north());
        }
        return bytes.array();
    }

    /** A table of one row, with a kind and a name, twenty letters each. */
    private byte[] table(final String kind, final String name) {
        final ByteBuffer bytes = ByteBuffer.allocate(97 + 41).order(ByteOrder.LITTLE_ENDIAN);
        bytes.putInt(4, 1).putShort(8, (short) 97).putShort(10, (short) 41);
        bytes.put(32, "featurecla".getBytes(StandardCharsets.UTF_8)).put(48, (byte) 20);
        bytes.put(64, "NAME".getBytes(StandardCharsets.UTF_8)).put(80, (byte) 20).put(96, (byte) 13);
        bytes.put(98, kind.getBytes(StandardCharsets.UTF_8)).put(118, name.getBytes(StandardCharsets.UTF_8));
        return bytes.array();
    }

    private void published(final byte[] shapes, final byte[] table) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(folder.resolve("ne_10m_lakes.zip")))) {
            zip.putNextEntry(new ZipEntry("ne_10m_lakes.shp"));
            zip.write(shapes);
            zip.putNextEntry(new ZipEntry("ne_10m_lakes.dbf"));
            zip.write(table);
        }
    }

    @Test
    void aLakeIsReadWithItsNameAndItsShore() throws IOException {
        published(shapes(SHORE), table("Reservoir", "Päijänne"));
        assertEquals(List.of(new Outline("Päijänne", Outline.Kind.RESERVOIR, List.of(SHORE))), new LakeMap(folder)
                .outlines());
    }

    /** What the map calls salt lakes are dry in most years in Australia, and wet elsewhere. */
    @Test
    void saltLakesAreToldApart() throws IOException {
        published(shapes(SHORE), table("Alkaline Lake", "wet"));
        assertEquals(Outline.Kind.SALT, new LakeMap(folder).outlines().getFirst().kind());
        published(shapes(List.of(new Spot(-29, 137), new Spot(-28, 137), new Spot(-28, 138), new Spot(-29, 137))),
                table("Alkaline Lake", "dry"));
        assertEquals(Outline.Kind.DRY, new LakeMap(folder).outlines().getFirst().kind());
    }

    @Test
    void aMapCutShortIsRefused() throws IOException {
        final byte[] whole = shapes(SHORE);
        published(Arrays.copyOf(whole, whole.length - 8), table("Lake", "short"));
        assertThrows(IllegalStateException.class, () -> new LakeMap(folder).outlines());
    }

    @Test
    void withNoMapThereAreNoLakes() {
        assertTrue(new LakeMap(folder).outlines().isEmpty());
    }
}
