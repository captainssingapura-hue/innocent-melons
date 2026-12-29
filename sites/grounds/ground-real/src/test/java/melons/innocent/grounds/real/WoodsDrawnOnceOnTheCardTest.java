package melons.innocent.grounds.real;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Who draws a small land's trees: the land with its ground, or what else grows on it, and never both. Passed over where
 * the elevation or the land-cover file is not in the cache.
 */
class WoodsDrawnOnceOnTheCardTest {

    private static final String TREES = "Trees shown as trees";
    private static final String BAKED = "woods:";

    @Test
    void theValleysTreesAreDrawnWithItsGroundAndNotOnceMore() {
        assumed();
        try (ValleySeen valley = new ValleySeen(false)) {
            valley.settled(valley.camera(2_500, 300, 150, 265, -8));
            assertTrue(told(valley), "how far off they are trees is the land's to say");
            assertTrue(valley.place().said().lines().noneMatch(line -> line.startsWith(BAKED)), valley.place().said());
            assertEquals(List.of(), valley.card().heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void orByThemselvesWhereTheLandHasNoWoodsOfItsOwn() {
        assumed();
        try (ValleySeen valley = new ValleySeen(true)) {
            assertTrue(!told(valley) && valley.place().said().lines().anyMatch(line -> line.startsWith(BAKED)), valley
                    .place().said());
        }
    }

    private void assumed() {
        final Place place = new Valley().place();
        Assumptions.assumeTrue(new Elevation().has(place.southmost(), place.westmost()) && new LandCover().had(place
                .north(), place.east()), "the elevation or the land-cover file is not in the cache");
    }

    private boolean told(final ValleySeen valley) {
        return valley.place().dials().stream().anyMatch(dial -> dial.name().startsWith(TREES));
    }
}
