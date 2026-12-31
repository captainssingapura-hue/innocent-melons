package melons.innocent.core.wing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What the air does to a wing seen cut across, at any angle. */
class FoilTest {

    private final Foil foil = new Foil(6, Math.toRadians(-3), Math.toRadians(18), 0.009, -0.05);
    /** A wing eight times as long as it is deep. */
    private static final double ENDS = 1 / (Math.PI * 8);

    private Foil.Does at(final double degrees, final double turned) {
        return foil.at(Math.toRadians(degrees), turned, ENDS, 0);
    }

    @Test
    void itLiftsMoreTheSteeperTheAirComesTillItStallsAndThenLess() {
        assertEquals(0, at(-3, 0).lift(), 0.01);
        assertTrue(at(5, 0).lift() > at(0, 0).lift() + 0.35);
        assertTrue(at(26, 0).lift() < at(15, 0).lift(), "stalled, it lifts less");
        assertTrue(at(26, 0).drag() > 2 * at(15, 0).drag(), "and is held back far more");
    }

    @Test
    void whatIsHingedToItTurnedDownMakesItLiftMoreAtTheMostAndTurnsItsNoseDown() {
        double most = 0;
        double more = 0;
        for (int degrees = 0; degrees < 40; degrees++) {
            most = Math.max(most, at(degrees, 0).lift());
            more = Math.max(more, at(degrees, 0.3).lift());
        }
        assertTrue(most > 1.4 && most < 1.8, "at the most " + most);
        assertTrue(more > most + 0.4, "and " + more);
        assertTrue(at(4, 0.3).pitch() < at(4, 0).pitch());
    }

    @Test
    void flatToTheAirItIsHeldBackAndLiftsNothingWhicheverWayItFalls() {
        assertEquals(0, at(90, 0).lift(), 0.02);
        assertTrue(at(90, 0).drag() > 1.5);
        assertEquals(at(60, 0).drag(), at(-60, 0).drag(), 0.02);
        assertTrue(at(178, 0).drag() < 0.1, "going backwards it is thin again");
    }

    @Test
    void itIsSaidToStallWhereItLiftsNoMore() {
        final Foil foil = new Foil(6.1, Math.toRadians(-4), Math.toRadians(18.5), 0.0085, -0.06);
        double most = 0;
        double at = 0;
        for (double off = 0; off < 0.6; off += 0.005) {
            final double lift = foil.at(off, 0, 0.05, 0).lift();
            at = lift > most ? off : at;
            most = Math.max(most, lift);
        }
        final double nears = foil.nears(at, 0, 0.05, 0);
        assertTrue(nears > 0.75 && nears < 1.1, () -> "at its most it is as near as " + nears);
        assertTrue(foil.nears(0.05, 0, 0.05, 0) < 0.5);
    }

    @Test
    void withItsSlatsOutItStallsLater() {
        final Foil slatted = new Foil(6, Math.toRadians(-3), Math.toRadians(16), 0.009, 0, 0.8, Math.toRadians(10));
        final double steep = Math.toRadians(24);
        assertTrue(slatted.at(steep, 0, ENDS, 0).still() < 0.3, "stalled");
        assertTrue(slatted.at(steep, 0, ENDS, 1).still() > 0.8, "not stalled");
    }

    @Test
    void nearlyAsFastAsSoundItIsHeldBackSharplyMoreAndSoonerTheMoreItLifts() {
        final Foil fast = new Foil(6, 0, Math.toRadians(16), 0.007, 0, 0.8, 0);
        assertEquals(0, fast.broken(0.55, 0.5));
        assertTrue(fast.broken(0.74, 0.5) < 0.004);
        assertTrue(fast.broken(0.86, 0.5) > 0.006);
        assertTrue(fast.broken(0.78, 0.8) > fast.broken(0.78, 0.2));
    }
}
