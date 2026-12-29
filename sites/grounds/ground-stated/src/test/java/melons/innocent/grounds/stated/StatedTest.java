package melons.innocent.grounds.stated;

import melons.innocent.grounds.real.Covering;
import melons.innocent.grounds.climate.Month;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where snow and trees begin and end as a land is stated: by the climate, unless they are stated themselves. */
class StatedTest {

    private final Covering natural = new Covering(5_600, 4_900, 3_900);

    @Test
    void withNothingStatedTheyAreWhereTheyWere() {
        assertEquals(natural, new Stated().lines(natural));
    }

    @Test
    void theClimateFollowsTheSeaUnlessItIsToldNotTo() {
        final Stated flooded = new Stated().sea(Optional.of(1_000.0));

        assertEquals(new Covering(6_600, 5_900, 4_900), flooded.lines(natural));
        assertEquals(natural, flooded.follows(false).lines(natural));
    }

    @Test
    void warmerMovesThemUpAndColderDown() {
        assertTrue(new Stated().warmer(3).lines(natural).trees() > natural.trees());
        assertTrue(new Stated().warmer(-3).lines(natural).snow() < natural.snow());
    }

    @Test
    void whatIsStatedHoldsWhateverTheClimate() {
        final Covering lines = new Stated().sea(Optional.of(1_000.0)).warmer(5).trees(Optional.of(2_000.0)).lines(
                natural);

        assertEquals(2_000, lines.trees());
        assertNotEquals(natural.snow(), lines.snow());
    }

    @Test
    void whichPartsAreThereDoesNotBearOnItsCover() {
        final Stated stated = new Stated().warmer(2);

        assertEquals(stated.bearing(), stated.with(Part.RIVERS, true).with(Part.HOUSES, false).bearing());
        assertNotEquals(stated.bearing(), stated.warmer(3).bearing());
    }

    @Test
    void freshSnowBearsOnItOnlyInAMonth() {
        final Stated winter = new Stated().month(Optional.of(new Month(1)));

        assertEquals(new Stated().bearing(), new Stated().fresh(20).bearing());
        assertNotEquals(winter.bearing(), winter.fresh(20).bearing());
        assertEquals(0, winter.fresh(20).natural().fresh());
    }

    @Test
    void putBackItKeepsWhichPartsAreThere() {
        final Stated back = new Stated().sea(Optional.of(10.0)).warmer(4).with(Part.RIVERS, true).natural();

        assertEquals(new Stated().bearing(), back.bearing());
        assertTrue(back.shown().contains(Part.RIVERS));
    }
}
