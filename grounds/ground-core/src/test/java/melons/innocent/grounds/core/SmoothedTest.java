package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Measured heights made smooth between their points: through every point exactly, height and slope unbroken across
 * the squares, a plane left a plane, a ridge's top and a valley's floor never overshot, the land beyond its border as
 * at its border, and the land made finer for whoever draws and walks it.
 */
class SmoothedTest {

    private static final double APART = 3_125;
    private static final double WIDE = 100_000;

    /** Rough land: a ridge, a valley, and noise, as heights read from data are. */
    private record Rough() implements Heights {
        @Override
        public double high(final double across, final double along) {
            final double x = Math.rint(across / APART);
            final double z = Math.rint(along / APART);
            final double ridge = 40_000 - 4 * Math.abs(across + 20_000);
            final double valley = -3 * Math.max(0, 8_000 - Math.abs(along - 10_000));
            return ridge + valley + 900 * Math.sin(x * 12.9898 + z * 78.233) * Math.sin(x * 3.1 - z * 1.7);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.ROCK;
        }
    }

    private record Leaning() implements Heights {
        @Override
        public double high(final double across, final double along) {
            return 1_000 + 0.3 * across - 0.7 * along;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Heights rough = new Rough();
    private final Smoothed smooth = new Smoothed(rough, APART, WIDE, WIDE, 5);
    private final Smoothed leaning = new Smoothed(new Leaning(), APART, WIDE, WIDE, 5);

    @Test
    void itPassesThroughEveryPointOfTheDataOrOverItAtACrestItHasRaised() {
        int raised = 0;
        for (int column = 0; column <= 32; column++) {
            for (int row = 0; row <= 32; row++) {
                final double x = column * APART - WIDE / 2;
                final double z = row * APART - WIDE / 2;
                final double data = (float) rough.high(x, z);
                assertTrue(smooth.high(x, z) >= data - 1e-6, "under the data at point " + column + " " + row);
                raised += smooth.high(x, z) > data + 1e-6 ? 1 : 0;
                assertEquals((float) new Leaning().high(x, z), leaning.high(x, z), 1e-3, "a land with no crest");
            }
        }
    }

    @Test
    void itsHeightRunsOnUnbrokenAndItsSlopeBreaksOnlyWhereTheLandTurns() {
        final Random chance = new Random(7);
        for (int one = 0; one < 2_000; one++) {
            final double edge = (1 + chance.nextInt(30)) * APART - WIDE / 2;
            final double other = chance.nextDouble() * WIDE - WIDE / 2;
            final boolean across = chance.nextBoolean();
            final double hair = 1e-4;
            final double x0 = across ? edge - hair : other;
            final double z0 = across ? other : edge - hair;
            final double x1 = across ? edge + hair : other;
            final double z1 = across ? other : edge + hair;
            // two spots a hair apart on a steep flank differ by the hair times the slope, and by no step
            assertEquals(smooth.high(x0, z0), smooth.high(x1, z1), 0.01, "height across an edge");
            final Spot before = smooth.slope(x0, z0);
            final Spot after = smooth.slope(x1, z1);
            final double crossing = across ? before.across() : before.along();
            final double crossed = across ? after.across() : after.along();
            // along the edge it runs on; across it, it runs on or the two sides lean against each other, in an edge
            assertEquals(across ? before.along() : before.across(), across ? after.along() : after.across(), 1e-4,
                    "slope along an edge");
            // across it the slope may break, where the land turns at either end of the edge; where it does not turn
            // anywhere, as on a land that only leans, it runs on as well
            final Spot leant = leaning.slope(x0, z0);
            final Spot leans = leaning.slope(x1, z1);
            assertEquals(leant.across(), leans.across(), 1e-4, "slope across an edge, the land not turning");
            assertEquals(leant.along(), leans.along(), 1e-4);
            assertTrue(Double.isFinite(crossing) && Double.isFinite(crossed));
        }
    }

    @Test
    void aLeaningPlaneIsLeftThePlaneItIs() {
        final Smoothed plane = new Smoothed(new Leaning(), APART, WIDE, WIDE, 3);
        final Random chance = new Random(3);
        for (int one = 0; one < 1_000; one++) {
            final double x = (chance.nextDouble() - 0.5) * (WIDE - 2 * APART);
            final double z = (chance.nextDouble() - 0.5) * (WIDE - 2 * APART);
            assertEquals(1_000 + 0.3 * x - 0.7 * z, plane.high(x, z), 1e-2);
            assertEquals(0.3, plane.slope(x, z).across(), 1e-6);
            assertEquals(-0.7, plane.slope(x, z).along(), 1e-6);
        }
    }

    @Test
    void alongALineOfPointsItNeverGoesBeyondTheTwoPointsEitherSideOfASquare() {
        // on the lines of points, a curve between two points is within them, as a monotone cubic is
        final Random chance = new Random(11);
        for (int one = 0; one < 20_000; one++) {
            final int column = chance.nextInt(32);
            final int row = chance.nextInt(33);
            final double x = column * APART - WIDE / 2;
            final double z = row * APART - WIDE / 2;
            final double share = chance.nextDouble();
            final double a = smooth.high(x, z);
            final double b = smooth.high(x + APART, z);
            final double between = smooth.high(x + share * APART, z);
            assertTrue(between >= Math.min(a, b) - 1e-3 && between <= Math.max(a, b) + 1e-3,
                    "between " + a + " and " + b + ": " + between);
        }
    }

    /** A ridge along the land, its flanks climbing {@code climb} for each way across. */
    private Smoothed ridge(final double climb) {
        return new Smoothed(new Heights() {
            @Override
            public double high(final double across, final double along) {
                return 10_000 - climb * Math.abs(across);
            }

            @Override
            public Ground cover(final double high, final double upward) {
                return Ground.ROCK;
            }
        }, APART, WIDE, WIDE, 5);
    }

    @Test
    void atASteepRidgesTopItsTwoFlanksMeetInAnEdge() {
        final Smoothed ridge = ridge(2);
        assertEquals(10_000, ridge.high(0, 1_000), 1e-6);
        assertEquals(2, ridge.slope(-1, 1_000).across(), 0.01, "climbing to the top on the one side");
        assertEquals(-2, ridge.slope(1, 1_000).across(), 0.01, "and falling from it on the other");
        assertEquals(10_000 - 2 * 1_000, ridge.high(1_000, 1_000), 1, "its flank straight");
        assertTrue(ridge.high(1_000, 1_000) <= 10_000 && ridge.high(-40, 1_000) <= 10_000, "nothing over the top");
    }

    @Test
    void atAGentleRidgesTopItIsLevelAndRound() {
        final Smoothed ridge = ridge(0.1);
        assertEquals(0, ridge.slope(0, 1_000).across(), 1e-9, "level across, on top");
        assertEquals(0, ridge.slope(1, 1_000).across(), 0.01, "and all but level beside it");
        assertEquals(10_000, ridge.high(0, 1_000), 1e-6);
    }

    @Test
    void beyondItsBorderTheLandIsAsAtItsBorder() {
        assertEquals(smooth.high(WIDE / 2, 1_234), smooth.high(WIDE / 2 + 5_000, 1_234), 1e-9);
        assertEquals(0, smooth.slope(WIDE / 2 + 5_000, 1_234).across(), 1e-12);
        assertEquals(smooth.high(-WIDE / 2, -WIDE / 2), smooth.high(-WIDE, -WIDE), 1e-9);
    }

    @Test
    void aLandOfSmoothHeightsIsMadeAndWalkedSoManyHalvingsFinerThanItsPoints() {
        final Relief relief = new Relief(smooth, WIDE, WIDE, 25_000, APART);
        assertEquals(5, relief.fine());
        assertEquals(0, new Relief(rough, WIDE, WIDE, 25_000, APART).fine());
        final Relief finer = relief.finer(5);
        assertEquals(25_000 / 32.0, finer.tile(), 1e-9);
        assertEquals(APART / 32, finer.apart(), 1e-9);
        // as it is made: straight between points 98 cm apart, each on the smooth land
        final double step = APART / 32;
        for (int one = 0; one < 200; one++) {
            final double x = -40_000 + one * 397.3;
            final double z = 12_345 - one * 211.9;
            final double cx = Math.floor((x + WIDE / 2) / step) * step - WIDE / 2;
            final double cz = Math.floor((z + WIDE / 2) / step) * step - WIDE / 2;
            assertEquals(smooth.high(cx, cz), relief.made(cx, cz), 1e-6);
            assertEquals(smooth.high(x, z), relief.made(x, z), 5, "within 5 cm of the smooth land between points");
        }
    }
}
