package melons.innocent.core.onboard;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.flying.Controls;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Flying;
import melons.innocent.core.flying.FromSheet;
import melons.innocent.core.flying.Turbines;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Airspeeds;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Turbine;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Wing;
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

    /** A small aeroplane of 2,400 kilograms, its wing over it, its propeller ahead. */
    private Sheet sheet() {
        final Section wing = new Section(6.1, Math.toRadians(-4), Math.toRadians(18.5), 0.0085, -0.06);
        final Section plain = new Section(5.7, 0, Math.toRadians(16), 0.009, 0);
        final double quarter = Math.toRadians(25);
        final Turbine fed = new Turbine(1, 507_000, 410_000, 480);
        return new Sheet(new Weight(2_400, 1.72, 2_800, 1.75, List.of(new Lump("engine", 230, new Spot(0, 1.6, 2.8)),
                new Lump("left wing", 310, new Spot(-3, 2.4, 0)), new Lump("right wing", 310, new Spot(3, 2.4, 0)))),
                new Carried.OnWings(List.of(new Wing(new Spot(0, 2.42, 0.1), new Spot(7.93, 2.56, 0.1), 1.9, 1.9, Math
                        .toRadians(2), wing, true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.1, 0.56, 0.28, Math
                                .toRadians(38), 0), new Hinge(Hinge.By.ROLL, 0.58, 0.97, 0.25, quarter, quarter))),
                        new Wing(new Spot(0, 1.95, -5.95), new Spot(2.55, 1.95, -5.95), 1.3, 1.3, 0, plain, true, true,
                                List.of(new Hinge(Hinge.By.PITCH, 0, 1, 0.42, quarter, quarter))),
                        new Wing(new Spot(0, 1.7, -5.7), new Spot(0, 3.55, -6), 1.9, 1, 0, plain, false, true, List.of(
                                new Hinge(Hinge.By.YAW, 0, 1, 0.45, quarter, quarter)))), List.of(new Feathered(new Fan(
                                        new Spot(0, 1.62, 3.72), new Spot(0, 0, 1), 1.28, 3, 0.66, 0, -1, 75, 11,
                                        4_000), 0.7, 209)), new Airspeeds(28.5, 24.8, 38, 58, 77), new Flown(77, 1, 1,
                                                5.5, 6, 0.3, 0.26, 0.49), fed), Optional.of(new Power(fed.limit(), 0,
                                                        1.35, 0)), List.of(new Block(Block.Sort.CABIN, "cabin", 1.3,
                                                                0.9, 2.4, -2.3, 3.6), new Block(Block.Sort.BODY,
                                                                        "hind body", 0.9, 1.1, 2.2, -6.6, -2.3)));
    }

    /** It in the air, nothing round it, so fast. */
    private Flight begun(final double fast) {
        final Craft craft = new FromSheet(sheet()).craft();
        final Round nothing = new Solids(new Scene(), List.of(), List.of(), of -> new Hold(1, 1, 1, 0, 0, 0));
        return new Flight(craft, new Spot(0, 0, 0), new Turn(), 9.81, nothing).set(new Moves(new Spot(0, 1_000, 0).plus(
                craft.middle()), new Turn(), new Spot(0, 0, fast), new Spot(0, 0, 0)), new Turbines(((Carried.OnWings)
                        sheet().carried()).fed()), 9.81, nothing).with(new Controls(0, 0, 0, 0.5, 0, 0));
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
