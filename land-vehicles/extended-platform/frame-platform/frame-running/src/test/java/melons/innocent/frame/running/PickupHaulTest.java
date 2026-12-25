package melons.innocent.frame.running;

import melons.innocent.extended.running.Gearboxes;
import melons.innocent.extended.running.HaulAsked;
import melons.innocent.extended.running.HaulStand;
import melons.innocent.extended.running.Hauled;
import melons.innocent.extended.running.Hauler;
import melons.innocent.frame.driveline.PickupEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The pickups' engines behind each gearbox that can take them, and the truck's behind the only one that can. */
class PickupHaulTest {

    private static final double STEP = 1.0 / 120;

    private double seconds(final Hauler hauler, final Gearboxes box, final boolean full) {
        final HaulStand stand = new HaulStand(hauler.motor(), Optional.empty(), box.gears(), hauler.shifting(),
                hauler.haul(box, full));
        Hauled now = new Hauled();
        for (int k = 0; k < 3 / STEP; k++) {
            now = stand.stepped(now, new HaulAsked(true, 0, 0, 1, 0), STEP);
        }
        double took = 0;
        while (now.kmh() < 100 && took < 60) {
            now = stand.stepped(now, new HaulAsked(true, 1, 0, 0, 0), STEP);
            took += STEP;
        }
        return took;
    }

    @ParameterizedTest
    @EnumSource
    void eachGoesThroughEveryOneThatFits(final PickupEngine engine) {
        final Hauler pickup = new PickupHaul(engine).hauler();
        for (final Gearboxes box : pickup.fitting()) {
            final double empty = seconds(pickup, box, false);
            final double laden = seconds(pickup, box, true);
            assertTrue(empty > 6.5 && empty < 10, box + " empty in " + empty);
            assertTrue(laden > empty + 1.5 && laden < 15, box + " laden in " + laden);
        }
    }

    @Test
    void whatFitsWhich() {
        final List<Gearboxes> light = List.of(Gearboxes.STRONG_DUAL_CLUTCH, Gearboxes.STRONG_EIGHT_SPEED,
                Gearboxes.TEN_SPEED, Gearboxes.MANUAL);
        assertEquals(light, new PickupHaul(PickupEngine.V6).hauler().fitting());
        assertEquals(light, new PickupHaul(PickupEngine.V8).hauler().fitting());
        assertEquals(List.of(Gearboxes.STRONG_DUAL_CLUTCH, Gearboxes.STRONG_EIGHT_SPEED, Gearboxes.HEAVY_TEN_SPEED,
                Gearboxes.MANUAL), new PickupHaul(PickupEngine.TRUCK_V8).hauler().fitting());
        assertEquals(List.of(Gearboxes.TRUCK_TWELVE_SPEED), new TruckHaul().hauler().fitting());
    }
}
