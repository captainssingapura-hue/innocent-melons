package melons.innocent.core.onboard;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is looked at ahead, and for where to come down. */
class LookoutTest {

    /** Rising to the right by a third from nought on, trees up to thirty metres along. */
    private final Lookout sees = new Lookout() {

        @Override
        public double tops(final Spot at) {
            return Math.max(0, at.across() / 3);
        }

        @Override
        public boolean clear(final Spot at) {
            return at.along() > 30;
        }
    };

    @Test
    void itComesDownOnLevelGroundWithNothingOnIt() {
        final Clearing found = new Clearing(new Spot(40, 0, 0)).looked(sees, 8, 10_000);
        assertTrue(found.found());
        assertTrue(found.at().across() < 0 && found.at().along() > 40, () -> "at " + found.at());
        assertTrue(found.at().minus(found.about()).length() < 85, () -> "no further than it need be: " + found.at());
    }

    @Test
    void whereThereIsNoneItGoesOnLooking() {
        assertFalse(new Clearing(new Spot(500, 0, 0)).looked(sees, 8, 200).found());
    }

    @Test
    void theHighestIsKeptInMindTillAllHasBeenLookedAtAgain() {
        Sweep sweep = new Sweep().looked(70);
        for (int k = 1; k < 2 * Sweep.MANY; k++) {
            assertEquals(70, sweep.high());
            sweep = sweep.looked(10);
        }
        assertEquals(10, sweep.high());
    }
}
