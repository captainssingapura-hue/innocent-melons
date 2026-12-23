package melons.innocent.grounds.works;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Holding;
import melons.innocent.grounds.core.Pitch;
import melons.innocent.grounds.core.PitchSize;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Laid;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A small pitch set down where land falls away under it, with no window: the bed levelled for it, and it on that. */
class LevelledTest {

    private static final double ACROSS = 20_000;
    private static final double ALONG = 5_000;
    private final Relief natural = new Relief(new Falling(), 100_000, 100_000, 10_000, 500);

    /** A land that rises evenly, one in forty. */
    private record Falling() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 1_000 + across / 40;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private Levelled pitch() {
        final Pitch pitch = new Pitch();
        return new Levelled(new Laid(List.of(new Laid.Stood(pitch, pitch.existence("a pitch", Map.of(pitch.size(),
                new PitchSize(4_000, 2_000, 200), pitch.holding(), new Holding.Enclosed(20, 25, 0))), "small", new Spot(
                        ACROSS, 0, ALONG)))), 0);
    }

    @Test
    void theBedIsAtTheMeanOfTheLandDugWhereThatIsHigherAndFoundedUnderItWhereItIsLower() {
        final Stretch stretch = pitch().on(natural);
        final double level = stretch.banked().at().up();
        assertEquals(1_000 + ACROSS / 40, level, 5, "the mean, as near as looking every two metres tells");
        final Bounds bed = pitch().bed();
        final double high = bed.most().across() - 1;
        assertTrue(natural.natural(high, ALONG) > level && stretch.dug().getFirst().high(high, ALONG) <= level + 1e-9,
                "dug down to it");
        final Bounds block = stretch.banked().solid().lengths().getFirst().round();
        assertEquals(0, block.most().up(), 1e-9, "its top at the level");
        assertTrue(level + block.least().up() < natural.natural(bed
                .least().across(), ALONG), "founded under the lowest of the land");
        final Bounds stands = stretch.laid().getFirst().body().solid().lengths().stream().map(Umbrella.Fitted::round)
                .reduce(Bounds::and).orElseThrow();
        assertEquals(level, stretch.laid().getFirst().body().at().up() + stands.least().up(), 1e-6, "the pitch on it");
    }
}
