package melons.innocent.core.visibility;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What land hides from an eye. A ridge hides what is low behind it and not what reaches over it, nor what is before
 * it; land too near, land with a hole in it and land the eye is under hide nothing. Of hilly land nothing is said to
 * be hidden that a straight look from anywhere near the eye reaches. As the eye goes on it is found again, and as land
 * comes that is lower, nothing is said to be hidden by what is gone; land that comes as high as it was changes nothing.
 */
class LandLidarTest {

    /** Ten kilometres each way, in pieces of a kilometre. */
    private static final int PIECES = 10;
    private static final double PIECE = 100_000;

    private final Queue<Runnable> waiting = new ArrayDeque<>();
    private final DoubleBinaryOperator ridge = (x, z) -> z >= 200_000 && z < 230_000 ? 30_000 : 0;
    private final Spot eye = new Spot(0, 200, 0);
    /** Three kilometres off, beyond the ridge: ten metres high. */
    private final Bounds low = new Bounds(new Spot(0, 500, 300_000), 500);

    /** A piece of land, each square fifty metres across level at what {@code high} says of its middle. */
    private Columns piece(final int across, final int along, final DoubleBinaryOperator high) {
        final double x = (across - PIECES / 2.0) * PIECE;
        final double z = (along - PIECES / 2.0) * PIECE;
        final Columns piece = new Columns(x, z, PIECE);
        for (double i = x; i < x + PIECE; i += Columns.WIDE) {
            for (double j = z; j < z + PIECE; j += Columns.WIDE) {
                final double up = high.applyAsDouble(i + Columns.WIDE / 2, j + Columns.WIDE / 2);
                piece.covered(new Spot(i, up, j), List.of(new Spot(0, 0, 0), new Spot(0, 0, Columns.WIDE), new Spot(
                        Columns.WIDE, 0, Columns.WIDE), new Spot(Columns.WIDE, 0, 0)));
            }
        }
        return piece;
    }

    private List<Columns> land(final DoubleBinaryOperator high) {
        final List<Columns> land = new ArrayList<>();
        for (int across = 0; across < PIECES; across++) {
            for (int along = 0; along < PIECES; along++) {
                land.add(piece(across, along, high));
            }
        }
        return land;
    }

    private boolean hidden(final Optional<Rays> rays, final Bounds box) {
        return rays.map(known -> known.behind(box)).orElse(false);
    }

    private boolean hidden(final double from, final Spot seen, final List<Columns> land, final Bounds box) {
        return hidden(new LandLidar(from, Runnable::run).from(seen, land), box);
    }

    @Test
    void aRidgeHidesWhatIsLowBehindItAndNothingElse() {
        final List<Columns> land = land(ridge);
        assertTrue(hidden(50_000, eye, land, low));
        assertFalse(hidden(50_000, eye, land, new Bounds(new Spot(0, 30_000, 300_000), 30_000)), "reaching over it");
        assertFalse(hidden(50_000, eye, land, new Bounds(new Spot(0, 500, 150_000), 500)), "before it");
        assertFalse(hidden(50_000, eye, land, new Bounds(new Spot(0, 500, -300_000), 500)), "the other way");
        assertFalse(hidden(50_000, new Spot(0, 200_000, 0), land, low), "from high over them");
    }

    @Test
    void landTooNearStopsNoRay() {
        assertFalse(hidden(240_000, eye, land(ridge), low));
    }

    @Test
    void whatALookReachesThroughAGapIsNotHidden() {
        final DoubleBinaryOperator cut = (x, z) -> Math.abs(x) < 7_500 ? 0 : ridge.applyAsDouble(x, z);
        assertFalse(hidden(50_000, eye, land(cut), low));
        final List<Columns> missing = land(ridge);
        missing.removeIf(piece -> piece.first() == 0 && piece.row() == (int) (200_000 / Columns.WIDE));
        assertFalse(hidden(50_000, eye, missing, low), "none of the land there drawn at all");
    }

    @Test
    void fromUnderTheLandNothingIsHidden() {
        assertFalse(hidden(50_000, new Spot(0, -500, 0), land(ridge), low));
    }

    @Test
    void nothingIsHiddenThatALookFromNearTheEyeReaches() {
        final Random random = new Random(11);
        final DoubleBinaryOperator hills = (x, z) -> 9_000 * (Math.sin(x / 31_000) + Math.sin(z / 23_000 + x / 90_000)
                + Math.sin((x - z) / 17_000));
        final DoubleBinaryOperator steps = (x, z) -> hills.applyAsDouble((Math.floor(x / Columns.WIDE) + 0.5)
                * Columns.WIDE, (Math.floor(z / Columns.WIDE) + 0.5) * Columns.WIDE);
        final List<Columns> land = land(hills);
        int hidden = 0;
        for (int stop = 0; stop < 3; stop++) {
            final double x = random.nextDouble(-100_000, 100_000);
            final double z = random.nextDouble(-100_000, 100_000);
            final Spot fired = new Spot(x, steps.applyAsDouble(x, z) + 4_000, z);
            final Rays rays = new LandLidar(50_000, Runnable::run).from(fired, land).orElseThrow();
            for (int one = 0; one < 3_000; one++) {
                final double across = random.nextDouble(-450_000, 450_000);
                final double along = random.nextDouble(-450_000, 450_000);
                final Bounds box = new Bounds(new Spot(across, steps.applyAsDouble(across, along) + 1_000, along),
                        1_000);
                if (rays.behind(box)) {
                    hidden++;
                    final double turn = random.nextDouble(2 * Math.PI);
                    final Spot near = fired.plus(new Spot(Math.sin(turn), 0, Math.cos(turn)).times(Rays.REACH));
                    final Spot top = new Spot(random.nextBoolean() ? box.least().across() : box.most().across(),
                            box.most().up(), random.nextBoolean() ? box.least().along() : box.most().along());
                    assertTrue(stopped(near, top, steps), () -> "seen from " + near + ": " + top);
                }
            }
        }
        assertTrue(hidden > 500, "some of it is hidden: " + hidden);
    }

    /** Whether a straight look from one spot to another goes under the land on the way. */
    private boolean stopped(final Spot from, final Spot to, final DoubleBinaryOperator high) {
        final Spot way = to.minus(from);
        final int steps = (int) (way.length() / 500);
        for (int step = 1; step < steps; step++) {
            final Spot at = from.plus(way.times((double) step / steps));
            if (at.up() < high.applyAsDouble(at.across(), at.along())) {
                return true;
            }
        }
        return false;
    }

    @Test
    void whatIsHiddenIsFoundBesideAndAgainAsTheEyeGoesOn() {
        final List<Columns> land = land(ridge);
        final LandLidar lidar = new LandLidar(50_000, waiting::add);
        assertFalse(hidden(lidar.from(eye, land), low), "not found yet");
        waiting.remove().run();
        assertTrue(hidden(lidar.from(eye, land), low));
        assertTrue(waiting.isEmpty(), "nothing to find again where the eye stays");
        assertTrue(hidden(lidar.from(eye.plus(new Spot(2_000, 0, 0)), land), low), "a little way on");
        assertEquals(1, waiting.size());
        assertFalse(hidden(lidar.from(eye.plus(new Spot(9_000, 0, 0)), land), low), "too far on");
        assertTrue(hidden(lidar.from(eye, land), low), "and back");
    }

    @Test
    void landComeLowerHidesNoMoreThanItDoes() {
        final List<Columns> land = land(ridge);
        final LandLidar lidar = new LandLidar(50_000, waiting::add);
        lidar.from(eye, land);
        waiting.remove().run();
        assertTrue(hidden(lidar.from(eye, land), low));
        final int there = land.indexOf(land.stream().filter(piece -> piece.first() == 0 && piece.row() == (int) (200_000
                / Columns.WIDE)).findAny().orElseThrow());
        land.set(there, piece(PIECES / 2, PIECES / 2 + 2, ridge));
        assertTrue(hidden(lidar.from(eye, land), low), "drawn anew as high as it was");
        assertTrue(waiting.isEmpty());
        final Spot on = eye.plus(new Spot(1_500, 0, 0));
        lidar.from(on, land);
        land.set(there, piece(PIECES / 2, PIECES / 2 + 2, (x, z) -> 0));
        assertFalse(hidden(lidar.from(on, land), low), "the ridge gone there");
        waiting.remove().run();
        assertFalse(hidden(lidar.from(on, land), low), "nor by what was being found before it went");
        waiting.remove().run();
        assertFalse(hidden(lidar.from(on, land), low), "found again of the land as it is");
        assertTrue(hidden(lidar.from(on, land), new Bounds(new Spot(-150_000, 500, 300_000), 500)), "behind the rest");
    }
}
