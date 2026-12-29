package melons.innocent.grounds.climate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ice on still water by the month, by how high up it is and by how deep the water. */
class IceYearTest {

    private static final Months RAIN = new Months(80, 80);

    private final IceYear year = new IceYear(new Climate(new Months(-5, 15), 1_000, RAIN));

    @Test
    void itIsThereInWinterAndNotInSummer() {
        assertTrue(year.thick(new Month(1), 1_000, 5) > 15);
        assertEquals(0, year.thick(new Month(7), 1_000, 5));
    }

    @Test
    void itIsThickestAfterTheColdestTime() {
        assertTrue(year.thick(new Month(2), 1_000, 5) > year.thick(new Month(1), 1_000, 5));
        assertTrue(year.thick(new Month(1), 1_000, 5) > year.thick(new Month(12), 1_000, 5));
    }

    @Test
    void theHigherTheThickerUpToWhereItLasts() {
        double before = 0;
        for (double high = 0; high <= 6_000; high += 250) {
            final double now = year.thick(new Month(1), high, 5);
            assertTrue(now >= before - 1e-9, high + " m");
            before = now;
        }
        assertEquals(IceYear.LASTING, year.thick(new Month(8), 6_000, 5), 1e-9);
    }

    @Test
    void theDeeperTheWaterTheLaterItFreezes() {
        int before = 0;
        for (final double deep : new double[] {1, 3, 10, 30}) {
            final int now = freezes(year, deep);
            assertTrue(now > before, deep + " m deep: " + now + " days after July");
            before = now;
        }
        assertEquals(0, max(year.days(1_000, 300)), "so deep that no winter there cools it");
    }

    private double max(final double[] days) {
        double most = 0;
        for (final double one : days) {
            most = Math.max(most, one);
        }
        return most;
    }

    private int freezes(final IceYear of, final double deep) {
        final double[] days = of.days(1_000, deep);
        int after = 0;
        while (days[(after + 182) % 365] == 0) {
            after++;
        }
        return after;
    }

    @Test
    void theOtherHalfOfTheEarthHasItInJuly() {
        final IceYear south = new IceYear(new Climate(new Months(15, -5), 1_000, RAIN));
        assertEquals(0, south.thick(new Month(1), 1_000, 5));
        assertEquals(year.thick(new Month(1), 1_000, 5), south.thick(new Month(7), 1_000, 5), 1);
    }

    @Test
    void whereItNeverFreezesThereIsNone() {
        assertArrayEquals(new double[365], new IceYear(new Climate(new Months(3, 27), 0, RAIN)).days(0, 1));
    }

    @Test
    void betweenTwoDepthsItIsBetweenWhatItIsOnBoth() {
        final Ice ice = new Ice(year, new Month(1));
        assertEquals((ice.at(1_000, 3) + ice.at(1_000, 10)) / 2, ice.at(1_000, 6.5), 1e-9);
        assertEquals(ice.at(1_000, 1), ice.at(1_000, 0));
        assertEquals(ice.at(1_000, 100), ice.at(1_000, 500));
    }
}
