package melons.innocent.core.visibility;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * How high land is solid: each column as high as the lowest its surface goes in it, whichever way the pieces of the
 * surface lie across it; not solid where any of it is left uncovered; and an upright piece lowers nothing.
 */
class ColumnsTest {

    /** Two columns each way, the first of them from nothing. */
    private final Columns columns = new Columns(0, 0, 2 * Columns.WIDE);

    private void covered(final double... corners) {
        final List<Spot> all = new ArrayList<>();
        for (int at = 0; at < corners.length; at += 3) {
            all.add(new Spot(corners[at] * Columns.WIDE, corners[at + 1], corners[at + 2] * Columns.WIDE));
        }
        columns.covered(new Spot(0, 0, 0), all);
    }

    @Test
    void aColumnIsAsHighAsItsLowest() {
        // split aslant, neither piece's sides along a column's
        covered(0, 700, 0, 0, 700, 2, 0.25, 700, 2, 1.25, 700, 0);
        assertEquals(Float.NEGATIVE_INFINITY, columns.top(0, 0), "some of it not covered");
        covered(1.25, 900, 0, 0.25, 400, 2, 2, 900, 2, 2, 900, 0);
        assertEquals(400, columns.top(0, 0), 0.1);
        assertEquals(400, columns.top(1, 1), 0.1);
    }

    @Test
    void anUprightPieceLowersNothingAndAHoleIsNotSolid() {
        covered(0, 700, 0, 0, 700, 1, 2, 700, 1, 2, 700, 0);
        covered(0.5, 100, 0, 0.5, 100, 1, 0.5, 700, 1, 0.5, 700, 0);
        covered(0, 700, 1, 0, 700, 2, 1.8, 700, 2, 1.8, 700, 1);
        assertEquals(700, columns.top(0, 0), 0.1);
        assertEquals(700, columns.top(0, 1), 0.1);
        assertEquals(Float.NEGATIVE_INFINITY, columns.top(1, 1), "a fifth of it open");
    }

    @Test
    void aPieceThatEndsInAColumnAnswersForItsOwnShareOfIt() {
        final Columns part = new Columns(0, 0, 1.5 * Columns.WIDE);
        part.covered(new Spot(0, 100, 0), List.of(new Spot(0, 200, 0), new Spot(0, 200, 1.5 * Columns.WIDE), new Spot(
                1.5 * Columns.WIDE, 200, 1.5 * Columns.WIDE), new Spot(1.5 * Columns.WIDE, 200, 0)));
        assertEquals(300, part.top(1, 1), 0.1);
        assertEquals(0.25, part.share(1, 1), 1e-9);
    }
}
