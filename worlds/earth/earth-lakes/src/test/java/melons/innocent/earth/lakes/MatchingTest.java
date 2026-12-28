package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is known of a lake is found for it by where its water leaves it and by how large it is. */
class MatchingTest {

    /** Some 1,200 square kilometres over the line where the days begin. */
    private static final Patch DRAWN = new Drawn(new Outline("Long Lake", Outline.Kind.LAKE, List.of(List.of(new Spot(
            10, 179.8), new Spot(10.2, 179.8), new Spot(10.2, 180.3), new Spot(10, 180.3), new Spot(10, 179.8)))))
            .patch(2);

    private Optional<Known> among(final Known... known) {
        return new Matching(List.of(known)).of(DRAWN);
    }

    @Test
    void theOneAsLargeIsTaken() {
        final Known its = new Known(new Spot(10.1, -179.69), 1_000, 20);
        assertEquals(Optional.of(its), among(new Known(new Spot(10.1, -179.7), 700, 20), its, new Known(new Spot(10.1,
                -179.7), 5, 20)));
    }

    @Test
    void oneFarOffIsAnother() {
        assertTrue(among(new Known(new Spot(10.1, -179.4), 900, 20)).isEmpty());
    }

    /** It is some 1,210 on the map: one just as large is the same with its outlet eight kilometres off. */
    @Test
    void aGreatOneIsToldByItsSize() {
        assertTrue(among(new Known(new Spot(10.1, -179.62), DRAWN.km(), 20)).isPresent());
        assertTrue(among(new Known(new Spot(10.1, -179.62), 0.8 * DRAWN.km(), 20)).isEmpty());
    }

    @Test
    void levelsAreReliedOnWhereTheRadarSaw() {
        assertTrue(new Known(new Spot(-59, 0), 1, 1).measured());
        assertTrue(!new Known(new Spot(61, 0), 1, 1).measured());
    }

    @Test
    void withNoFileNothingIsKnown(@TempDir final Path folder) {
        assertTrue(new KnownLakes(folder).all().isEmpty());
    }
}
