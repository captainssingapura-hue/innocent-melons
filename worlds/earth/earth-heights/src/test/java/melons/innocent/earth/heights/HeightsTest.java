package melons.innocent.earth.heights;

import melons.innocent.earth.globe.Relief;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Heights read out of a file written as the published one is are where they were, and even out as they get coarser. */
class HeightsTest {

    private static final int HIGH = 32;
    private static final int STEPS = 3;

    @TempDir
    private Path folder;

    /** Higher by 100 m for each row north and by 10 m for each column east, under the sea in the south. */
    private double sloping(final int row, final int column) {
        return -1_500 + 100 * row + 10 * column + 0.25;
    }

    private Steps made(final Arena open) throws IOException {
        final Path published = folder.resolve("published.nc");
        Files.write(published, new Published().file(HIGH, this::sloping));
        final Path made = folder.resolve("made.heights");
        new Made(published, STEPS).in(made);
        assertFalse(Files.exists(folder.resolve("made.heights.begun")));
        return new Steps(new Opened(made).bytes(open).all(), 2 * HIGH, STEPS);
    }

    @Test
    void everyHeightIsWhereItWas() throws IOException {
        try (Arena open = Arena.ofConfined()) {
            final Steps steps = made(open);
            for (int row = 0; row < HIGH; row++) {
                for (int column = 0; column < 2 * HIGH; column++) {
                    assertEquals(sloping(HIGH - 1 - row, column), steps.metres(0, row, column), 0.5);
                }
            }
        }
    }

    @Test
    void aSpotIsBetweenTheCellsRoundIt() throws IOException {
        try (Arena open = Arena.ofConfined()) {
            final Relief relief = new Heights(made(open));
            final double cell = 180.0 / HIGH;
            // the middle of the cell in row 20 from the south and column 30, then half a cell on to the north and east
            final double north = -90 + 20.5 * cell;
            final double east = -180 + 30.5 * cell;
            assertEquals(sloping(20, 30), relief.metres(north, east, 0), 0.5);
            assertEquals(sloping(20, 30) + 55, relief.metres(north + cell / 2, east + cell / 2, 0), 0.5);
            // as smooth a slope is as high evened out
            assertEquals(sloping(20, 30), relief.metres(north, east, 2 * cell), 1.5);
            assertEquals(sloping(20, 30), relief.metres(north, east, 40), 2.5);
        }
    }

    @Test
    void theStepIsAsFineAsIsAskedForAndNoFiner() throws IOException {
        try (Arena open = Arena.ofConfined()) {
            final Heights heights = new Heights(made(open));
            final double cell = 180.0 / HIGH;
            assertEquals(0, heights.step(0));
            assertEquals(0, heights.step(1.9 * cell));
            assertEquals(1, heights.step(2 * cell));
            assertEquals(2, heights.step(100 * cell));
        }
    }

    /** The shore stays where it is however little over or under nothing the ground is. */
    @Test
    void landIsNeverUnderNothingNorSeaOverIt() {
        final Steps steps = new Steps(MemorySegment.ofArray(new byte[(int) new Steps.Size(4, 1).bytes()]), 4, 1);
        steps.set(0, 0, 0, 0.01);
        steps.set(0, 0, 1, -0.01);
        assertTrue(steps.metres(0, 0, 0) > 0);
        assertTrue(steps.metres(0, 0, 1) < 0);
        assertThrows(IllegalArgumentException.class, () -> steps.set(0, 0, 0, -99_999));
        assertThrows(IllegalArgumentException.class, () -> steps.set(0, 0, 0, Double.NaN));
    }

    /** The finest tiles are as fine as the heights are, for the Earth's own. */
    @Test
    void theFinestTilesAreAsFineAsTheHeights() {
        final Heights heights = new Heights(new Steps(MemorySegment.ofArray(new byte[(int) new Steps.Size(1_024, 1)
                .bytes()]), 1_024, 1));
        // 360 degrees in 1,024 columns are 0.35 to each, and the coarsest tile has 0.18
        assertEquals(0, heights.finest());
    }

    @Test
    void aFileNotWholeIsSaidToBe() throws IOException {
        final byte[] whole = new Published().file(HIGH, this::sloping);
        final Path cut = folder.resolve("cut.nc");
        Files.write(cut, Arrays.copyOf(whole, whole.length - 1));
        final IllegalStateException said = assertThrows(IllegalStateException.class, () -> new Made(cut, STEPS)
                .in(folder.resolve("made.heights")));
        assertTrue(said.getMessage().contains("not whole"));
        assertFalse(Files.exists(folder.resolve("made.heights")));
    }

    /** With nothing fetched the Earth is told as not measured. */
    @Test
    void withoutTheFileNothingIsKnown() {
        assertFalse(new EarthHeights(folder).relief().known());
        assertThrows(IllegalStateException.class, () -> new EarthHeights(folder).make());
    }
}
