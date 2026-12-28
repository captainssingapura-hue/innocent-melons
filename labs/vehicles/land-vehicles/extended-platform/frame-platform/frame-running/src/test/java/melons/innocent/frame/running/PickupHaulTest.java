package melons.innocent.frame.running;

import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Hauler;
import melons.innocent.extended.running.Vehicle;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.powertrain.gearing.Gearboxes;
import melons.innocent.powertrain.gearing.HaulAsked;
import melons.innocent.powertrain.gearing.HaulStand;
import melons.innocent.powertrain.gearing.Hauled;
import melons.innocent.powertrain.gearing.Powertrain;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The pickups' engines behind each gearbox that can take them, and the truck's behind the only one that can. */
class PickupHaulTest {

    private static final double STEP = 1.0 / 120;

    private double seconds(final Vehicle vehicle, final Powertrain through) {
        final HaulStand held = through.ahead(vehicle.behind(through.box(), Axles.REAR, 1, 0));
        final HaulStand stand = through.ahead(vehicle.behind(through.box(), Axles.REAR, 0, 0));
        Hauled now = new Hauled();
        for (int k = 0; k < 3 / STEP; k++) {
            now = held.stepped(now, new HaulAsked(true, 0, 0), STEP);
        }
        double took = 0;
        while (now.kmh() < 100 && took < 60) {
            now = stand.stepped(now, new HaulAsked(true, 1, 0), STEP);
            took += STEP;
        }
        return took;
    }

    @ParameterizedTest
    @EnumSource
    void eachGoesThroughEveryOneThatFits(final PickupEngine engine) {
        final Hauler pickup = new PickupHaul(engine.size()).hauler();
        final Powertrain own = new PickupAlone(engine).unit().powertrain();
        for (final Gearboxes box : own.fitting()) {
            final double empty = seconds(pickup.empty(), own.with(box));
            final double laden = seconds(pickup.laden(), own.with(box));
            assertTrue(empty > 6.5 && empty < 10, box + " empty in " + empty);
            assertTrue(laden > empty + 1.5 && laden < 15, box + " laden in " + laden);
        }
    }

    @Test
    void whatFitsWhich() {
        final List<Gearboxes> light = List.of(Gearboxes.STRONG_DUAL_CLUTCH, Gearboxes.STRONG_EIGHT_SPEED,
                Gearboxes.TEN_SPEED, Gearboxes.MANUAL);
        assertEquals(light, new PickupAlone(PickupEngine.V6).unit().powertrain().fitting());
        assertEquals(light, new PickupAlone(PickupEngine.V8).unit().powertrain().fitting());
        assertEquals(List.of(Gearboxes.STRONG_DUAL_CLUTCH, Gearboxes.STRONG_EIGHT_SPEED, Gearboxes.HEAVY_TEN_SPEED,
                Gearboxes.MANUAL), new PickupAlone(PickupEngine.TRUCK_V8).unit().powertrain().fitting());
        assertEquals(List.of(Gearboxes.TRUCK_TWELVE_SPEED), new TruckUnit().unit().powertrain().fitting());
    }
}
