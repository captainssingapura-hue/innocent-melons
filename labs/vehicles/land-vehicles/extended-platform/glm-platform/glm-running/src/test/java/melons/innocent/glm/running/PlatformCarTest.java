package melons.innocent.glm.running;

import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Driver;
import melons.innocent.extended.running.Lever;
import melons.innocent.extended.running.Moment;
import melons.innocent.extended.running.Works;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.powertrain.petrol.running.RangeAlone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The platform's cars driven by what they come with, and by any of the range's engines, each car the same for it. */
class PlatformCarTest {

    private static final double STEP = 1.0 / 120;

    private Moment idling(final Works works) {
        Moment now = works.parked();
        for (int k = 0; k < 2 / STEP; k++) {
            now = works.stepped(now, new Driver(true, 0, 0, Lever.N, 0, Axles.REAR), 0, STEP);
        }
        return now;
    }

    /** How long it takes to a hundred, flat out up a road rising {@code slope}, in seconds; a minute at most. */
    private double hundred(final PlatformCar car, final PowerUnit<?> unit, final double slope) {
        final Works works = new Works(car.vehicle(), unit.powertrain());
        Moment now = idling(works);
        double seconds = 0;
        while (now.hauled().kmh() < 100 && seconds < 60) {
            now = works.stepped(now, new Driver(true, 1, 0, Lever.D, 0, Axles.REAR), slope, STEP);
            seconds += STEP;
        }
        return seconds;
    }

    @Test
    void eachGoesAboutAsWellAsItsKind() {
        assertEquals(7.7, hundred(PlatformCar.LARGE_SUV, PlatformCar.LARGE_SUV.unit(), 0), 1);
        assertEquals(4.6, hundred(PlatformCar.RETRO_SALOON, PlatformCar.RETRO_SALOON.unit(), 0), 0.8);
    }

    @ParameterizedTest
    @EnumSource(RangeAlone.class)
    void eitherIsDrivenByAnyEngineSlowerUphill(final RangeAlone engine) {
        for (final PlatformCar car : PlatformCar.values()) {
            final PowerUnit<?> unit = new CarUnit<>(engine.runs()).unit();
            final double level = hundred(car, unit, 0);
            assertTrue(level > 3 && level < 10, car + " with " + unit.engine().title() + ": " + level);
            assertTrue(hundred(car, unit, 0.08) > level + 0.2, "and uphill");
        }
    }

    /** Where something else says how fast it goes, its engine turns as that has it. */
    @Test
    void itsEngineTurnsAsItIsSaidToGo() {
        final PlatformCar car = PlatformCar.LARGE_SUV;
        final Works works = new Works(car.vehicle(), car.unit().powertrain());
        Moment now = idling(works);
        for (int k = 0; k < 4 / STEP; k++) {
            now = works.stepped(now.at(25), new Driver(true, 0.4, 0, Lever.D, 0, Axles.REAR), 0, STEP);
        }
        assertEquals(25, now.hauled().speed(), 0.1);
        final int gear = now.hauled().box().gear();
        assertEquals(works.propeller(25) * works.through().box().gears().ladder().ratio(gear),
                now.hauled().stood().engine().revs(), 15, "in " + gear);
    }
}
