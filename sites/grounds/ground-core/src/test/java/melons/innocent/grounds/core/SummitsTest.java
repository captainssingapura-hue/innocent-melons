package melons.innocent.grounds.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A land's summits are found from its height alone: each cone of a land of cones, the highest first, at its top;
 * a shoulder on a cone's side and level ground are no summits.
 */
class SummitsTest {

    /** Two cones 3 km apart, 900 m and 600 m high, and a small one on the first's side, on level ground. */
    private record Cones() implements Heights {
        @Override
        public double high(final double across, final double along) {
            final double first = 90_000 - 0.6 * Math.hypot(across + 150_000, along);
            final double second = 60_000 - 0.6 * Math.hypot(across - 150_000, along - 20_000);
            final double shoulder = 50_000 - 3 * Math.hypot(across + 110_000, along);
            return Math.max(0, Math.max(first, Math.max(second, shoulder)));
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.ROCK;
        }
    }

    @Test
    void eachConeIsASummitAtItsTopTheHighestFirstAndAShoulderAndLevelGroundAreNone() {
        final Relief relief = new Relief(new Cones(), 800_000, 400_000, 100_000, 3_125);
        final List<Summits.Summit> found = new Summits(relief).all();
        assertEquals(2, found.size(), found.toString());
        assertEquals(-150_000, found.get(0).across(), 3_200);
        assertEquals(0, found.get(0).along(), 3_200);
        assertTrue(found.get(0).high() > 88_000, "at its very top: " + found.get(0).high());
        assertEquals(150_000, found.get(1).across(), 3_200);
        assertEquals(20_000, found.get(1).along(), 3_200);
        assertTrue(found.get(1).high() < found.get(0).high());
    }
}
