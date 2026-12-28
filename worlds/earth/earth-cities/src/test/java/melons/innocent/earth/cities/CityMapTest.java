package melons.innocent.earth.cities;

import melons.innocent.earth.globe.Spot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The map of cities is read as it is published, but for what is known to be wrong on it. */
class CityMapTest {

    private static final List<String> COLUMNS = List.of("ne_id", "name", "featurecla", "pop_max", "latitude",
            "longitude");
    private static final int WIDE = 24;
    private static final int HEAD = 33 + 32 * COLUMNS.size();
    private static final int ROW = 1 + WIDE * COLUMNS.size();

    @TempDir
    private Path folder;

    /** The cities of a map with those rows, each with what it says in each of the columns. */
    private List<City> read(final List<List<String>> rows) throws IOException {
        final ByteBuffer bytes = ByteBuffer.allocate(HEAD + ROW * rows.size()).order(ByteOrder.LITTLE_ENDIAN);
        bytes.putInt(4, rows.size()).putShort(8, (short) HEAD).putShort(10, (short) ROW).put(HEAD - 1, (byte) 13);
        for (int column = 0; column < COLUMNS.size(); column++) {
            bytes.put(32 + 32 * column, letters(COLUMNS.get(column))).put(48 + 32 * column, (byte) WIDE);
            for (int row = 0; row < rows.size(); row++) {
                bytes.put(HEAD + ROW * row + 1 + WIDE * column, letters(rows.get(row).get(column)));
            }
        }
        final String name = "ne_10m_populated_places_simple";
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(folder.resolve(name + ".zip")))) {
            zip.putNextEntry(new ZipEntry(name + ".dbf"));
            zip.write(bytes.array());
        }
        return new CityMap(folder).cities();
    }

    private byte[] letters(final String words) {
        return words.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void aCityIsReadWithItsPeopleAndItsKind() throws IOException {
        assertEquals(List.of(new City("Asunción", City.Kind.CAPITAL, 1_870_000, new Spot(-25.5, -57.5)), new City(
                "Aosta", City.Kind.SEAT, 34_062, new Spot(45.7, 7.3))), read(List.of(List.of("1", "Asunción",
                "Admin-0 capital", "1870000", "-25.5", "-57.5"), List.of("2", "Aosta", "Admin-1 region capital",
                "34062", "45.7", "7.3"))));
    }

    @Test
    void whereNobodyLivesAnyMoreIsLeftOut() throws IOException {
        assertTrue(read(List.of(List.of("1", "Nordvik", "Historic place", "0", "74", "111.5"))).isEmpty());
    }

    @Test
    void aNamesakesPeopleAreNotTaken() throws IOException {
        assertEquals(List.of(0, 1_088_000), read(List.of(List.of("1159148743", "Natal", "Populated place", "980588",
                "-7", "-60.3"), List.of("1159150225", "Natal", "Admin-1 capital", "1088000", "-5.8", "-35.2"))).stream()
                .map(City::people).toList());
    }

    @Test
    void withNoMapThereAreNoCities() {
        assertTrue(new CityMap(folder).cities().isEmpty());
    }
}
