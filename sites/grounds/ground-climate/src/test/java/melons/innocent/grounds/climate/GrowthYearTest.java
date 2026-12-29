package melons.innocent.grounds.climate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What a year has given what grows, by its month and by how high up it is. */
class GrowthYearTest {

    private static final Months RAIN = new Months(80, 80);

    private final GrowthYear year = new GrowthYear(new Climate(new Months(-5, 15), 1_000, RAIN));

    private YearSoFar in(final int month) {
        return year.in(new Month(month));
    }

    @Test
    void leavesGoFromSeptemberToJanuary() {
        for (int month = 1; month <= Month.ALL; month++) {
            assertEquals(month >= 9 || month == 1, in(month).going(), "month " + month);
        }
    }

    @Test
    void itHasBeenWarmerTheLaterItIsAndTheLowerDown() {
        double before = 0;
        for (int month = 2; month <= 9; month++) {
            final double now = in(month).warmth().at(1_000);
            assertTrue(now >= before, "month " + month);
            assertTrue(in(month).warmth().at(2_000) <= now, "month " + month);
            before = now;
        }
        assertTrue(before > 500, before + " degree-days");
    }

    @Test
    void itHasBeenColderTheLaterItIsAndTheHigherUp() {
        double before = 0;
        for (final int month : new int[] {9, 10, 11, 12, 1}) {
            final double now = in(month).cold().at(1_000);
            assertTrue(now > before && in(month).cold().at(2_000) > now, "month " + month);
            before = now;
        }
        assertEquals(before, in(5).cold().at(1_000), 1, "in spring it is all of the winter past");
    }

    @Test
    void theOtherHalfOfTheEarthHasItHalfAYearLater() {
        final GrowthYear south = new GrowthYear(new Climate(new Months(15, -5), 1_000, RAIN));
        for (int month = 1; month <= Month.ALL; month++) {
            assertEquals(in(month), south.in(new Month((month + 5) % Month.ALL + 1)), "month " + month);
        }
    }

    @Test
    void whereItIsAlwaysWarmHardlyAnyColdComesTogether() {
        final YearSoFar warm = new GrowthYear(new Climate(new Months(26, 27), 0, RAIN)).in(new Month(1));
        assertTrue(warm.cold().at(0) < 30, warm.cold().at(0) + " degree-days");
        assertFalse(new GrowthYear(new Climate(new Months(26, 27), 0, RAIN)).in(new Month(4)).going());
    }
}
