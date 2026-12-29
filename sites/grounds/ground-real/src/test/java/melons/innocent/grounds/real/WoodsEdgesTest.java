package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How much of its trees is in a place's heights, by the step they take where its woods begin. */
class WoodsEdgesTest {

    private static final int WIDE = 60;
    private static final double APART = 31.25;
    private static final float TALL = 20;

    /** A wood on the east half of a land that rises so much for each point eastward, so much of its trees measured. */
    private WoodsEdges edges(final int deep, final double rises, final double share) {
        final float[] measured = new float[WIDE * deep];
        final float[] trees = new float[WIDE * deep];
        for (int point = 0; point < measured.length; point++) {
            final int column = point % WIDE;
            trees[point] = column > 30 ? TALL : 0;
            measured[point] = (float) (column * rises + share * trees[point]);
        }
        return new WoodsEdges(measured, trees, WIDE, APART);
    }

    @Test
    void theShareIsTheStepWhateverTheLandDoesOfItself() {
        assertEquals(0.4, edges(400, 0, 0.4).share().orElseThrow(), 1e-4);
        assertEquals(0.4, edges(400, 1, 0.4).share().orElseThrow(), 1e-4, "uphill into the wood");
        assertEquals(0.1, edges(400, -1, 0.1).share().orElseThrow(), 1e-4, "downhill");
        assertEquals(0, edges(400, 1, 0).share().orElseThrow(), 1e-4, "nothing of them is in it");
    }

    @Test
    void steepLandAndAFewEdgesSayNothing() {
        assertTrue(edges(400, 4, 0.4).share().isEmpty());
        assertTrue(edges(100, 0, 0.4).share().isEmpty());
    }
}
