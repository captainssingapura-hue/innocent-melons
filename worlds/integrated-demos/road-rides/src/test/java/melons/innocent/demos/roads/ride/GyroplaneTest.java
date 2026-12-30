package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Flying;
import melons.innocent.core.flying.FromSheet;
import melons.innocent.core.flying.Supply;
import melons.innocent.core.flying.Switched;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Onboard;
import melons.innocent.core.onboard.Readings;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A gyroplane by hand, on level ground: held up by a rotor that only the air turns. */
class GyroplaneTest {

    private static final int RATE = 120;
    private static final Moved FULL = new Moved(0, 0, 0, 1);
    private static final Moved UP = new Moved(1, 0, 0, 1);
    private static final Moved DOWN = new Moved(-1, 0, 0, -1);
    private Onboard onboard;
    private double fell;

    private Flight standing() {
        final Sheet sheet = ((Aircraft) new CarAsked().offRoad("gyroplane")).sheet();
        final Craft craft = new FromSheet(sheet).craft();
        final Scene level = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -1e3, -1e6), new
                Spot(1e6, 0, 1e6))), new Frame()).scene();
        final Round round = new Solids(level, new Spot(0, 0, 0), 9_000, "land"::equals, of -> new Hold(1, 0.1, 0.8, 0.1,
                0.012, 0));
        final Craft.Standing stands = craft.standing();
        final Flight now = new Flight(craft, new Spot(0, 0, 0), new Turn(), 9.81, round).set(new Moves(new Spot(0,
                stands.high(), 0), stands.turned()), new Supply.Full(((Carried.OnWings) sheet.carried()).fed())
                        .supply(), 9.81, round);
        onboard = new Onboard(now);
        return now;
    }

    private Flight flown(final Flight from, final Moved moved, final boolean runs, final double seconds) {
        Flight now = from;
        for (int k = 0; k < seconds * RATE; k++) {
            fell = off(now) ? -now.moves().goes().up() : fell;
            onboard = onboard.stepped(By.HELPED, moved, new Readings(now), 1.0 / RATE);
            now = new Flying().simulated(now, new Tick(k, RATE), List.of(new Switched(runs, List.of()), onboard
                    .controls())).state();
        }
        return now;
    }

    private boolean off(final Flight now) {
        return now.rolls().stream().noneMatch(wheel -> wheel.in() > 0);
    }

    private Flight high() {
        return flown(flown(standing(), FULL, true, 8), UP, true, 20);
    }

    @Test
    void itsRotorIsTurnedBeforeItIsLetRollAndItIsSoonOffTheGround() {
        Flight now = flown(standing(), FULL, true, 1);
        assertTrue(!now.ready() && now.moves().at().along() < 0.5, "let roll too soon");
        while (!off(now) && now.moves().at().along() < 400) {
            now = flown(now, UP, true, 0.1);
        }
        assertTrue(now.ready() && now.moves().at().along() < 260, "off after " + now.moves().at().along());
        final Flight on = flown(now, UP, true, 15);
        final double climbs = (on.nought().up() - now.nought().up()) / 15;
        assertTrue(climbs > 1.5 && climbs < 8, "climbing at " + climbs);
    }


    @Test
    void letGoItFliesOnLevelAndTurnsWithoutFalling() {
        final Flight level = flown(high(), new Moved(), true, 5);
        final Flight on = flown(level, new Moved(), true, 15);
        assertEquals(level.nought().up(), on.nought().up(), 5);
        final Flight turns = flown(on, new Moved(0, 1, 0, 0), true, 8);
        final Readings now = new Readings(turns);
        assertTrue(Math.toDegrees(now.bank()) > 20 && Math.toDegrees(now.bank()) < 45, () -> "leaning " + now.bank());
        assertTrue(now.high() > on.nought().up() - 12, () -> "down at " + now.high());
    }

    @Test
    void withNoEngineItsRotorGoesOnTurningAndItIsLetDownAndStops() {
        final Flight now = flown(high(), DOWN, false, 60);
        assertTrue(fell > 0 && fell < 4, "down at " + fell);
        assertTrue(!off(now) && now.over().up() > 0.99, () -> "over " + now.over());
        assertEquals(0, now.moves().goes().length(), 0.1);
    }
}
