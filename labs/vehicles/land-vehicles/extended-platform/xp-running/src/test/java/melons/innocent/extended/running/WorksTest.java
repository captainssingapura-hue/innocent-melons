package melons.innocent.extended.running;

import melons.innocent.powertrain.gearing.Gearboxes;
import melons.innocent.powertrain.gearing.Powertrain;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A vehicle with a transfer case and an automatic behind a strong engine: its engine turning as fast as its wheels
 * and its gears have it, once its converter is locked; each gear taken in turn and none given up and taken again; and
 * what the driver may not do not done.
 */
class WorksTest {

    private static final double STEP = 1.0 / 120;
    private static final double AXLES = 3.55;
    private static final double LOW = 2.64;
    private final Road road = new Road(2_230, 1.35, 260, 9_000);
    private final Works works = new Works(new Vehicle(OptionalDouble.of(AXLES), LOW, 0.39, road, 24_000, 0.9, 48),
            new Powertrain(new Motor("V8", new Pulling(List.of(new Pulling.At(600, 330), new Pulling.At(1_500, 440),
            new Pulling.At(4_250, 556), new Pulling.At(6_000, 475))), 650, 6_500, 28, 0.008, 0.3), Optional.empty(),
            Gearboxes.TEN_SPEED));

    private Driver in(final Lever lever, final double throttle, final double brake) {
        return new Driver(true, throttle, brake, lever, 0, Axles.REAR);
    }

    private Moment run(final Moment from, final Driver driver, final double seconds) {
        Moment now = from;
        for (int k = 0; k < seconds / STEP; k++) {
            now = works.stepped(now, driver, road, STEP);
        }
        return now;
    }

    /** How fast its engine turns at {@code speed} in {@code gear}, {@code low} times more behind that. */
    private double turned(final double speed, final int gear, final double low) {
        return works.wheels(speed) * AXLES * low * works.through().box().gears().ladder().ratio(gear);
    }

    private Moment started() {
        return run(new Moment(), in(Lever.P, 0, 0), 3);
    }

    @Test
    void itStartsAndIdlesAndStops() {
        final Moment idling = started();
        assertTrue(idling.going().engine().fires());
        assertEquals(650, idling.going().engine().revs(), 20);
        assertEquals(0, run(idling, new Driver(), 4).going().engine().revs());
        assertFalse(run(new Moment(), new Driver(true, 0, 0, Lever.D, 0, Axles.REAR), 3).going().engine().fires(),
                "not started in gear");
    }

    /** Through all it takes, flat out: locked, its engine turns as the wheels and the gear have it, to the turn. */
    @ParameterizedTest
    @ValueSource(doubles = {1, 0.6, 0.35})
    void itsEngineAndItsWheelsAsTheGearHasThem(final double throttle) {
        Moment now = started();
        double before = 0;
        int locked = 0;
        for (int k = 0; k < 90 / STEP; k++) {
            now = works.stepped(now, in(Lever.D, throttle, 0), road, STEP);
            if (now.going().box().locked() && !now.going().box().changing()) {
                locked++;
                assertEquals(turned(now.going().speed(), now.going().box().next(), 1), now.going().engine().revs(),
                        1e-6);
            }
            assertTrue(now.going().engine().revs() < 6_700, "held by its limiter: " + now.going().engine().revs());
            assertTrue(now.going().speed() > before - 0.1, "gathering speed, or keeping it");
            before = now.going().speed();
        }
        assertTrue(locked > 80 / STEP, "locked most of the way: " + locked);
        assertTrue(now.going().box().gear() >= 6, "gear " + now.going().box().gear());
        assertTrue(now.going().kilowatts() < works.through().motor().pulling().pull(now.going().engine().revs())
                * now.going().engine().revs() * 2 * Math.PI / 60_000, "no more at its wheels than its engine makes");
    }

    /**
     * Each gear taken once and none given up again, whatever the pedal: one after another with the pedal well down,
     * some passed over with a light foot.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.15, 0.2, 0.25, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1})
    void eachGearOnceAndNoneGivenUpAgain(final double throttle) {
        Moment now = started();
        int gear = 1;
        for (int k = 0; k < 240 / STEP; k++) {
            now = works.stepped(now, in(Lever.D, throttle, 0), road, STEP);
            final int to = now.going().box().next();
            assertTrue(to >= gear && to <= gear + (throttle < 0.5 ? 3 : 1),
                    "from " + gear + " to " + to + " after " + k * STEP + " s");
            gear = to;
        }
        assertTrue(gear > 3, "gear " + gear);
    }

    @Test
    void aGearOrMoreDownForThePedalPutDownAndDownToFirstForTheBrake() {
        final Moment steady = run(started(), in(Lever.D, 0.2, 0), 120);
        final int gear = steady.going().box().gear();
        final Moment kicked = run(steady, in(Lever.D, 1, 0), 2);
        assertTrue(kicked.going().box().gear() <= gear - 2, gear + " to " + kicked.going().box().gear());
        assertTrue(kicked.going().engine().revs() > steady.going().engine().revs() + 1_000);
        final Moment stopped = run(steady, in(Lever.D, 0, 0.4), 15);
        assertEquals(0, stopped.going().speed());
        assertEquals(1, stopped.going().box().gear());
        assertTrue(stopped.going().engine().fires(), "its converter slips, so it does not stall");
        final Moment creeping = run(stopped, in(Lever.D, 0, 0), 20);
        assertEquals(6, creeping.going().kmh(), 2, "and creeps, let go");
    }

    /** Up to speed with a heavy foot, then held there with a light one: it goes on up, its engine turning slowly. */
    @Test
    void eachHigherGearTakenOnceItsSpeedIsOnlyKept() {
        Moment now = run(started(), in(Lever.D, 0.6, 0), 12);
        final double set = now.going().speed();
        final double revs = now.going().engine().revs();
        for (int k = 0; k < 40 / STEP; k++) {
            now = works.stepped(now, in(Lever.D, Math.clamp(0.1 + 0.1 * (set - now.going().speed()), 0, 1), 0), road,
                    STEP);
        }
        assertEquals(set, now.going().speed(), 3);
        assertTrue(now.going().box().gear() >= 8, "gear " + now.going().box().gear());
        assertTrue(now.going().engine().revs() < 0.7 * revs, revs + " to " + now.going().engine().revs());
    }

    @Test
    void heldOnTheBrakeItTurnsTheConverter() {
        final Moment held = run(started(), in(Lever.D, 1, 1), 4);
        assertEquals(0, held.going().speed());
        assertEquals(2_250, held.going().engine().revs(), 200);
    }

    @Test
    void backwardAndInLow() {
        final Moment back = run(started(), in(Lever.R, 0.2, 0), 5);
        assertTrue(back.going().kmh() < -5, "back: " + back.going().kmh());
        assertTrue(back.going().engine().revs() > 650);
        final Driver low = new Driver(true, 0.3, 0, Lever.M, 0, Axles.LOW);
        final Moment slow = run(started(), low, 20);
        assertEquals(1, slow.going().box().gear());
        assertEquals(turned(slow.going().speed(), 1, LOW), slow.going().engine().revs(), 40);
    }

    @Test
    void inManualAsItIsToldUnlessItWouldBreakSomething() {
        final Moment first = run(started(), in(Lever.M, 0.5, 0), 5);
        assertEquals(1, first.going().box().gear());
        final Moment second = run(works.stepped(first, new Driver(true, 0.5, 0, Lever.M, 1, Axles.REAR), road, STEP),
                in(Lever.M, 0.5, 0), 3);
        assertEquals(2, second.going().box().gear());
        final Moment fast = run(started(), in(Lever.D, 1, 0), 20);
        Moment down = run(fast, in(Lever.M, 1, 0), 0.1);
        for (int k = 0; k < 8; k++) {
            down = run(works.stepped(down, new Driver(true, 1, 0, Lever.M, -1, Axles.REAR), road, STEP),
                    in(Lever.M, 1, 0), 0.5);
        }
        assertTrue(down.going().box().gear() > 1, "first refused at " + down.going().kmh());
        assertTrue(down.going().engine().revs() < 6_700);
        assertEquals(Lever.D, run(fast, in(Lever.R, 0, 0), 0.5).going().box().lever(), "no reverse at speed");
        assertEquals(Lever.D, run(fast, in(Lever.P, 0, 0), 0.5).going().box().lever(), "nor park");
        assertEquals(Axles.REAR, run(fast, new Driver(true, 0, 0, Lever.D, 0, Axles.LOW), 0.5).going().box().axles());
        assertEquals(Axles.BOTH, run(fast, new Driver(true, 0, 0, Lever.D, 0, Axles.BOTH), 0.5).going().box().axles());
    }

    /** Its wheels off the ground, it moves no more than them: up to speed at once, and no harder worked. */
    @Test
    void lightWithNothingUnderIt() {
        Moment now = started();
        for (int k = 0; k < 6 / STEP; k++) {
            now = works.stepped(now, in(Lever.D, 0.3, 0), new Road(40, 0, 30, 9_000), STEP);
        }
        assertTrue(now.going().speed() > 25, "in 6 s: " + now.going().speed());
    }

    @Test
    void figuresThatAreNoneRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Pulling(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(OptionalDouble.of(3), 0.5, 0.39, road, 24_000,
                0.9, 48));
        assertThrows(IllegalArgumentException.class, () -> new Works(works.vehicle(), works.through().with(
                Gearboxes.EIGHT_SPEED)), "too weak for it");
        assertThrows(IllegalArgumentException.class, () -> new Driver(true, 1.2, 0, Lever.D, 0, Axles.REAR));
    }
}
