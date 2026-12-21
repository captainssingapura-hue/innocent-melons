package melons.innocent.sound.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Chance drawn from where it is asked: the same there every time, spread evenly, and another elsewhere. */
class ChanceTest {

    @Test
    void theSameDrawIsTheSameEveryTimeEvenlySpreadAndAnotherElsewhere() {
        final Chance chance = new Chance(42);
        assertEquals(chance.unit(7, 3, 1), new Chance(42).unit(7, 3, 1));
        assertNotEquals(chance.unit(7, 3, 1), chance.unit(8, 3, 1));
        assertNotEquals(chance.unit(7, 3, 1), chance.unit(7, 4, 1));
        assertNotEquals(chance.unit(7, 3, 1), chance.unit(7, 3, 2));
        assertNotEquals(chance.unit(7, 3, 1), new Chance(43).unit(7, 3, 1));
        double sum = 0;
        final int[] tenths = new int[10];
        for (int i = 0; i < 100_000; i++) {
            final double u = chance.unit(i / 400, i % 400, 0);
            assertTrue(u >= 0 && u < 1);
            sum += u;
            tenths[(int) (u * 10)]++;
        }
        assertEquals(0.5, sum / 100_000, 0.01);
        for (final int t : tenths) {
            assertEquals(10_000, t, 400);
        }
    }
}
