package melons.innocent.grounds.climate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SnowYearTest {

    private final SnowYear year = new SnowYear(new Climate(new Months(-5, 15), 1_000, new Months(100, 100)));

    @Test
    void theHigherTheDeeperAndTheLonger() {
        double before = 0;
        for (double high = 0; high <= 6_000; high += 250) {
            final double deep = year.deep(new Month(2), high);
            assertTrue(deep >= before, high + " m");
            before = deep;
        }
    }

    @Test
    void whereMoreFallsThanMeltsItLiesAllYear() {
        assertEquals(SnowYear.LASTING, year.deep(new Month(8), 6_000));
        assertEquals(0, year.deep(new Month(8), 1_000));
    }

    /** South of the equator the year is the other way round, and nothing has to say so. */
    @Test
    void theOtherHalfOfTheEarthHasItsWinterInJuly() {
        final SnowYear south = new SnowYear(new Climate(new Months(15, -5), 1_000, new Months(100, 100)));
        assertEquals(0, south.deep(new Month(1), 1_000));
        assertEquals(year.deep(new Month(1), 1_000), south.deep(new Month(7), 1_000), 1e-6);
    }

    @Test
    void whatCannotBeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Month(0));
        assertThrows(IllegalArgumentException.class, () -> new Month(13));
        assertThrows(IllegalArgumentException.class, () -> new Location(91, 0));
        assertThrows(IllegalArgumentException.class, () -> new Wetter(-1));
        assertThrows(IllegalArgumentException.class, () -> new Fresh(-1));
        assertThrows(IllegalArgumentException.class, () -> new Climate(new Months(0, 0), 0, new Months(-1, 0)));
    }
}
