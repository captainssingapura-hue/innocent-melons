package melons.innocent.frame.running;

import melons.innocent.extended.running.Gears;
import melons.innocent.extended.running.Haul;
import melons.innocent.extended.running.HaulAsked;
import melons.innocent.extended.running.HaulStand;
import melons.innocent.extended.running.Hauled;
import melons.innocent.extended.running.Hauler;
import melons.innocent.powertrain.diesel.TruckBuilds;
import melons.innocent.powertrain.diesel.running.DieselAlone;
import melons.innocent.powertrain.diesel.running.DieselMotor;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The truck's diesel behind its twelve gears: laden and empty, on the level and uphill, as a truck goes. */
class TruckHaulTest {

    private static final double STEP = 1.0 / 120;
    private final DieselAlone six = new DieselAlone(new TruckBuilds().six(), new DieselMotor().motor());
    private final Hauler truck = new TruckHaul().hauler();
    private final Gears box = truck.own().gears();
    private final Haul laden = truck.haul(truck.own(), true);
    private final Haul empty = truck.haul(truck.own(), false);

    private Hauled run(final Haul haul, final Hauled from, final double throttle, final double slope,
                       final double seconds) {
        final HaulStand stand = new HaulStand(six.motor(), six.brake(), box, truck.shifting(), haul);
        Hauled now = from;
        for (int k = 0; k < seconds / STEP; k++) {
            now = stand.stepped(now, new HaulAsked(true, throttle, 0, 0, slope), STEP);
        }
        return now;
    }

    private double seconds(final Haul haul, final double kmh) {
        Hauled now = run(haul, new Hauled(), 0, 0, 4);
        double took = 0;
        while (now.kmh() < kmh && took < 200) {
            now = run(haul, now, 1, 0, STEP);
            took += STEP;
        }
        return took;
    }

    @Test
    void itGathersSpeedAsATruckDoes() {
        final double full = seconds(laden, 97);
        final double bare = seconds(empty, 97);
        System.out.println(String.format(Locale.ROOT, "to 97 km/h laden in %.0f s, empty in %.0f s", full, bare));
        assertTrue(full > 45 && full < 75, "laden in " + full);
        assertTrue(bare > 15 && bare < 35, "empty in " + bare);
    }

    /** At 100 km/h in its top gear, which goes straight through, its engine turns as slowly as was worked out. */
    @Test
    void itsTopGearIsForTheRoad() {
        assertEquals(12, box.ladder().top());
        assertEquals(1_290, laden.turned(100 / 3.6, box.ladder().ratio(12)), 5);
        final Hauled now = run(laden, run(laden, new Hauled(), 0, 0, 4), 1, 0, 90);
        assertEquals(12, now.box().gear());
    }

    @Test
    void itClimbsLadenInLowerGears() {
        final Hauled idling = run(laden, new Hauled(), 0, 0, 4);
        final Hauled six = run(laden, idling, 1, 0.06, 200);
        final Hauled ten = run(laden, idling, 1, 0.1, 200);
        System.out.println(String.format(Locale.ROOT, "up 6 in 100 at %.0f km/h in %d, up 10 at %.0f in %d", six.kmh(),
                six.box().gear(), ten.kmh(), ten.box().gear()));
        assertTrue(six.kmh() > 45 && six.kmh() < 60, six.kmh() + "");
        assertTrue(ten.kmh() > 27 && ten.kmh() < 38, ten.kmh() + "");
        assertTrue(ten.box().gear() < six.box().gear() && six.box().gear() < 12);
    }
}
