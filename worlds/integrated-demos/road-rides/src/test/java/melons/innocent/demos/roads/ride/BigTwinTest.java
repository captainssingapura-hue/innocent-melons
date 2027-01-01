package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Jets;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Phase;
import melons.innocent.core.onboard.Readings;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The largest airliner with two engines, whose legs have six wheels each. */
class BigTwinTest extends AirlinerFlights {

    BigTwinTest() {
        super("777");
    }

    @Test
    void itCruisesAsFastAsKnown() {
        final Flight now = flown(going(248, HIGH), new Moved(), List.of(), 40);
        assertEquals(0.84, new Readings(now).mach(), 0.01);
        assertEquals(SEA, now.nought().up(), 8);
    }

    /** At 513,400 lb and 30,000 feet, as heavy as when it was measured: 7.8 t an hour are published. */
    @Test
    void itBurnsAboutAsMuchFuelAsIsPublished() {
        final Weight weight = sheet.weight();
        final Sheet lighter = new Sheet(new Weight(232_900, weight.high(), weight.laden(), weight.ladenHigh(), weight
                .lumps()), sheet.carried(), sheet.power(), sheet.blocks());
        final Flight now = flown(going(lighter, 254, 9_144), new Moved(), List.of(), 40);
        assertEquals(0.839, new Readings(now).mach(), 0.01);
        assertEquals(7_800, ((Jets) now.supply()).burnt() * 3_600, 800);
    }

    /** As heavy as it may be, off within the 3,050 m that is published. */
    @Test
    void itFliesAWholeFlightByItselfAsHeavyAsItMayBe() {
        final Flight up = until(ready(sheet.laden()), now -> !new Readings(now).rolling() && now.nought().along() > 200,
                90);
        assertTrue(new Readings(up).at().along() < 3_050, () -> "off at " + up.nought());
        final Flight low = until(up, now -> phase() == Phase.FLARES, 900);
        final double sinks = new Readings(until(low, now -> new Readings(now).under().far() < 0.3, 40)).climbs();
        assertTrue(sinks > -1.5 && sinks < 0, "at " + sinks);
        stood(until(low, now -> phase() == Phase.STANDS, 90), 2_300);
    }

    /** So much pull so far out on one side, all of it: it goes straight on, no wing low by much. */
    @Test
    void oneEngineAtFullPowerItIsHeldStraight() {
        final Moved up = new Moved(1, 0, 0, 0);
        final Flight before = flown(going(100, 0), up, List.of(), 20);
        final double heading = new Readings(before).heading();
        final double[] off = {0, 0};
        Flight now = before;
        for (int k = 0; k < 30; k++) {
            now = flown(now, up, List.of(0), 1);
            off[0] = Math.max(off[0], Math.abs(new Readings(now).heading() - heading));
            off[1] = Math.max(off[1], Math.abs(new Readings(now).bank()));
        }
        assertTrue(pulls(now) > 250, "on " + pulls(now));
        assertTrue(Math.toDegrees(off[0]) < 5, "turned by " + Math.toDegrees(off[0]));
        assertTrue(Math.toDegrees(off[1]) < 10, "leaning by " + Math.toDegrees(off[1]));
        assertTrue(new Readings(now).climbs() > 2, "climbs " + new Readings(now).climbs());
    }

    @Test
    void anEngineFailingAsItLiftsOffItKeepsStraightAndClimbsOnAndComesBack() {
        final Flight up = until(ready(sheet.laden()), now -> !new Readings(now).rolling() && now.nought().along() > 200,
                90);
        failed = List.of(0);
        final double[] aside = {0};
        final Flight on = until(up, now -> {
            aside[0] = Math.max(aside[0], Math.abs(now.nought().across()));
            return phase() == Phase.GOES;
        }, 240);
        assertEquals(Phase.GOES, phase());
        assertTrue(aside[0] < 10, () -> "aside by " + aside[0]);
        stood(until(on, now -> phase() == Phase.STANDS, 1_200), 2_300);
    }

    @Test
    void allSixWheelsOfALegAreFoldedAwayWithIt() {
        final Flight up = flown(going(130, 0), new Moved(), List.of(), 15);
        final Leg leg = up.craft().legs().getFirst().leg();
        final double hinge = 100 * (leg.folds().orElseThrow().hinge().up() - leg.at().up());
        for (final String called : List.of("left wheels", "left 2 wheels", "left 3 wheels")) {
            assertEquals(hinge, up(called, up), 25, called);
        }
    }
}
