package melons.innocent.glm.running;

import melons.innocent.extended.running.Gearboxes;
import melons.innocent.extended.running.HaulAsked;
import melons.innocent.extended.running.HaulStand;
import melons.innocent.extended.running.Hauled;
import melons.innocent.extended.running.Hauler;
import melons.innocent.powertrain.petrol.running.RangeAlone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The cars' engines behind each gearbox that can take them. */
class CarHaulTest {

    private static final double STEP = 1.0 / 120;

    private Hauled run(final HaulStand stand, final Hauled from, final HaulAsked asked, final double seconds) {
        Hauled now = from;
        for (int k = 0; k < seconds / STEP; k++) {
            now = stand.stepped(now, asked, STEP);
        }
        return now;
    }

    @ParameterizedTest
    @EnumSource(RangeAlone.class)
    void eachGoesThroughEveryOneThatFits(final RangeAlone engine) {
        final Hauler car = new CarHaul(engine.runs().motor()).hauler();
        assertTrue(car.fitting().contains(car.own()));
        assertEquals(4, car.fitting().size(), "one of each kind");
        for (final Gearboxes box : car.fitting()) {
            final HaulStand stand = new HaulStand(car.motor(), Optional.empty(), box.gears(), car.shifting(),
                    car.haul(box, false));
            final Hauled idling = run(stand, new Hauled(), new HaulAsked(true, 0, 0, 1, 0), 3);
            final Hauled quick = run(stand, idling, new HaulAsked(true, 1, 0, 0, 0), 7);
            assertTrue(quick.kmh() > 100 && quick.kmh() < 150, box + " after seven seconds at " + quick.kmh());
            final Hauled easy = run(stand, idling, new HaulAsked(true, 0.2, 0, 0, 0), 60);
            assertTrue(easy.stood().engine().revs() < 3_000 && easy.box().locked(), box + " driven gently: " + easy);
        }
    }

    /** The light ones are for the light engines; none is for the motorcycle's, which has its own in its crankcase. */
    @Test
    void whatFitsWhich() {
        assertEquals(List.of(Gearboxes.DUAL_CLUTCH, Gearboxes.EIGHT_SPEED, Gearboxes.TEN_SPEED, Gearboxes.MANUAL),
                new CarHaul(RangeAlone.FOUR.runs().motor()).hauler().fitting());
        assertEquals(List.of(Gearboxes.STRONG_DUAL_CLUTCH, Gearboxes.STRONG_EIGHT_SPEED, Gearboxes.TEN_SPEED,
                Gearboxes.MANUAL), new CarHaul(RangeAlone.EIGHT.runs().motor()).hauler().fitting());
        for (final Gearboxes box : Gearboxes.values()) {
            assertTrue(!box.fits(new MotorcycleAlone().runs().motor()), box.title());
        }
    }
}
