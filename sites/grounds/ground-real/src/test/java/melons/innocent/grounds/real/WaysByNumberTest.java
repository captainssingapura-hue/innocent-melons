package melons.innocent.grounds.real;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The ways a map's file has, asked for by their numbers and joined to one line. */
class WaysByNumberTest {

    private final Place place = new Place("somewhere", 10, 20, 2_000, 2_000, new Covering(9_999, 9_999, 0));
    @TempDir
    private Path folder;
    private WaysByNumber ways;

    /** A way, its points so many metres east and north of the place's middle. */
    private String way(final long number, final double... points) {
        final StringBuilder said = new StringBuilder("{\"type\":\"way\",\"id\":").append(number).append(
                ",\"geometry\":[");
        for (int at = 0; at < points.length; at += 2) {
            said.append(at == 0 ? "" : ",").append("{\"lat\":").append(place.north(points[at + 1])).append(
                    ",\"lon\":").append(place.east(points[at])).append("}");
        }
        return said.append("],\"tags\":{\"highway\":\"path\"}}").toString();
    }

    @BeforeEach
    void written() throws IOException {
        final Path file = folder.resolve("ways.json");
        Files.writeString(file, Stream.of(way(11, 0, 0, 100, 0), way(12, 200, 50, 100, 0), way(13, 206, 50, 300, 50),
                way(14, 500, 500, 600, 600)).collect(Collectors.joining(",", "{\"elements\":[", "]}")));
        ways = new WaysByNumber(place, file);
    }

    @Test
    void theyAreOneLineWhicheverWayRoundEachIsDrawnAndWithAYardBetween() {
        final List<Spot> line = ways.along(List.of(11L, 12L, 13L));
        final double[] east = {0, 100, 200, 206, 300};
        final double[] north = {0, 0, 50, 50, 50};
        assertEquals(east.length, line.size(), line.toString());
        for (int k = 0; k < east.length; k++) {
            assertEquals(east[k] * 100, line.get(k).across(), 5);
            assertEquals(north[k] * 100, line.get(k).along(), 5);
        }
    }

    @Test
    void oneThatIsNotThereOrDoesNotGoOnIsRefused() {
        assertThrows(IllegalStateException.class, () -> ways.along(List.of(11L, 99L)));
        assertThrows(IllegalStateException.class, () -> ways.along(List.of(11L, 14L)));
    }
}
