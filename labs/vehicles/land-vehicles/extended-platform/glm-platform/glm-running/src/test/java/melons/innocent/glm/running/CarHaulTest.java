package melons.innocent.glm.running;

import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Vehicle;
import melons.innocent.powertrain.gearing.Gearboxes;
import melons.innocent.powertrain.gearing.HaulAsked;
import melons.innocent.powertrain.gearing.HaulStand;
import melons.innocent.powertrain.gearing.Hauled;
import melons.innocent.powertrain.gearing.Powertrain;
import melons.innocent.powertrain.petrol.running.RangeAlone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The cars' engines behind each gearbox that can take them. */
class CarHaulTest {

    private static final double STEP = 1.0 / 120;
    private static final Vehicle CAR = new CarHaul().hauler().empty();

    private Hauled run(final Powertrain through, final double brake, final Hauled from, final double throttle,
                       final double seconds) {
        final HaulStand stand = through.ahead(CAR.behind(through.box(), Axles.REAR, brake, 0));
        Hauled now = from;
        for (int k = 0; k < seconds / STEP; k++) {
            now = stand.stepped(now, new HaulAsked(true, throttle, 0), STEP);
        }
        return now;
    }

    @ParameterizedTest
    @EnumSource(RangeAlone.class)
    void eachGoesThroughEveryOneThatFits(final RangeAlone engine) {
        final Powertrain car = new CarUnit<>(engine.runs()).unit().powertrain();
        assertTrue(car.fitting().contains(car.box()));
        assertEquals(4, car.fitting().size(), "one of each kind");
        for (final Gearboxes box : car.fitting()) {
            final Powertrain through = car.with(box);
            final Hauled idling = run(through, 1, new Hauled(), 0, 3);
            final Hauled quick = run(through, 0, idling, 1, 7);
            assertTrue(quick.kmh() > 100 && quick.kmh() < 150, box + " after seven seconds at " + quick.kmh());
            final Hauled easy = run(through, 0, idling, 0.2, 60);
            assertTrue(easy.stood().engine().revs() < 3_000 && easy.box().locked(), box + " driven gently: " + easy);
        }
    }

    /** The light ones are for the light engines; none is for the motorcycle's, which has its own in its crankcase. */
    @Test
    void whatFitsWhich() {
        assertEquals(List.of(Gearboxes.DUAL_CLUTCH, Gearboxes.EIGHT_SPEED, Gearboxes.TEN_SPEED, Gearboxes.MANUAL),
                new CarUnit<>(RangeAlone.FOUR.runs()).unit().powertrain().fitting());
        assertEquals(List.of(Gearboxes.STRONG_DUAL_CLUTCH, Gearboxes.STRONG_EIGHT_SPEED, Gearboxes.TEN_SPEED,
                Gearboxes.MANUAL), new CarUnit<>(RangeAlone.EIGHT.runs()).unit().powertrain().fitting());
        for (final Gearboxes box : Gearboxes.values()) {
            assertTrue(!box.fits(new MotorcycleAlone().runs().motor()), box.title());
        }
    }
}
