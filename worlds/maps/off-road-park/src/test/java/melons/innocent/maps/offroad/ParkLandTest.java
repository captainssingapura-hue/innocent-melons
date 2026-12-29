package melons.innocent.maps.offroad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** The park's land: level where it is to be level, driven on where it is hills, and left by nobody. */
class ParkLandTest {

    private static final double EDGE = 1_280;
    /** More than any tyre holds on anything. */
    private static final double TOO_STEEP = 1.05;

    private final ParkLand land = new ParkLand();

    /** How high it is over the field, in metres. */
    private double over(final double across, final double along) {
        return (land.high(across * 100, along * 100) + land.datum()) / 100;
    }

    /** How steep it is at a spot, whichever way that is steepest. */
    private double steep(final double across, final double along) {
        return Math.hypot(over(across + 0.5, along) - over(across - 0.5, along), over(across, along + 0.5) - over(
                across, along - 0.5));
    }

    @Test
    void theFieldIsLevelWhereNoPieceStands() {
        for (int round = 0; round < 360; round += 15) {
            for (int out = 0; out <= 300; out += 50) {
                final double x = out * Math.sin(Math.toRadians(round));
                final double z = out * Math.cos(Math.toRadians(round));
                final boolean slopes = Math.abs(x) <= 110 && Math.abs(z) >= 60 && Math.abs(z) <= 170;
                final boolean uneven = x < -110 && x >= -225 && Math.abs(z) <= 100;
                if (!slopes && !uneven) {
                    assertEquals(0, over(x, z), 1e-9);
                }
            }
        }
    }

    @Test
    void whoeverDrivesOutComesToGroundTooSteepToClimbOnEverySide() {
        for (double beside = -EDGE; beside <= EDGE; beside += 20) {
            assertTrue(steepestOutward(beside, 1, 0) > TOO_STEEP, "east, " + beside + " along");
            assertTrue(steepestOutward(beside, -1, 0) > TOO_STEEP, "west, " + beside + " along");
            assertTrue(steepestOutward(beside, 0, 1) > TOO_STEEP, "north, " + beside + " across");
            assertTrue(steepestOutward(beside, 0, -1) > TOO_STEEP, "south, " + beside + " across");
        }
    }

    /** The steepest climb going out by the last of the land on one side, {@code beside} the middle of it. */
    private double steepestOutward(final double beside, final int east, final int north) {
        double most = 0;
        for (double out = EDGE - 40; out < EDGE; out++) {
            final double across = east == 0 ? beside : east * out;
            final double along = north == 0 ? beside : north * out;
            most = Math.max(most, over(across + east, along + north) - over(across, along));
        }
        return most;
    }

    @Test
    void theHillsAreMostlyDrivenOnAndHereAndThereHard() {
        int all = 0;
        int easy = 0;
        int hard = 0;
        for (double across = -950; across <= 950; across += 10) {
            for (double along = -950; along <= 950; along += 10) {
                if (Math.hypot(across, along) > 600) {
                    final double steep = steep(across, along);
                    all++;
                    easy += steep < 0.45 ? 1 : 0;
                    hard += steep > 0.6 ? 1 : 0;
                }
            }
        }
        assertTrue(easy > 0.7 * all, easy + " of " + all + " are easily driven on");
        assertTrue(hard > 0.005 * all, hard + " of " + all + " are hard");
    }
}
