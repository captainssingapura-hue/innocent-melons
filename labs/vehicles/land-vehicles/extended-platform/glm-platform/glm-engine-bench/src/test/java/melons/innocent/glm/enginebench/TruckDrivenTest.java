package melons.innocent.glm.enginebench;

import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Works;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.running.PickupAlone;
import melons.innocent.frame.running.PickupHaul;
import melons.innocent.frame.spec.FrameSize;
import melons.innocent.glm.drive.Driver;
import melons.innocent.powertrain.gearing.Gearboxes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The truck driven by the bench's keys. */
class TruckDrivenTest {

    private static final double FRAME = 1.0 / 60;
    private static final double WHEEL = 0.39;

    private final TruckDriven truck = new TruckDriven(new Works(new PickupHaul(FrameSize.HEAVY).hauler().empty(),
            new PickupAlone(PickupEngine.TRUCK_V8).unit().powertrain()),
            new Road(3_040, 1.7, 360, 13_000));

    @Test
    void idlesThenPullsAwayThroughItsGearsByItself() {
        assertEquals(truck.idle(), truck.rpm(), 30);
        assertEquals(0, truck.kmh(), 1e-9);
        run(new Driver(1), 10);
        assertTrue(truck.kmh() > 90, "under way: " + truck.kmh());
        assertEquals("4", truck.gear());
        assertTrue(truck.firing() > 0.9 && truck.load() > 0.5, "heard working");
    }

    /** Its converter locked, its engine turns as its wheels, its axles and its gear have it. */
    @Test
    void itsCruiseControlHoldsItsSpeedInAHighGear() {
        run(new Driver(0.6), 12);
        truck.step(new Driver(0, 0, false, false, false, true, false, false), FRAME);
        final double set = truck.cruise();
        run(new Driver(), 40);
        assertEquals(set, truck.kmh(), 3);
        final int gear = Integer.parseInt(truck.gear());
        assertTrue(gear >= 8, "in a high gear: " + gear);
        final double all = Gearboxes.HEAVY_TEN_SPEED.gears().ladder().ratio(gear) * 3.73;
        assertEquals(truck.kmh() / 3.6 / WHEEL * all * 60 / (2 * Math.PI), truck.rpm(), 5);
        truck.step(new Driver(0, 0.5, false, false, false, false, false, false), FRAME);
        assertTrue(truck.cruise() < 0, "let go at the brake");
    }

    @Test
    void manualIntoNeutralRevvingFreeAndBack() {
        truck.step(new Driver(0, 0, false, false, true, false, false, false), FRAME);
        assertTrue(!truck.automatic());
        truck.step(new Driver(0, 1, false, true, false, false, false, false), FRAME);
        assertEquals("N", truck.gear());
        run(new Driver(1), 2);
        assertTrue(truck.rpm() > 5_000, "revving free: " + truck.rpm());
        assertEquals(0, truck.kmh(), 0.5);
        run(new Driver(), 3);
        truck.step(new Driver(0, 0, true, false, false, false, false, false), FRAME);
        assertEquals("1", truck.gear());
        run(new Driver(0.4), 4);
        assertEquals("1", truck.gear(), "until it is told");
        truck.step(new Driver(0.3, 0, true, false, false, false, false, false), FRAME);
        run(new Driver(0.3), 1);
        assertEquals("2", truck.gear());
    }

    private void run(final Driver driver, final double seconds) {
        for (int k = 0; k < seconds / FRAME; k++) {
            truck.step(driver, FRAME);
        }
    }
}
