package melons.innocent.demos.resort;

import melons.innocent.grounds.real.Place;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The resort's place is the 8 km square its ski runs lie in the middle of. */
class ResortBaseTest {

    @Test
    void theSquareHoldsTheRunsTheOpenMapHasWithRoomAllRound() {
        final Place place = new ResortBase().place();
        assertEquals(8_000, place.wide());
        assertEquals(8_000, place.deep());
        // the runs lie within 42.0909 to 42.1112 N and 127.4805 to 127.5098 E
        assertTrue(place.north(-4_000) < 42.0909 - 0.02 && place.north(4_000) > 42.1112 + 0.02);
        assertTrue(place.east(-4_000) < 127.4805 - 0.02 && place.east(4_000) > 127.5098 + 0.02);
    }
}
