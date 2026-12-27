package melons.innocent.extended.running;

import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A pickup's works run: its engine turning as fast as its wheels and its gears have it, once its converter is locked;
 * each gear taken in turn and none given up and taken again; and what the driver may not do not done.
 */
class WorksTest {

    private static final double STEP = 1.0 / 120;
    private final Works works = new Works(new Motor("V8", new Pulling(List.of(new Pulling.At(600, 330),
            new Pulling.At(1_500, 440), new Pulling.At(4_250, 556), new Pulling.At(6_000, 475))), 650, 6_500, 28, 0.008,
            0.3), new Converter(100, 1.9, 0.88, 250, 0.06), new Gearing(List.of(4.696, 2.985, 2.146, 1.769, 1.520,
            1.275, 1.0, 0.854, 0.689, 0.636), 4.866, 2.64, 3.55, 0.3, 0.9, 850), 0.39, 48, 24_000);
    private final Road road = new Road(2_230, 1.35, 260, 9_000);

    private Driver in(final Lever lever, final double throttle, final double brake) {
        return new Driver(true, throttle, brake, lever, 0, Axles.REAR);
    }

    private Going run(final Going from, final Driver driver, final double seconds) {
        Going going = from;
        for (int k = 0; k < seconds / STEP; k++) {
            going = works.stepped(going, driver, road, STEP);
        }
        return going;
    }

    private Going started() {
        return run(new Going(), in(Lever.P, 0, 0), 3);
    }

    @Test
    void itStartsAndIdlesAndStops() {
        final Going idling = started();
        assertTrue(idling.engine().fires());
        assertEquals(650, idling.engine().revs(), 20);
        assertEquals(0, run(idling, new Driver(), 4).engine().revs());
        assertFalse(run(new Going(), new Driver(true, 0, 0, Lever.D, 0, Axles.REAR), 3).engine().fires(),
                "not started in gear");
    }

    /** Through all it takes, flat out: locked, its engine turns as the wheels and the gear have it, to the turn. */
    @ParameterizedTest
    @ValueSource(doubles = {1, 0.6, 0.35})
    void itsEngineAndItsWheelsAsTheGearHasThem(final double throttle) {
        Going going = started();
        double before = 0;
        int locked = 0;
        for (int k = 0; k < 90 / STEP; k++) {
            going = works.stepped(going, in(Lever.D, throttle, 0), road, STEP);
            if (going.box().locked() && !going.box().changing()) {
                locked++;
                assertEquals(going.speed() / (2 * Math.PI * 0.39) * 60 * works.gearing().ratio(going.box().next())
                        * 3.55, going.engine().revs(), 1e-6);
            }
            assertTrue(going.engine().revs() < 6_700, "held by its limiter: " + going.engine().revs());
            assertTrue(going.speed() > before - 0.1, "gathering speed, or keeping it");
            before = going.speed();
        }
        assertTrue(locked > 80 / STEP, "locked most of the way: " + locked);
        assertTrue(going.box().gear() >= 6, "gear " + going.box().gear());
        assertTrue(going.kilowatts() < works.motor().pulling().pull(going.engine().revs())
                * going.engine().revs() * 2 * Math.PI / 60_000, "no more at its wheels than its engine makes");
    }

    /** Each gear taken once, one after another, whatever the pedal; then none changed. */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.15, 0.2, 0.25, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1})
    void eachGearOnceAndNoneGivenUpAgain(final double throttle) {
        Going going = started();
        int gear = 1;
        for (int k = 0; k < 240 / STEP; k++) {
            going = works.stepped(going, in(Lever.D, throttle, 0), road, STEP);
            final int now = going.box().next();
            assertTrue(now == gear || now == gear + 1, "from " + gear + " to " + now + " after " + k * STEP + " s");
            gear = now;
        }
        assertTrue(gear > 3, "gear " + gear);
    }

    @Test
    void aGearOrMoreDownForThePedalPutDownAndDownToFirstForTheBrake() {
        final Going steady = run(started(), in(Lever.D, 0.2, 0), 120);
        final int gear = steady.box().gear();
        final Going kicked = run(steady, in(Lever.D, 1, 0), 2);
        assertTrue(kicked.box().gear() <= gear - 2, gear + " to " + kicked.box().gear());
        assertTrue(kicked.engine().revs() > steady.engine().revs() + 1_000);
        final Going stopped = run(steady, in(Lever.D, 0, 0.4), 15);
        assertEquals(0, stopped.speed());
        assertEquals(1, stopped.box().gear());
        assertTrue(stopped.engine().fires(), "its converter slips, so it does not stall");
        final Going creeping = run(stopped, in(Lever.D, 0, 0), 20);
        assertEquals(6, creeping.kmh(), 2, "and creeps, let go");
    }

    @Test
    void heldOnTheBrakeItTurnsTheConverterAndPushesHarderThanGeared() {
        final Going held = run(started(), in(Lever.D, 1, 1), 4);
        assertEquals(0, held.speed());
        assertEquals(2_250, held.engine().revs(), 200);
        assertEquals(1.9, works.converter().passed(2_000, 0).given() / works.converter().passed(2_000, 0).taken(),
                1e-9);
        assertEquals(1, works.converter().passed(2_000, 1_900).given() / works.converter().passed(2_000, 1_900)
                .taken(), 1e-9);
    }

    @Test
    void backwardAndInLow() {
        final Going back = run(started(), in(Lever.R, 0.2, 0), 5);
        assertTrue(back.kmh() < -5, "back: " + back.kmh());
        assertTrue(back.engine().revs() > 650);
        final Driver low = new Driver(true, 0.3, 0, Lever.M, 0, Axles.LOW);
        final Going slow = run(started(), low, 20);
        assertEquals(1, slow.box().gear());
        assertEquals(works.turbine(slow.speed(), 4.696, Axles.REAR) * 2.64, slow.engine().revs(), 40);
    }

    @Test
    void inManualAsItIsToldUnlessItWouldBreakSomething() {
        final Going first = run(started(), in(Lever.M, 0.5, 0), 5);
        assertEquals(1, first.box().gear());
        final Going second = run(works.stepped(first, new Driver(true, 0.5, 0, Lever.M, 1, Axles.REAR), road, STEP),
                in(Lever.M, 0.5, 0), 3);
        assertEquals(2, second.box().gear());
        final Going fast = run(started(), in(Lever.D, 1, 0), 20);
        Going down = run(fast, in(Lever.M, 1, 0), 0.1);
        for (int k = 0; k < 8; k++) {
            down = run(works.stepped(down, new Driver(true, 1, 0, Lever.M, -1, Axles.REAR), road, STEP),
                    in(Lever.M, 1, 0), 0.5);
        }
        assertTrue(down.box().gear() > 1, "first refused at " + down.kmh());
        assertTrue(down.engine().revs() < 6_700);
        assertEquals(Lever.D, run(fast, in(Lever.R, 0, 0), 0.5).box().lever(), "no reverse at speed");
        assertEquals(Lever.D, run(fast, in(Lever.P, 0, 0), 0.5).box().lever(), "nor park");
        assertEquals(Axles.REAR, run(fast, new Driver(true, 0, 0, Lever.D, 0, Axles.LOW), 0.5).box().axles());
        assertEquals(Axles.BOTH, run(fast, new Driver(true, 0, 0, Lever.D, 0, Axles.BOTH), 0.5).box().axles());
    }

    /** Its wheels off the ground, it moves no more than them: up to speed at once, and no harder worked. */
    @Test
    void lightWithNothingUnderIt() {
        Going going = started();
        for (int k = 0; k < 6 / STEP; k++) {
            going = works.stepped(going, in(Lever.D, 0.3, 0), new Road(40, 0, 30, 9_000), STEP);
        }
        assertTrue(going.speed() > 25, "in 6 s: " + going.speed());
    }

    @Test
    void figuresThatAreNoneRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Pulling(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Gearing(List.of(1.0, 2.0), 3, 2, 3, 0.3, 0.9, 850));
        assertThrows(IllegalArgumentException.class, () -> new Driver(true, 1.2, 0, Lever.D, 0, Axles.REAR));
    }
}
