package melons.innocent.earth.globe;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Land lower than the sea is land, and a sea that is lower than the others is a sea still. */
class HollowsTest {

    private final Hollows hollows = new Hollows();

    @Test
    void theShoreOfTheCaspianIsLandAndItsBedIsNot() {
        assertEquals(0, hollows.over(47.1, 51.9, -23.5));
        assertFalse(hollows.water(47.1, 51.9, -23.5));
        assertEquals(-770, hollows.over(42, 50, -797));
        assertTrue(hollows.water(42, 50, -797));
        assertEquals(-1, hollows.over(41.3, 53.5, -27.5));
    }

    @Test
    void theLowestHollowBesideItIsDry() {
        assertEquals(0, hollows.over(43.45, 51.75, -131.5));
        assertFalse(hollows.water(43.45, 51.75, -131.5));
    }

    @Test
    void aSeaBehindNarrowStraitsIsASea() {
        assertTrue(hollows.water(43, 34, -2_100));
        assertEquals(-2_100, hollows.over(43, 34, -2_100));
        assertFalse(hollows.water(43, 34, 12));
    }

    @Test
    void theOceanAndTheHighLandAreAsTheyWere() {
        assertEquals(-20, hollows.over(54, 5, -20));
        assertFalse(hollows.water(54, 5, -20));
        assertEquals(300, hollows.over(47, 52, 300));
    }
}
