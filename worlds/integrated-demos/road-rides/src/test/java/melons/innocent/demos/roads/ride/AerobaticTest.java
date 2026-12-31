package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.air.Air;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Flying;
import melons.innocent.core.flying.FromSheet;
import melons.innocent.core.flying.Supply;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Onboard;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aeroplane made to be flown any way up, flown by a stick, high over everything. */
class AerobaticTest {

    private static final int RATE = 120;
    private static final double HIGH = 1_000;
    private Onboard onboard;
    private double top = HIGH;

    /** Going straight on, level, so fast. */
    private Flight goes(final double fast) {
        final Sheet sheet = ((Aircraft) new CarAsked().offRoad("aerobatic")).sheet();
        final Craft craft = new FromSheet(sheet).craft();
        final Round round = new Solids(new Scene(), new Spot(0, 0, 0), 1, "land"::equals, of -> new Hold(1, 0.1, 0.8,
                0.1, 0.012, 0));
        final Flight now = new Flight(craft, new Spot(0, 0, 0), new Turn(), 9.81, round).set(new Moves(new Spot(0, HIGH,
                0), new Turn(), new Spot(0, 0, fast), new Spot(0, 0, 0)), new Supply.Full(((Carried.OnWings) sheet
                        .carried()).fed()).supply(), 9.81, round).in(round, new Air());
        onboard = new Onboard(now);
        return flown(now, By.ITSELF, new Moved(), 6);
    }

    private Flight flown(final Flight from, final By by, final Moved moved, final double seconds) {
        Flight now = from;
        for (int k = 0; k < seconds * RATE; k++) {
            onboard = onboard.stepped(by, moved, new melons.innocent.core.onboard.Readings(now), 1.0 / RATE);
            now = new Flying().simulated(now, new Tick(k, RATE), List.of(onboard.controls())).state();
            top = Math.max(top, now.moves().at().up());
        }
        return now;
    }

    @Test
    void itRollsAllTheWayRoundInASecondOrSo() {
        Flight now = goes(80);
        boolean under = false;
        double seconds = 0;
        for (; seconds < 3 && !(under && now.over().up() > 0.95); seconds += 0.05) {
            now = flown(now, By.EASED, new Moved(0, 1, 0, 0), 0.05);
            under |= now.over().up() < -0.95;
        }
        assertTrue(under && seconds < 1.5, "round in " + seconds);
        assertEquals(HIGH, now.moves().at().up(), 25);
    }

    @Test
    void pulledRoundItLoops() {
        Flight now = goes(80);
        top = HIGH;
        boolean under = false;
        double seconds = 0;
        for (; seconds < 30 && !(under && now.ahead().along() > 0.9); seconds += 0.1) {
            now = flown(now, By.EASED, new Moved(0.6, 0, 0, 1), 0.1);
            under |= now.over().up() < -0.95;
        }
        assertTrue(under && seconds < 25 && top > HIGH + 80, "round in " + seconds + ", at the top " + top);
        assertEquals(0, new melons.innocent.core.onboard.Readings(now).bank(), 0.3);
    }

    @Test
    void letGoUpsideDownItStaysSoAndGivenBackItRightsItself() {
        Flight now = goes(80);
        while (now.over().up() > -0.95) {
            now = flown(now, By.EASED, new Moved(0, 1, 0, 0), 0.02);
        }
        now = flown(now, By.EASED, new Moved(), 1);
        final double over = now.over().up();
        now = flown(now, By.EASED, new Moved(), 3);
        assertTrue(over < -0.6, "over " + over);
        assertEquals(over, now.over().up(), 0.08);
        onboard = onboard.given(new melons.innocent.core.onboard.Readings(now));
        now = flown(now, By.ITSELF, new Moved(), 15);
        final double high = now.moves().at().up();
        assertTrue(now.over().up() > 0.95 && high > HIGH - 250, "over " + now.over() + " at " + high);
        assertTrue(now.moves().goes().up() > -1, "no longer going down: " + now.moves().goes());
    }
}
