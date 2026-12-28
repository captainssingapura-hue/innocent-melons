package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;
import melons.innocent.extended.running.Works;
import melons.innocent.glm.running.CarUnit;
import melons.innocent.glm.running.PlatformCar;
import melons.innocent.powertrain.petrol.running.RangeAlone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * A car's works behind the driving engines' contract, moved along a slope as simply as can be: it stands where nothing
 * is asked, reckons the hill it is on, and does not change up and down over and over on one.
 */
class PoweredTest {

    private static final double STEP = 1.0 / Ridable.RATE;
    private static final double FALLS = 9.81;

    /** Moved for so long, told {@code told}, on a road rising {@code slope}; the gears it was in. */
    private final class Moved {

        private Drive drive;
        private double speed;
        private final List<String> gears = new ArrayList<>();

        Moved(final Drive drive) {
            this.drive = drive;
        }

        Moved on(final Told told, final double slope, final double seconds) {
            for (int k = 0; k < Math.round(seconds / STEP); k++) {
                final Pulled pulled = drive.pulled(speed, told, STEP);
                drive = pulled.drive();
                speed = Math.max(0, speed + (pulled.pull() - 9 * told.brake() - FALLS * slope
                        / Math.sqrt(1 + slope * slope)) * STEP);
                if (gears.isEmpty() || !gears.getLast().equals(drive.gear())) {
                    gears.add(drive.gear());
                }
            }
            return this;
        }
    }

    private Moved car(final boolean saloon) {
        final PlatformCar car = saloon ? PlatformCar.RETRO_SALOON : PlatformCar.LARGE_SUV;
        return new Moved(new Powered(new Works(car.vehicle(), car.unit().powertrain())));
    }

    @Test
    void itStandsWhereNothingIsAskedItsEngineIdling() {
        for (final boolean saloon : List.of(false, true)) {
            final Moved car = car(saloon).on(new Told(), 0, 3);
            assertEquals(0, car.speed);
            assertEquals(800, car.drive.rpm(), 20);
            car.on(new Told(0.6, 0, 0), 0, 6).on(new Told(0, 0.5, 0), 0, 8).on(new Told(), 0, 2);
            assertEquals(0, car.speed, "stopped again");
            assertEquals("N", car.drive.gear());
        }
    }

    @Test
    void itReckonsTheHillItIsOn() {
        for (final double slope : new double[] {0.08, 0, -0.06}) {
            final Moved car = car(true).on(new Told(0.6, 0, 0), slope, 8);
            assertEquals(slope, ((Powered) car.drive).climbing().slope(), 0.01);
            car.on(new Told(0, 0.3, 0), slope, 1);
            assertEquals(slope, ((Powered) car.drive).climbing().slope(), 0.02, "not taking its brakes for a hill");
        }
    }

    /** Up through its gears to one it can hold, and no more changing after that. */
    @Test
    void itDoesNotHuntOnAClimb() {
        for (final boolean saloon : List.of(false, true)) {
            for (double slope = 0; slope < 0.16; slope += 0.03) {
                for (final double pedal : new double[] {0.3, 0.5, 0.8, 1}) {
                    final Moved car = car(saloon).on(new Told(pedal, 0, 0), slope, 60);
                    car.gears.clear();
                    car.on(new Told(pedal, 0, 0), slope, 60);
                    assertTrue(car.gears.size() <= 2, (saloon ? "the saloon" : "the SUV") + " up " + slope + " at "
                            + pedal + ": " + car.gears);
                }
            }
        }
    }

    @Test
    void itChangesAsItIsAskedOnceItIs() {
        final Moved car = car(true).on(new Told(0.5, 0, 0), 0, 5);
        final int before = Integer.parseInt(car.drive.gear());
        car.on(new Told(0.5, 0, 0, 0, -1), 0, STEP).on(new Told(0.5, 0, 0), 0, 1);
        assertEquals(before - 1, Integer.parseInt(car.drive.gear()), "down one");
        car.on(new Told(0.5, 0, 0), 0, 1).on(new Told(0.5, 0, 0, 0, 1), 0, STEP).on(new Told(0.5, 0, 0), 0, 1);
        assertEquals(before, Integer.parseInt(car.drive.gear()), "and up again");
    }

    @ParameterizedTest
    @EnumSource(RangeAlone.class)
    void anyEngineDrivesIt(final RangeAlone engine) {
        final Moved car = new Moved(new Powered(new Works(PlatformCar.LARGE_SUV.vehicle(),
                new CarUnit<>(engine.runs()).unit().powertrain())));
        car.on(new Told(1, 0, 0), 0.05, 12);
        assertTrue(car.speed * 3.6 > 100, engine + ": " + car.speed * 3.6);
    }

    /** The road's car and what its engine moves are as heavy as each other. */
    @Test
    void oneCarOneWeight() {
        assertEquals(new GlmCar(false).car().mass(), PlatformCar.LARGE_SUV.vehicle().road().mass());
        assertEquals(new GlmCar(true).car().mass(), PlatformCar.RETRO_SALOON.vehicle().road().mass());
    }
}
