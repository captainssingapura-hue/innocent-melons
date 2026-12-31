package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefinedTest {

    private static final double HALF = 100_000;

    /** A slope up to the east. */
    private static final class Slope implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 500_000 + 0.2 * across;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    /** The slope measured finely over two kilometres each way: a wall 50 m high in it, and one spot that is a fault. */
    private static final class Wall implements Refining.Finer {

        @Override
        public double high(final double across, final double along) {
            if (Math.abs(across + 40_000) < 900 && Math.abs(along) < 900) {
                return -999_900;
            }
            return 500_000 + 0.2 * across + (across > 0 ? 5_000 : 0);
        }

        @Override
        public double within(final double across, final double along) {
            return HALF - Math.max(Math.abs(across), Math.abs(along));
        }
    }

    private final Slope slope = new Slope();
    private final Refining refining = new Refining(slope, new Wall(), new Bounds(new Spot(-HALF, 0, -HALF),
            new Spot(HALF, 0, HALF)), 200);
    private final Refined refined = new Refined(slope, refining.grid(0));

    @Test
    void aWallBetweenTheLandsPointsStandsWhereItWasMeasured() {
        assertEquals(slope.high(-1_000, 0), refined.high(-1_000, 0), 1);
        assertEquals(slope.high(1_000, 0) + 5_000, refined.high(1_000, 0), 1);
        assertTrue(refined.faces(100, 0).orElseThrow().up() < 0.2, "it faces as a wall does");
        assertTrue(refined.faces(20_000, 0).orElseThrow().up() > 0.95, "and the slope as a slope");
    }

    @Test
    void theLandIsAsItWasOutsideAndComesToTheFinerHeightsWithNoStep() {
        assertEquals(slope.high(150_000, 0), refined.high(150_000, 0), 1e-9);
        double before = refined.high(HALF + 200, 0);
        for (double across = HALF; across > 50_000; across -= 200) {
            final double now = refined.high(across, 0);
            assertTrue(Math.abs(now - before) < 120, "a step at " + across);
            before = now;
        }
        assertEquals(slope.high(60_000, 0) + 5_000, refined.high(60_000, 0), 1);
    }

    @Test
    void aFaultOfTheMeasuringIsMendedFromWhatIsRoundIt() {
        assertTrue(refining.mendedPoints() > 0);
        assertEquals(slope.high(-40_000, 0), refined.high(-40_000, 0), 60);
        assertEquals(slope.high(-41_500, 300), refined.high(-41_500, 300), 60);
    }

    @Test
    void whatItIsCoveredWithIsTheLandsOwn() {
        assertEquals(Ground.GRASS, refined.cover(0, 0, 0, 1));
        assertEquals(slope.high(0, 0), refined.land().high(0, 0));
    }
}
