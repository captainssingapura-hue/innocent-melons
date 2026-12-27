package melons.innocent.core.visibility;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What is in a picture's view: what is ahead and between its sides, however far; not what is behind, beside, over or
 * under it; whoever looks from inside a box has it partly in view. Whichever way is looked, no box any of which shows
 * is said to be out, and none said to be wholly in has a corner that does not show.
 */
class InViewTest {

    /** From nothing, looking along; twice as wide as it is tall, its top as far up as ahead. */
    private final InView level = new InView(new Spot(0, 0, 0), new Spot(1, 0, 0), new Spot(0, 1, 0), new Spot(0, 0,
            1), 2, 1);

    private Lying at(final double across, final double up, final double along) {
        return level.lying(new Bounds(new Spot(across, up, along), 500));
    }

    @Test
    void whatIsAheadIsInViewAndWhatIsNotIsOut() {
        assertEquals(Lying.WHOLLY, at(0, 0, 10_000));
        assertEquals(Lying.WHOLLY, at(0, 0, 100_000_000), "however far");
        assertEquals(Lying.OUT, at(0, 0, -10_000), "behind");
        assertEquals(Lying.OUT, at(30_000, 0, 10_000), "to the right");
        assertEquals(Lying.OUT, at(-30_000, 0, 10_000), "to the left");
        assertEquals(Lying.OUT, at(0, 20_000, 10_000), "over it");
        assertEquals(Lying.OUT, at(0, -20_000, 10_000), "under it");
        assertEquals(Lying.PARTLY, at(20_000, 0, 10_000), "across its side");
        assertEquals(Lying.PARTLY, at(0, 0, 0), "round the eye");
    }

    @Test
    void aPictureOfNoSizeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new InView(level.eye(), level.right(), level.up(),
                level.ahead(), 0, 1));
    }

    @Test
    void nothingThatShowsIsSaidToBeOut() {
        final Random random = new Random(11);
        for (int time = 0; time < 2_000; time++) {
            final Spot ahead = way(random);
            final Spot right = ahead.cross(way(random)).unit();
            final InView view = new InView(way(random).times(50_000), right, right.cross(ahead), ahead, 0.3 + 2 * random
                    .nextDouble(), 0.3 + random.nextDouble());
            final Spot least = view.eye().plus(way(random).times(100_000 * random.nextDouble()));
            final Spot most = least.plus(new Spot(random.nextDouble(), random.nextDouble(), random.nextDouble())
                    .times(60_000));
            final Lying lying = view.lying(new Bounds(least, most));
            for (int point = 0; point < 27; point++) {
                final Spot one = new Spot(between(least.across(), most.across(), point % 3), between(least.up(),
                        most.up(), point / 3 % 3), between(least.along(), most.along(), point / 9));
                if (shows(view, one, 0)) {
                    assertNotEquals(Lying.OUT, lying);
                }
                // it reaches a metre past the sides
                assertTrue(lying != Lying.WHOLLY || shows(view, one, 1_000));
            }
        }
    }

    private Spot way(final Random random) {
        return new Spot(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).unit();
    }

    private double between(final double least, final double most, final int half) {
        return least + (most - least) * half / 2;
    }

    /** Whether a point shows in the picture, or is no more than so far past its sides. */
    private boolean shows(final InView view, final Spot point, final double past) {
        final Spot from = point.minus(view.eye());
        final double ahead = from.dot(view.ahead());
        return ahead >= -past && Math.abs(from.dot(view.right())) <= Math.max(0, ahead) * view.across() + past
                && Math.abs(from.dot(view.up())) <= Math.max(0, ahead) * view.above() + past;
    }
}
