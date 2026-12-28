package melons.innocent.extended.running;

import melons.innocent.powertrain.gearing.Gearboxes;
import melons.innocent.powertrain.gearing.Powertrain;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.powertrain.running.Starter;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A truck with a lever: started, driven off, let roll out of gear, taken into gear again, stopped and backed. */
class LeverTest {

    private static final double STEP = 1.0 / 120;
    private static final double BACK = 20.9;
    private static final Road ROAD = new Road(9_000, 5.5, 540, 60_000);

    private final Motor motor = new Motor("a diesel", new Pulling(List.of(new Pulling.At(600, 1_400),
            new Pulling.At(975, 2_508), new Pulling.At(1_430, 2_508), new Pulling.At(2_100, 1_150))), 600, 2_100, 110,
            0.07, 4, new Starter(380, 200, 150));
    private final Works truck = new Works(new Vehicle(OptionalDouble.of(2.41), 0.4955, ROAD, 45_000, 0.93),
            new Powertrain(motor, Optional.of(new Retarder(new Pulling(List.of(new Pulling.At(900, 600),
            new Pulling.At(2_100, 1_800))), 900)), Gearboxes.TRUCK_TWELVE_SPEED));

    private Moment run(final Moment from, final Lever lever, final double throttle, final double brake,
                       final double braking, final double seconds) {
        Moment now = from;
        for (int k = 0; k < seconds / STEP; k++) {
            now = truck.stepped(now, new Driver(true, throttle, brake, lever, 0, Axles.REAR, braking), ROAD, STEP);
        }
        return now;
    }

    @Test
    void startedParkedDrivenAndRollingOutOfGear() {
        final Moment idling = run(truck.parked(), Lever.P, 0, 0, 0, 3);
        assertEquals(600, idling.going().engine().revs(), 20);
        assertEquals("P", idling.going().box().shown());
        assertEquals(0, run(idling, Lever.P, 1, 0, 0, 2).going().speed(), "it stays");
        final Moment driven = run(idling, Lever.D, 0.8, 0, 0, 25);
        final Going going = driven.going();
        assertTrue(going.kmh() > 50, going.toString());
        assertTrue(going.box().gear() > 5, going.toString());
        final Moment rolling = run(driven, Lever.N, 0, 0, 0, 5);
        assertEquals("N", rolling.going().box().shown());
        assertEquals(600, rolling.going().engine().revs(), 20);
        assertTrue(rolling.going().kmh() > 0.9 * going.kmh(), "it rolls on: " + rolling.going());
        assertEquals("N", run(rolling, Lever.R, 0, 0, 0, 1).going().box().shown(), "not back while it rolls");
        final Going again = run(rolling, Lever.D, 0.3, 0, 0, 3).going();
        assertTrue(again.box().gear() > 5 && again.box().locked(), "into a gear for its speed: " + again);
        assertTrue(again.engine().revs() < 2_100, again.toString());
    }

    @Test
    void backwardFromAStop() {
        final Moment idling = run(truck.parked(), Lever.N, 0, 0, 0, 3);
        final Going back = run(idling, Lever.R, 0.3, 0, 0, 8).going();
        assertEquals("R", back.box().shown());
        assertTrue(back.kmh() < -3 && back.kmh() > -12, back.toString());
        assertTrue(back.pushes() > -60_000 && truck.wheels(back.speed()) < 0);
        assertEquals(back.engine().revs(), -truck.propeller(back.speed()) * BACK, 5, "through its gear for that");
        final Moment stopped = run(run(idling, Lever.R, 0.3, 0, 0, 8), Lever.R, 0, 1, 0, 3);
        assertEquals(0, stopped.going().speed());
        assertTrue(run(stopped, Lever.D, 0.5, 0, 0, 8).going().kmh() > 5, "and ahead again");
    }

    /** Its engine's own brake holds it back; told a gear, it stays there, and goes one up as it is asked. */
    @Test
    void heldBackAndToldItsGears() {
        final Moment driven = run(run(truck.parked(), Lever.N, 0, 0, 0, 3), Lever.D, 1, 0, 0, 30);
        final Moment coasting = run(driven, Lever.D, 0, 0, 0, 8);
        final Moment held = run(driven, Lever.D, 0, 0, 1, 8);
        assertTrue(held.going().speed() < coasting.going().speed() - 2, held.going() + " against " + coasting.going());
        assertEquals(1, held.braking(), 1e-9);
        final Moment slower = run(run(truck.parked(), Lever.N, 0, 0, 0, 3), Lever.D, 0.6, 0, 0, 14);
        final Moment manual = run(slower, Lever.M, 0.2, 0, 0, 2);
        final int gear = manual.going().box().gear();
        final Moment asked = truck.stepped(manual, new Driver(true, 0.2, 0, Lever.M, -1, Axles.REAR), ROAD, STEP);
        assertEquals(gear - 1, run(asked, Lever.M, 0.2, 0, 0, 3).going().box().gear());
        assertFalse(asked.going().engine().revs() > 2_200);
    }
}
