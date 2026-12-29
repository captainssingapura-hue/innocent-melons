package melons.innocent.maps.offroad;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Stretch;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The park's land: level where it is to be level, driven on where it is hills, and fenced all round. */
class ParkLandTest {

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
    void aFenceGoesAllTheWayRoundItOnTheGround() {
        final Relief relief = land.relief();
        final List<Stretch.Body> fence = land.laid().stream().filter(Boundary.class::isInstance).map(one -> one.on(
                relief).banked()).toList();
        final double far = ParkLand.FENCED;
        for (double beside = -far; beside <= far; beside += 1.5) {
            for (final double[] at : new double[][] {{beside, far}, {beside, -far}, {far, beside}, {-far, beside}}) {
                final Spot foot = new Spot(at[0] * 100, relief.natural(at[0] * 100, at[1] * 100), at[1] * 100);
                for (final double high : new double[] {20, 120}) {
                    assertTrue(in(fence, foot.plus(new Spot(0, high, 0))), at[0] + ", " + at[1] + ", " + high + " up");
                }
            }
        }
    }

    /** Whether {@code spot} is in any of it, or no further from it than a hand is thick. */
    private boolean in(final List<Stretch.Body> fence, final Spot spot) {
        return fence.stream().anyMatch(length -> length.solid().solids().stream().anyMatch(one -> one.bounds().overlaps(
                new Bounds(spot.minus(length.at()), 3)) && one.form().orElseThrow().off(spot.minus(length.at())).far()
                        < 3));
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
