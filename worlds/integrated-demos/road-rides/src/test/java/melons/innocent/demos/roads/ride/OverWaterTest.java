package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.flight.Below;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Still;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverWaterTest {

    private final Below bed = (x, z) -> x;

    /** Water 500 high wherever the bed is under that. */
    private final Below over = new OverWater(bed, new Wet() {

        @Override
        public boolean at(final double across, final double along) {
            return across < 500;
        }

        @Override
        public OptionalDouble top(final double across, final double along) {
            return at(across, along) ? OptionalDouble.of(500) : OptionalDouble.empty();
        }
    });

    @Test
    void theWatersTopIsWhatLiesBelowWhereThereIsWaterAndTheLandElsewhere() {
        assertEquals(500, over.under(-300, 0), 0);
        assertEquals(500, over.under(-300, 0, 900), 0);
        assertEquals(800, over.under(800, 0), 0);
    }

    @Test
    void anEyeUnderTheWaterIsToldItsTopAllTheSame() {
        assertEquals(500, over.under(-300, 0, -100), 0);
    }

    @Test
    void aPoolIsRoundWhatIsBetweenItsFurthestCorners() {
        final Wet.Pool pool = new Wet.Pool(new Still.Lying(new Spot(10, 7, 10), List.of(new Still.Wet(List.of(new Spot(
                0, 7, 0), new Spot(20, 7, 0), new Spot(20, 7, 30)), List.of(1.0, 1.0, 1.0)))));
        assertEquals(7, pool.level(), 0);
        assertTrue(pool.round(1, 29));
        assertFalse(pool.round(21, 5));
    }
}
