package melons.innocent.core.onboard;

import java.util.List;

import melons.innocent.core.flying.Controls;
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
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Carried;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aeroplane flown by its autopilot, which has only its controls. */
class AutopilotTest {

    private static final int RATE = 120;
    private final Flying engine = new Flying();
    private Trims trims = new Trims();

    private Flight held(final Flight from, final Held held, final double seconds) {
        final Figures of = new Figures(from.craft());
        final Autopilot autopilot = new Autopilot(of);
        final Hands hands = new Hands(of);
        Flight now = from;
        for (int k = 0; k < Math.round(seconds * RATE); k++) {
            final Readings reads = new Readings(now);
            final Hands.Does does = hands.done(autopilot.wanted(held, reads), reads, trims, 1.0 / RATE);
            trims = does.trims();
            now = engine.simulated(now, new Tick(k, RATE), List.of(does.controls())).state();
        }
        return now;
    }

    /** It in the air, nothing round it, so fast. */
    private Flight begun(final double fast) {
        final Craft craft = new FromSheet(new Small().sheet()).craft();
        final Round nothing = new Solids(new Scene(), List.of(), List.of(), of -> new Hold(1, 1, 1, 0, 0, 0));
        return new Flight(craft, new Spot(0, 0, 0), new Turn(), 9.81, nothing).set(new Moves(new Spot(0, 1_000, 0).plus(
                craft.middle()), new Turn(), new Spot(0, 0, fast), new Spot(0, 0, 0)), new
                        Supply.Full(((Carried.OnWings) new Small() .sheet().carried()).fed()).supply(), 9.81,
                                nothing).with(new Controls(0, 0, 0, 0.5, 0, 0));
    }

    private void holds(final Held held, final Flight now) {
        final Readings reads = new Readings(now);
        assertEquals(held.high(), reads.high(), 3, "its height");
        assertEquals(held.speed(), reads.speed(), 1, "its speed");
        assertEquals(0, held.off(reads.heading()), Math.toRadians(1.5), "its heading");
        assertEquals(0, reads.bank(), Math.toRadians(2), "level");
    }

    @Test
    void itHoldsItsHeadingHeightAndSpeed() {
        final Held held = new Held(0, 1_000, 55);
        final Flight now = held(begun(50), held, 30);
        holds(held, now);
        holds(held, held(now, held, 30));
    }

    @Test
    void setOtherwiseItComesToThatTheShortWayRound() {
        final Held held = new Held(Math.toRadians(-60), 1_080, 48);
        final Flight turning = held(begun(55), held, 5);
        assertTrue(new Readings(turning).bank() < -0.2, "leaning to the left");
        holds(held, held(turning, held, 45));
    }

    @Test
    void climbingWithAllItsPowerItIsNeverTooSlowToFly() {
        final Held held = new Held(0, 3_000, 40);
        Flight now = begun(40);
        for (int k = 0; k < 6; k++) {
            now = held(now, held, 5);
            final Readings reads = new Readings(now);
            assertTrue(reads.speed() > 34, () -> "as slow as " + reads.speed());
        }
        assertTrue(new Readings(now).climbs() > 4);
    }

    @Test
    void askedToGoSlowlyItPutsItsFlapsDown() {
        final Held held = new Held(0, 1_000, 34);
        final Flight now = held(begun(45), held, 40);
        holds(held, now);
        assertTrue(now.controls().flaps() > 0.5);
    }
}
