package melons.innocent.grounds.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A bowl is deepest at its middle and comes up to its rim at its edge, its bank rising beyond that twice as steeply as
 * it goes out; it lies the way it is said, and is nothing beyond its bank.
 */
class BowlTest {

    /** 100 m long east and west, 60 m wide, its rim 50 m up and 20 m deep. */
    private final Dug bowl = new Bowl(1_000, 2_000, 10_000, 6_000, 90, 5_000, 2_000).dug();

    @Test
    void itIsDeepestAtItsMiddleAndComesUpToItsRim() {
        assertEquals(3_000, bowl.high(1_000, 2_000), 1e-6);
        // half way out it is three quarters as deep, a ring being level all round
        assertEquals(3_500, bowl.high(1_000 + 2_500, 2_000), 1e-6);
        assertEquals(3_500, bowl.high(1_000, 2_000 + 1_500), 1e-6);
        // and by its rim nearly at that
        assertTrue(bowl.high(1_000 + 4_900, 2_000) > 4_900);
        // its bank twice as high over its rim as it is out from it
        assertEquals(7_000, bowl.high(1_000 + 6_000, 2_000), 1e-6);
        assertEquals(7_000, bowl.high(1_000, 2_000 + 4_000), 1e-6);
    }

    @Test
    void itLiesTheWayItIsSaidAndIsNothingBeyond() {
        assertTrue(Double.isFinite(bowl.high(1_000 + 4_500, 2_000)), "east of its middle, along its length");
        assertEquals(Double.POSITIVE_INFINITY, bowl.high(1_000, 2_000 + 7_100), "north, past its bank");
        assertEquals(Double.POSITIVE_INFINITY, bowl.high(1_000 + 9_100, 2_000), "east, past its bank");
        final Dug turned = new Bowl(1_000, 2_000, 10_000, 6_000, 0, 5_000, 2_000).dug();
        assertTrue(Double.isFinite(turned.high(1_000, 2_000 + 4_500)), "a bowl lying north and south");
    }

    @Test
    void oneThatTakesUpNothingIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Bowl(0, 0, 0, 6_000, 0, 5_000, 2_000));
        assertThrows(IllegalArgumentException.class, () -> new Bowl(0, 0, 10_000, 6_000, 0, 5_000, 0));
    }
}
