package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A pool's still water lies at its level over all of its bed that is under that and nowhere else, each corner of it
 * knowing how deep the land lies under it: nothing at its edge, the bowl's depth at its middle. A land with nothing
 * that holds water has none.
 */
class StillTest {

    /** Level land 60 m up. */
    private record Level() implements Heights {
        @Override
        public double high(final double across, final double along) {
            return 6_000;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    /** 100 m long east and west, 60 m wide, its rim 50 m up and 20 m deep. */
    private final Dug bowl = new Bowl(1_000, 2_000, 10_000, 6_000, 90, 5_000, 2_000).dug();
    private final Relief land = new Relief(new Level(), 400_000, 400_000, 100_000, 3_125);

    @Test
    void aPoolsWaterLiesOverItsBedAtItsLevelAndKnowsHowDeepTheBedIs() {
        final List<Still.Lying> waters = new Still(land.with(List.of(new Pool(bowl, 5_000)))).waters();
        assertEquals(1, waters.size());
        final Still.Lying water = waters.getFirst();
        assertEquals(5_000, water.middle().up(), 1e-9);
        double deepest = 0;
        double area = 0;
        for (final Still.Wet wet : water.pieces()) {
            for (int corner = 0; corner < wet.corners().size(); corner++) {
                final Spot at = wet.corners().get(corner);
                assertEquals(5_000, at.up(), 1e-9);
                final double out = Math.hypot((at.across() - 1_000) / 5_000, (at.along() - 2_000) / 3_000);
                assertTrue(out < 1 + 1e-9, "within its rim: " + out);
                assertEquals(2_000 * (1 - out * out), wet.deep().get(corner), 60, "as deep as the bowl is there");
                deepest = Math.max(deepest, wet.deep().get(corner));
            }
            area += Math.abs(new Clip().twice(wet.corners())) / 2;
        }
        assertEquals(2_000, deepest, 1e-6);
        // an oval of 32 sides: a little less than the oval itself
        assertEquals(Math.PI * 5_000 * 3_000, area, 0.01 * Math.PI * 5_000 * 3_000);
    }

    @Test
    void waterStandingLowerCoversLessOfTheBed() {
        final List<Still.Lying> low = new Still(land.with(List.of(new Pool(bowl, 4_000)))).waters();
        double area = 0;
        for (final Still.Wet wet : low.getFirst().pieces()) {
            area += Math.abs(new Clip().twice(wet.corners())) / 2;
            wet.deep().forEach(deep -> assertTrue(deep <= 1_000 + 1e-6, "no deeper than the water: " + deep));
        }
        // half the depth is under it, and the bowl's depth goes by the square of how far out: so half the oval
        assertEquals(Math.PI * 5_000 * 3_000 / 2, area, 0.03 * Math.PI * 5_000 * 3_000);
    }

    @Test
    void aLandWithNothingThatHoldsWaterHasNone() {
        assertTrue(new Still(land).waters().isEmpty());
        assertTrue(new Still(land.with(List.of(bowl))).waters().isEmpty(), "a bed alone holds none");
    }
}
