package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Layers;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The picture of a land's ground: each ground its own colour on the whole, where it lies, and mixed at an edge. */
class GroundPaintedTest {

    /** Level, a wood but for one corner of it, which is under snow. */
    private record Cornered() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.FOREST;
        }

        @Override
        public Ground cover(final double across, final double along, final double high, final double upward) {
            return across > 10_000 && along > 20_000 ? Ground.SNOW : Ground.FOREST;
        }
    }

    private final GroundPainted painted = new GroundPainted(new Relief(new Cornered(), 80_000, 80_000, 20_000,
            2_500));
    private final Layers picture = painted.painted(Runnable::run).join();

    /** The mean green of the picture over a square of the land, in centimetres. */
    private double green(final double across, final double along, final double wide) {
        double sum = 0;
        for (int at = 0; at < 1_024; at++) {
            final var on = painted.on(new Spot(across + (at % 32 + 0.5) * wide / 32, 0, along + (at / 32 + 0.5) * wide
                    / 32));
            sum += picture.at(0, on.x(), on.y())[1] / 1_024;
        }
        return sum;
    }

    private double plain(final Ground ground) {
        return (new GroundShades(painted.step()).plain(ground) >> 8 & 0xff) / 255.0;
    }

    @Test
    void eachGroundIsWhereItLiesAndOfItsOwnColourOnTheWhole() {
        assertEquals(plain(Ground.SNOW), green(20_000, 25_000, 10_000), 0.02);
        assertEquals(plain(Ground.FOREST), green(-30_000, 25_000, 20_000), 0.02);
        assertEquals(plain(Ground.FOREST), green(15_000, -10_000, 20_000), 0.02);
    }

    @Test
    void atAnEdgeOneGoesOverIntoTheOther() {
        final double edge = green(9_990, 25_000, 20);
        assertTrue(edge > plain(Ground.FOREST) + 0.1 && edge < plain(Ground.SNOW) - 0.1, "at the edge: " + edge);
    }

    @Test
    void aLargeLandHasNoMorePointsThanACardIsToKeep() {
        final GroundPainted large = new GroundPainted(new Relief(new Cornered(), 6_400_000, 3_200_000, 100_000,
                3_125));
        assertTrue((long) large.across() * large.down() <= 1 << 24, large.across() + " by " + large.down());
        assertEquals(2 * large.down(), large.across());
    }
}
