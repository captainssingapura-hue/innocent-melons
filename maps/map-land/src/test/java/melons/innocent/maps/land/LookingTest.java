package melons.innocent.maps.land;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where a map is looked at: a place and where it is seen go both ways; north is up; nearer holds what is pointed. */
class LookingTest {

    private static final double WIDE = 800;
    private static final double TALL = 600;

    @Test
    void aPlaceIsWhereItIsSeenAndNorthIsUp() {
        final Looking at = new Looking(1_200, -300, 0.25);
        assertEquals(1_700, at.east(at.across(1_700, WIDE), WIDE), 1e-9);
        assertEquals(450, at.north(at.down(450, TALL), TALL), 1e-9);
        assertTrue(at.down(450, TALL) < at.down(-450, TALL));
        assertTrue(at.across(450, WIDE) > at.across(-450, WIDE));
    }

    @Test
    void comingNearerHoldsThePlacePointedAtAndDraggingTakesItAlong() {
        final Looking at = new Looking(0, 0, 0.1);
        final double across = 650;
        final double down = 120;
        final Looking near = at.nearer(3, across - WIDE / 2, down - TALL / 2);
        assertEquals(at.east(across, WIDE), near.east(across, WIDE), 1e-6);
        assertEquals(at.north(down, TALL), near.north(down, TALL), 1e-6);
        final Looking dragged = at.dragged(30, -40);
        assertEquals(at.east(across, WIDE), dragged.east(across + 30, WIDE), 1e-6);
        assertEquals(at.north(down, TALL), dragged.north(down - 40, TALL), 1e-6);
    }

    @Test
    void theWholeOfALandIsInTheWindow() {
        final Looking whole = new Looking(64_000, 32_000, WIDE, TALL);
        assertTrue(whole.across(-32_000, WIDE) > 0 && whole.across(32_000, WIDE) < WIDE);
        assertTrue(whole.down(16_000, TALL) > 0 && whole.down(-16_000, TALL) < TALL);
    }
}
