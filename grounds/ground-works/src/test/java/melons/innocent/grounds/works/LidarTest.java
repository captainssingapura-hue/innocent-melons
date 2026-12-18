package melons.innocent.grounds.works;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Rays that are returned by blocks and pass on weaker, among a few blocks and over the whole base map. */
class LidarTest {

    private final Spot right = new Spot(1, 0, 0);
    private final Spot up = new Spot(0, 1, 0);
    private final Spot ahead = new Spot(0, 0, 1);

    private Passing block(final String name, final double from, final double passes) {
        return new Passing(name, new Bounds(new Spot(-500, -500, from), new Spot(500, 500, from + 100)), passes);
    }

    @Test
    void aRayIsReturnedByEachBlockOnItsWayWithWhatTheOnesBeforeItPassedUntilItIsSpent() {
        final Lidar lidar = new Lidar(List.of(block("far", 3_000, 0), block("half", 1_000, 0.5), block("quarter",
                2_000, 0.25), block("behind the eye", -2_000, 0), block("beyond a solid one", 4_000, 0),
                new Passing("aside", new Bounds(new Spot(90_000, 0, 0), new Spot(90_100, 100, 100)), 0)));
        // a narrow fan straight ahead
        final Lidar.Returned returned = lidar.swept(new Spot(0, 0, 0), right, up, ahead, 2, new Lidar.Fan(4, 4, 1,
                0.02), 1);
        assertEquals(1, returned.strength()[1], 1e-12, "the first met, at full strength");
        assertEquals(0.5, returned.strength()[2], 1e-12, "the next, by what the first passed");
        assertEquals(0.125, returned.strength()[0], 1e-12, "the solid one behind both");
        assertEquals(0, returned.strength()[4], 0, "nothing beyond a solid one");
        assertEquals(0, returned.strength()[3], 0, "nor behind the eye");
        assertEquals(0, returned.strength()[5], 0, "nor out of the fan");
        assertEquals(3, returned.count());
        // and a ray weaker than is counted is gone before the third
        assertEquals(0, lidar.swept(new Spot(0, 0, 0), right, up, ahead, 2, new Lidar.Fan(4, 4, 1, 0.2), 1)
                .strength()[0], 0);
    }

    @Test
    void aSmallBlockFarOffFallsBetweenThinRaysAndIsReturnedByRaysAsWideAsTheWayToTheNext() {
        final Passing post = new Passing("a post", new Bounds(new Spot(1_230, 0, 100_000), new Spot(1_260, 300,
                100_030)), 0);
        final Passing wall = new Passing("a wall beyond", new Bounds(new Spot(-90_000, -90_000, 200_000), new Spot(
                90_000, 90_000, 200_100)), 0);
        final Lidar lidar = new Lidar(List.of(post, wall));
        int thin = 0;
        for (int turn = 0; turn < 40; turn++) {
            thin += lidar.swept(new Spot(0, 0, 0), right, up, ahead, 48, new Lidar.Fan(16, 9, 16.0 / 9, 0.02), turn)
                    .strength()[0] > 0 ? 1 : 0;
            final Lidar.Returned wide = lidar.swept(new Spot(0, 0, 0), right, up, ahead, 48, new Lidar.Fan(16, 9,
                    16.0 / 9, 0.02, 1), turn);
            assertTrue(wide.strength()[0] > 0, "wide rays return it every sweep");
            assertEquals(1, wide.strength()[1], 1e-12, "and it does not hide the wall behind from the rays beside");
        }
        assertTrue(thin < 5, "thin rays met it " + thin + " sweeps of 40");
    }

    private double[] round(final Lidar lidar, final Lidar.Fan fan) {
        final double[] best = new double[lidar.blocks().size()];
        for (int turn = 0; turn < 72; turn++) {
            final double yaw = Math.toRadians(turn * 5.0);
            final Lidar.Returned returned = lidar.swept(new Spot(0, 15_000, 0), new Spot(Math.cos(yaw), 0,
                    -Math.sin(yaw)), up, new Spot(Math.sin(yaw), -0.1, Math.cos(yaw)), 48, fan, turn);
            for (int block = 0; block < best.length; block++) {
                best[block] = Math.max(best[block], returned.strength()[block]);
            }
        }
        return best;
    }

    @Test
    void overTheBaseMapNoTileBuriedUnderAFullOneReturnsAThinRayAndASweepIsCheap() {
        final Lidar lidar = new Lidar(new Surveyed(new Rim().sited(), true).blocks());
        // from over the level ground, looking all round, thin rays and then wide
        final double[] thin = round(lidar, new Lidar.Fan(64, 36, 16.0 / 9, 0.02));
        final long began = System.nanoTime();
        final double[] wide = round(lidar, new Lidar.Fan(48, 27, 2.4, 0.02, 1));
        final double each = (System.nanoTime() - began) / 1e6 / 72;
        int buried = 0;
        int widely = 0;
        int seen = 0;
        int more = 0;
        for (int block = 0; block < thin.length; block++) {
            final Passing one = lidar.blocks().get(block);
            // under the plateau's top, well inside it: the two tiles under a full one
            if (one.box().least().across() >= 100_000 && one.box().least().along() >= 100_000
                    && one.box().most().up() <= 20_000) {
                buried++;
                assertEquals(0, thin[block], 0, one.name() + " is buried and returned a thin ray");
                widely += wide[block] > 0 ? 1 : 0;
            }
            assertTrue(wide[block] >= thin[block] - 1e-12 || thin[block] == 0 || wide[block] > 0, one.name());
            seen += thin[block] > 0 ? 1 : 0;
            more += wide[block] > 0 ? 1 : 0;
        }
        assertTrue(buried >= 18, "tiles buried: " + buried);
        assertTrue(seen > 200 && seen < thin.length, "returned: " + seen + " of " + thin.length);
        assertTrue(more >= seen, "wide rays return no fewer");
        assertTrue(thin[thin.length - 2] > 0 && wide[wide.length - 2] > 0, "the house is returned");
        System.out.printf("%d blocks: thin rays returned %d, wide %d (%d of %d buried among them); a wide sweep of"
                + " %d rays %.2f ms%n", thin.length, seen, more, widely, buried, 48 * 27, each);
        assertTrue(each < 30, "a sweep took " + each + " ms");
    }
}
