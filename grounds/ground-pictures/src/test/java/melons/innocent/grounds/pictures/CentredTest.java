package melons.innocent.grounds.pictures;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A roughly drawn line put in the middle of its strip of open ground. */
class CentredTest {

    /** A strip 40 m wide running north, its middle 200 m east, with a shadow 5 m long right across it half way. */
    private Open strip() {
        final boolean[] open = new boolean[160 * 160];
        for (int row = 0; row < 160; row++) {
            for (int column = 72; column < 88; column++) {
                open[row * 160 + column] = row != 80 && row != 81;
            }
        }
        return new Open(0, 0, 2.5, 160, 160, open);
    }

    @Test
    void aLineDrawnToOneSideOfAStripIsPutInItsMiddleAndGivenItsWidth() {
        final List<Centred.Across> found = new Centred(strip()).of(new double[] {212, 190, 212}, new double[] {20,
                200, 380});
        assertTrue(found.size() > 30);
        for (final Centred.Across one : found.subList(3, found.size() - 3)) {
            assertEquals(200, one.east(), 4, "its middle");
            assertEquals(40, one.wide(), 6, "its width");
            assertTrue(one.ended());
        }
    }

    @Test
    void aLineWithNoOpenGroundNearItIsLeftWhereItIsWithNoWidth() {
        final List<Centred.Across> found = new Centred(strip()).of(new double[] {40, 40}, new double[] {20, 380});
        assertTrue(found.stream().allMatch(one -> one.wide() == 0 && Math.abs(one.east() - 40) < 1e-9));
    }

    @Test
    void whereTheGroundOpensOutBeyondReachTheStripHasNotEnded() {
        final boolean[] open = new boolean[160 * 160];
        java.util.Arrays.fill(open, true);
        final List<Centred.Across> found = new Centred(new Open(0, 0, 2.5, 160, 160, open)).of(new double[] {200,
                200}, new double[] {100, 300});
        assertFalse(found.get(5).ended());
    }
}
