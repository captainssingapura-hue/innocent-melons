package melons.innocent.grounds.core;

import melons.innocent.plants.mocks.Growing;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ground cleared of what grows. */
class FelledTest {

    /** Level land with a tree every ten metres along a line. */
    private record Row() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 0;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }

        @Override
        public boolean grows() {
            return true;
        }

        @Override
        public List<Grown> grown(final DoubleBinaryOperator high) {
            return java.util.stream.IntStream.range(0, 10).mapToObj(at -> new Grown(new Spot(at * 1_000, 0, 0),
                    new Spot(0, 1, 0), 0, 1, Growing.BROADLEAF)).toList();
        }
    }

    @Test
    void nothingGrowsWithItsFootOnClearGroundAndAllElseIsAsItWas() {
        final Heights felled = new Felled(new Row(), (across, along) -> across >= 2_500 && across < 5_500);
        final List<Grown> left = felled.grown((across, along) -> 0);
        assertEquals(7, left.size());
        assertTrue(left.stream().noneMatch(tree -> tree.foot().across() >= 2_500 && tree.foot().across() < 5_500));
        assertTrue(felled.grows());
        assertEquals(Ground.GRASS, felled.cover(0, 1));
    }
}
