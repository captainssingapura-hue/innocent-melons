package melons.innocent.grounds.roads.listed;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Piers that stand evenly are told together, and are each what they were when they are told one by one again. */
class PiersTest {

    private static final List<String> EVENLY = List.of("slab 0.30", "pier 10.0 3.00 1.50 8.0 0.0000",
            "pier 35.0 3.00 1.50 8.5 0.0000", "pier 60.0 3.00 1.50 9.0 0.0000", "pier 85.0 3.00 1.50 9.5 0.0000",
            "clears 1.000 0.5");

    @Test
    void thoseThatStandEvenlyAreToldTogether() {
        final List<String> together = new Piers(EVENLY).together();
        assertEquals(List.of("slab 0.30", "piers 4 10.0 3.00 1.50 8.0 0.0000 to 85.0 3.00 1.50 9.5 0.0000",
                "clears 1.000 0.5"), together);
        assertEquals(EVENLY, new Piers(together).each());
    }

    @Test
    void oneThatDoesNotIsLeftAsItIs() {
        final List<String> uneven = List.of("pier 10.0 3.00 1.50 8.0 0.0000", "pier 34.9 3.00 1.50 8.5 0.0000",
                "pier 60.0 3.00 1.50 9.0 0.0000");
        assertEquals(uneven, new Piers(uneven).together());
    }
}
