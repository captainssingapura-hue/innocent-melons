package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shapes a boundary may have, with no card: whole near the eye, nothing past the band, and never a step between; a
 * circle that counts height, a square that does not, and a sector that turning changes; and no square of land is said to
 * be plain where any of it is not.
 */
class BoundaryTest {

    private static final Vec3 NONE = new Vec3(0, 0, 0);
    private static final Vec3 NORTH = new Vec3(0, 0, 1);
    private static final Vec3 EAST = new Vec3(1, 0, 0);

    private final Band band = new Band(40, 60, true);

    private ToDoubleFunction<Vec3> worked(final Boundary boundary, final Band of, final Vec3 ahead) {
        return boundary.worked(of.told(ahead, NONE));
    }

    @Test
    void acrossTheBandTheShareGoesFromOneToNothingEvenlyOrEasedAtBothEnds() {
        final ToDoubleFunction<Vec3> even = worked(new Round(), new Band(40, 60, false), NORTH);
        final ToDoubleFunction<Vec3> eased = worked(new Round(), band, NORTH);
        for (final ToDoubleFunction<Vec3> one : List.of(even, eased)) {
            assertEquals(1, one.applyAsDouble(new Vec3(0, 0, 4_000)), 1e-12);
            assertEquals(0.5, one.applyAsDouble(new Vec3(0, 0, 7_000)), 1e-12);
            assertEquals(0, one.applyAsDouble(new Vec3(0, 0, 10_000)), 1e-12);
            assertEquals(0, one.applyAsDouble(new Vec3(0, 0, 90_000)), 0);
        }
        assertEquals(0.9, even.applyAsDouble(new Vec3(0, 0, 4_600)), 1e-12);
        assertEquals(0.972, eased.applyAsDouble(new Vec3(0, 0, 4_600)), 1e-12, "it sets off gently");
        assertEquals(1, worked(new Round(), new Band(), NORTH).applyAsDouble(new Vec3(5e6, 0, 0)), 0, "a band beyond"
                + " everything has nothing plain in it");
    }

    @Test
    void theCircleCountsHeightTheSquareDoesNotAndTheSectorGoesByWhichWayTheEyeLooks() {
        final Vec3 below = new Vec3(0, -10_000, 1_000);
        assertEquals(0, worked(new Round(), band, NORTH).applyAsDouble(below), 0);
        assertEquals(1, worked(new Square(), band, NORTH).applyAsDouble(below), 0);
        final Vec3 corner = new Vec3(3_900, 0, -3_900);
        assertEquals(1, worked(new Square(), band, NORTH).applyAsDouble(corner), 0);
        assertTrue(worked(new Round(), band, NORTH).applyAsDouble(corner) < 1);
        final Vec3 there = new Vec3(0, -170, 3_000);
        assertEquals(1, worked(new Ahead(), band, NORTH).applyAsDouble(there), 0);
        assertEquals(0, worked(new Ahead(), band, EAST).applyAsDouble(there), 0, "turned away, it is another land");
        assertEquals(worked(new Round(), band, NORTH).applyAsDouble(there), worked(new Round(), band, EAST)
                .applyAsDouble(there), 0, "and by the circle the same one");
    }

    @Test
    void byASpotThatIsNotTheEyeTheShareIsWhatItWouldBeSeenFromThere() {
        final Vec3 moved = new Vec3(500, 20, -900);
        final Vec3 from = new Vec3(3_000, -150, 5_500);
        assertEquals(worked(new Round(), band, NORTH).applyAsDouble(from.plus(moved)), new Round().worked(band.told(
                NORTH, moved)).applyAsDouble(from.plus(moved)), 0);
        assertEquals(moved, band.told(NORTH, moved).moved(), "which the card adds, and Java is told as it is");
    }

    @Test
    void noBoxOfLandIsTakenForPlainWhereAnyOfItIsNot() {
        final Random chance = new Random(7);
        for (final Boundary boundary : new Boundaries().all()) {
            int left = 0;
            for (int tried = 0; tried < 4_000; tried++) {
                final Vec3 eye = new Vec3(chance.nextDouble(-20_000, 20_000), chance.nextDouble(0, 6_000), chance
                        .nextDouble(-20_000, 20_000));
                final double turned = chance.nextDouble(2 * Math.PI);
                final Vec3 ahead = new Vec3(Math.sin(turned), 0, Math.cos(turned));
                final Bounds box = new Bounds(new Spot(0, 0, 0), new Spot(3_125, 900, 3_125));
                if (!boundary.reaches(box, eye, ahead, band)) {
                    left++;
                    final ToDoubleFunction<Vec3> share = worked(boundary, band, ahead);
                    for (int spot = 0; spot < 20; spot++) {
                        final Vec3 at = new Vec3(chance.nextDouble(3_125), chance.nextDouble(900), chance.nextDouble(
                                3_125));
                        assertEquals(0, share.applyAsDouble(at.minus(eye)), 0, boundary.name() + " from " + eye);
                    }
                }
            }
            assertTrue(left > 1_000, boundary.name() + " leaves a good many plain: " + left);
        }
    }

    @Test
    void aBoundaryIsFoundByItsNameAndTheFirstIsTheCircle() {
        assertEquals(new Round(), new Boundaries().all().getFirst());
        assertEquals(new Square(), new Boundaries().named(" Square "));
        assertThrows(IllegalArgumentException.class, () -> new Boundaries().named("heart"));
    }
}
