package melons.innocent.glm.testdrive;

import melons.innocent.glm.running.CarUnit;
import melons.innocent.glm.running.PlatformCar;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.powertrain.petrol.running.RangeAlone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The engine as the car is test driven, with no speakers: turned by the car through its gears, whichever it is. */
class EngineHeardTest {

    private static final int STEPS = 120;

    private void driven(final EngineHeard engine, final double from, final double to, final double pedal,
                        final int seconds) {
        for (int k = 0; k < seconds * STEPS; k++) {
            engine.driven(100 * (from + (to - from) * k / (seconds * STEPS)), pedal);
        }
    }

    @ParameterizedTest
    @EnumSource(RangeAlone.class)
    void anyOfTheRangeGoesUpItsGearsAndNeverPastItsLimit(final RangeAlone which) {
        final PowerUnit<?> unit = new CarUnit<>(which.runs()).unit();
        try (EngineHeard engine = new EngineHeard(PlatformCar.LARGE_SUV.vehicle(), Optional.of(unit), true)) {
            driven(engine, 0, 0, 0, 3);
            assertEquals(unit.engine().motor().idle(), engine.rpm(), 20, "idling at a stop");
            assertEquals("N", engine.gear());
            int last = 1;
            for (int metres = 0; metres < 50; metres += 2) {
                driven(engine, metres, metres + 2, 1, 1);
                final int gear = Integer.parseInt(engine.gear());
                assertTrue(gear >= last, "never down while speeding up, at " + metres);
                assertTrue(engine.rpm() < unit.engine().motor().limit() * 1.05, engine.rpm() + " at " + metres);
                last = gear;
            }
            // flat out, those that turn fastest are still in third at 180 km/h
            assertTrue(last >= 3, "up through its gears: " + last);
        }
    }

    @Test
    void itGoesBackInReverseAndStandsOutOfGear() {
        final PlatformCar car = PlatformCar.RETRO_SALOON;
        try (EngineHeard engine = new EngineHeard(car.vehicle(), Optional.of(car.unit()), true)) {
            driven(engine, 0, 0, 0, 3);
            driven(engine, 0, -4, -1, 3);
            assertEquals("R", engine.gear());
            driven(engine, -4, 0, 1, 1);
            driven(engine, 0, 6, 1, 2);
            assertEquals("1", engine.gear());
            driven(engine, 0, 0, 0, 2);
            assertEquals("N", engine.gear());
        }
    }
}
