package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Ground;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where rock stands bare, on slopes made for it and on a real ridge. */
class BareRockTest {

    private final BareRock granite = new BareRock(Stone.GRANITE);

    /** The share of an even slope so many degrees steep that is bare. */
    private double share(final BareRock rock, final double degrees, final Ground covers) {
        final double climbs = Math.tan(Math.toRadians(degrees));
        final DoubleBinaryOperator slope = (across, along) -> across * climbs;
        int bare = 0;
        for (int at = 0; at < 10_000; at++) {
            bare += rock.at(at % 100 * 2_500, at / 100 * 2_500, Math.cos(Math.toRadians(degrees)), covers, slope) ? 1
                    : 0;
        }
        return bare / 10_000.0;
    }

    @Test
    void theSteeperTheMoreOfItIsBareAndNoGentleSlopeIs() {
        assertEquals(0, share(granite, 25, Ground.SCREE));
        assertTrue(share(granite, 35, Ground.SCREE) < 0.25);
        assertEquals(0.5, share(granite, 38, Ground.SCREE), 0.1);
        assertTrue(share(granite, 41, Ground.SCREE) > 0.75);
        assertEquals(1, share(granite, 45, Ground.SCREE));
    }

    @Test
    void underWoodsItTakesMore() {
        assertTrue(share(granite, 38, Ground.FOREST) < 0.2);
        assertEquals(0.5, share(granite, 42, Ground.FOREST), 0.1);
    }

    @Test
    void whereNothingIsSaidOfTheRockTheRuleBaresNone() {
        assertEquals(0, share(new BareRock(Stone.UNSAID), 70, Ground.SCREE));
    }

    @Test
    void dolomiteStandsOverItsScreeAndEachIsOfItsOwnKind() {
        final BareRock dolomite = new BareRock(Stone.DOLOMITE);
        assertTrue(share(dolomite, 32, Ground.SCREE) < 0.05, "scree lies as steep as it can rest");
        assertTrue(share(dolomite, 42, Ground.SCREE) > 0.85, "and no steeper");
        assertTrue(share(dolomite, 42, Ground.GRASS) < 0.3);
        assertEquals(Ground.DOLOMITE, Stone.DOLOMITE.of(Ground.ROCK));
        assertEquals(Ground.DOLOMITE_SCREE, Stone.DOLOMITE.of(Ground.SCREE));
        assertEquals(Ground.GRASS, Stone.DOLOMITE.of(Ground.GRASS));
        assertEquals(Ground.ROCK, Stone.GRANITE.of(Ground.ROCK));
    }

    @Test
    void aSpurIsBaredSoonerThanAGully() {
        final double climbs = Math.tan(Math.toRadians(38));
        int spur = 0;
        int gully = 0;
        for (int at = 0; at < 2_000; at++) {
            final double along = at * 2_500.0;
            final double upward = Math.cos(Math.toRadians(38));
            spur += granite.at(0, along, upward, Ground.SCREE, (x, z) -> z * climbs - 0.3 * Math.abs(x)) ? 1 : 0;
            gully += granite.at(0, along, upward, Ground.SCREE, (x, z) -> z * climbs + 0.3 * Math.abs(x)) ? 1 : 0;
        }
        assertTrue(spur > 1.5 * gully, spur + " of the spur and " + gully + " of the gully");
    }

    /** The Ao-Tai ridge, were it granite all over: some of its steep sides are bare, and by far the most is not. */
    @Test
    void theSameRuleLeavesTheAoTaiRidgeMostlyCovered() {
        final Place ridge = new Place("aotai");
        final Elevation elevation = new Elevation();
        Assumptions.assumeTrue(elevation.has(33, 107) && elevation.has(34, 107) && new LandCover().had(ridge.north(),
                ridge.east()), "the caches have not the files");
        final DoubleBinaryOperator high = (across, along) -> 100 * elevation.metres(ridge.north(along / 100),
                ridge.east(across / 100));
        int looked = 0;
        int bare = 0;
        for (double across = -3_100_000; across <= 3_100_000; across += 20_000) {
            for (double along = -1_500_000; along <= 1_500_000; along += 20_000) {
                final double east = (high.applyAsDouble(across + 1_562, along) - high.applyAsDouble(across - 1_562,
                        along)) / 3_124;
                final double north = (high.applyAsDouble(across, along + 1_562) - high.applyAsDouble(across, along
                        - 1_562)) / 3_124;
                bare += granite.at(across, along, 1 / Math.sqrt(1 + east * east + north * north), Ground.FOREST, high)
                        ? 1 : 0;
                looked++;
            }
        }
        final double share = (double) bare / looked;
        assertTrue(share > 0.05 && share < 0.2, "bare: " + share);
    }
}
