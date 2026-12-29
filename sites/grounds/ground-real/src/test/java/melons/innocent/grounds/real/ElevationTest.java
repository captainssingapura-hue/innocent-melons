package melons.innocent.grounds.real;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Heights as the files have them, whichever latitude they are of: passed over where a file is not in the cache. */
class ElevationTest {

    private final Elevation elevation = new Elevation();

    /** That a degree's file has so many points to a row, and is read back point for point and midway between them. */
    private void readBack(final int north, final int east, final int wide) {
        Assumptions.assumeTrue(elevation.has(north, east), "the file is not in the cache");
        final Tiff file = new Tiff(elevation.cache().resolve(elevation.named(north, east) + ".tif"));
        assertEquals(wide, file.width());
        for (int row = 7; row < 3_599; row += 311) {
            for (int column = 5; column < wide - 1; column += 239) {
                assertEquals(file.at(column, row), elevation.metres(north + 1 - row / 3_600.0, east + (double) column
                        / wide), 0.01);
                assertEquals((file.at(column, row) + file.at(column + 1, row)) / 2, elevation.metres(north + 1 - row
                        / 3_600.0, east + (column + 0.5) / wide), 0.01, "midway to the next point east");
            }
        }
    }

    @Test
    void beyondFiftyDegreesARowHasFewerPoints() {
        readBack(52, -2, 2_400);
        readBack(52, -1, 2_400);
    }

    @Test
    void nearerTheEquatorItHasAsManyAsAColumn() {
        readBack(36, 117, 3_600);
        readBack(2, 101, 3_600);
    }
}
