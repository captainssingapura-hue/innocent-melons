package melons.innocent.core.vehicles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** How a wing bends up as it bears. */
class BendsTest {

    private final Bends bends = new Bends(3, 0.4, 8);

    /** Its lengths followed out, each turned up beyond the one before: how high its tip comes. */
    private double tip(final double bears) {
        final List<Double> turns = bends.turns(30, bears);
        double leans = 0;
        double up = 0;
        for (final double turn : turns) {
            leans += turn;
            up += 30 * 0.6 / 8 * Math.sin(leans);
        }
        return up;
    }

    @Test
    void itsTipComesUpByWhatItIsSaidToAndByMoreTheMoreItBears() {
        assertEquals(3, tip(1), 0.1);
        assertTrue(tip(2) > 5 && tip(2) < 6, () -> "it is no longer for that: " + tip(2));
        assertEquals(0, tip(0), 0);
        assertEquals(-1.5, tip(-0.5), 0.1);
    }

    @Test
    void whatIsNearerThanWhereItBeginsIsOnNoneOfItsLengths() {
        assertEquals(-1, bends.on(0.39));
        assertEquals(0, bends.on(bends.starts(0)));
        assertEquals(3, bends.on(bends.starts(3)));
        assertEquals(7, bends.on(1));
    }
}
