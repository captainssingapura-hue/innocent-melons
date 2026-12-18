package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A surface between its points is the very triangles it is drawn as. */
class SurfaceTest {

    @Test
    void betweenFourPointsItLiesOnTheTwoTrianglesAPatchIsDrawnAsAndNotOnACurveBetweenThem() {
        // one patch 30 m each way, twisted: three corners level and the fourth 20 m up
        final Surface surface = new Lined(new Bounds(new Spot(0, 0, 0), new Spot(3_000, 0, 3_000)), 3_000,
                (x, z) -> x > 1_500 && z > 1_500 ? 2_000 : 0).surface();
        // drawn: the triangle of the first, the one beside and the one opposite; and of the first, opposite, beyond
        assertEquals(0, surface.high(1_500, 0), 1e-9);
        assertEquals(1_000, surface.high(1_500, 1_500), 1e-9, "half way along the line that parts the two");
        assertEquals(1_000, surface.high(3_000, 1_500), 1e-9, "half way up the edge to the high corner");
        assertEquals(500, surface.high(2_250, 750), 1e-9, "the middle of the first triangle's long side's half");
        assertEquals(500, surface.high(750, 2_250), 1e-9);
        // a curve through the four corners would be a quarter of the height at the middle: 5 m under what is drawn
        assertEquals(500, surface.high(1_500, 1_500) - 0.25 * 2_000, 1e-9);
    }
}
