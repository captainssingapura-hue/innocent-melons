package melons.innocent.powertrain.mocks;

import melons.innocent.powertrain.gearing.Clutch;
import melons.innocent.powertrain.gearing.Converter;
import melons.innocent.powertrain.gearing.Gears;
import melons.innocent.powertrain.gearing.Ladder;
import melons.innocent.powertrain.gearing.Shifting;

import java.util.Optional;

/**
 * The gears usual behind each of the {@link UsualMotors}, for wheels of the size and a speed of the kind they go with;
 * Claude's estimates all of them. What is changed by its driver's hand and foot is changed by itself here as quickly as
 * they would.
 */
record UsualGears() {

    GearSheet car() {
        return new GearSheet("6-speed dual clutch", new Gears.TwoClutches(new Ladder(3.77, 2.09, 1.32, 0.98, 0.78,
                0.65), new Clutch(420, 0.03, 1_200, 1), 0.15), 3.6, 4.1, 0.93);
    }

    GearSheet offRoad() {
        return new GearSheet("8-speed automatic", new Gears.Automatic(new Ladder(4.714, 3.143, 2.106, 1.667, 1.285, 1.0,
                0.839, 0.667), new Converter(92, 1.9, 0.88, 840, 0.07), 0.2), 3.3, 3.7, 0.88);
    }

    GearSheet motorcycle() {
        return new GearSheet("6-speed", new Gears.OneClutch(new Ladder(2.25, 1.7, 1.4, 1.19, 1.04, 0.94), new
                Clutch(190, 0.004, 1_800, 1), 0.06, 0.08, false), 2.25, 4.7, 0.93);
    }

    /** With a gear for going back, which one that draws a sidecar has. */
    GearSheet outfit() {
        return new GearSheet("5-speed", new Gears.OneClutch(new Ladder(3.6, 2.3, 1.6, 1.22, 1.0), new Clutch(170, 0.006,
                1_500, 1), 0.1, 0.12, false), 3.4, 5.0, 0.92);
    }

    /** A belt between two pulleys, which goes from any gear to the next without letting go: near enough, five gears. */
    GearSheet quad() {
        return new GearSheet("Belt", new Gears.TwoClutches(new Ladder(3.6, 2.5, 1.8, 1.35, 1.0), new Clutch(120, 0.005,
                1_600, 1), 0.3), 3.6, 8.2, 0.85);
    }

    GearSheet microVan() {
        return new GearSheet("5-speed", new Gears.OneClutch(new Ladder(3.9, 2.25, 1.45, 1.0, 0.82), new Clutch(200,
                0.02, 1_300, 1), 0.14, 0.15, false), 3.9, 4.9, 0.9);
    }

    GearSheet microTruck() {
        return new GearSheet("5-speed", new Gears.OneClutch(new Ladder(4.6, 2.6, 1.65, 1.1, 0.86), new Clutch(115,
                0.015, 1_500, 1), 0.14, 0.15, false), 4.7, 5.3, 0.9);
    }

    GearSheet cruiser() {
        return new GearSheet("5-speed", new Gears.OneClutch(new Ladder(3.2, 2.2, 1.6, 1.23, 1.0), new Clutch(300, 0.012,
                1_100, 1), 0.1, 0.12, false), 3.0, 3.1, 0.92);
    }

    GearSheet rickshaw() {
        return new GearSheet("4-speed", new Gears.OneClutch(new Ladder(5.2, 2.95, 1.75, 1.13), new Clutch(42, 0.003,
                1_500, 1), 0.15, 0.15, false), 5.4, 6.2, 0.88);
    }

    GearSheet buggy() {
        return new GearSheet("4-speed", new Gears.OneClutch(new Ladder(3.8, 2.06, 1.26, 0.89), new Clutch(260, 0.02,
                1_300, 1), 0.12, 0.14, false), 3.88, 4.37, 0.92);
    }

    /** Changed under load, as a field needs. */
    GearSheet tractor() {
        return new GearSheet("8-speed powershift", new Gears.TwoClutches(new Ladder(7.0, 5.0, 3.7, 2.8, 2.1, 1.55, 1.2,
                1.0), new Clutch(1_200, 0.1, 500, 1), 0.25), Optional.of(new Shifting(1_500, 2_250, 1_050, 1_250, 2,
                        1)),
                5.0, 14.8, 0.86);
    }

    GearSheet truck() {
        return new GearSheet("12-speed automated", new Gears.OneClutch(new Ladder(18.8, 14.56, 11.13, 8.61, 6.58, 5.09,
                3.7, 2.86, 2.19, 1.69, 1.29, 1.0), new Clutch(3_800, 0.25, 0, 0.5), 0.25, 0.25, true),
                Optional.of(new Shifting(1_250, 1_700, 950, 1_100, 3, 1)), 20.9, 3.4, 0.93);
    }

    GearSheet americanHauler() {
        return new GearSheet("12-speed automated", hauler(), Optional.of(new Shifting(1_200, 1_600, 950, 1_080, 3, 1)),
                20.9, 2.64, 0.93);
    }

    GearSheet europeanHauler() {
        return new GearSheet("12-speed automated", hauler(), Optional.of(new Shifting(1_150, 1_600, 880, 1_050, 3, 1)),
                20.9, 2.8, 0.94);
    }

    private Gears hauler() {
        return new Gears.OneClutch(new Ladder(14.94, 11.73, 9.04, 7.09, 5.54, 4.35, 3.44, 2.7, 2.08, 1.63, 1.27, 1.0),
                new Clutch(4_200, 0.3, 0, 0.5), 0.25, 0.25, true);
    }

    GearSheet heavyPickup() {
        return new GearSheet("10-speed automatic", new Gears.Automatic(new Ladder(4.62, 2.92, 2.13, 1.77, 1.52, 1.28,
                1.0, 0.85, 0.69, 0.63), new Converter(62, 1.9, 0.88, 2_200, 0.12), 0.2), Optional.of(new Shifting(1_500,
                        3_000, 1_050, 1_500, 1, 1.5)), 4.87, 3.55, 0.88);
    }

    /** One pair of wheels between its engine and its propeller, and no gear to change. */
    GearSheet gyroplane() {
        return new GearSheet("Geared down once", new Gears.OneClutch(new Ladder(1.0), new Clutch(240, 0.01, 1_300, 1),
                0.1, 0.1, false), 1, 2.43, 0.96);
    }

    /** Its propeller straight on its engine, held as hard as one so large pulls. */
    GearSheet aerobatic() {
        return new GearSheet("Straight on", new Gears.OneClutch(new Ladder(1.0), new Clutch(1_200, 0.02, 600, 1), 0.1,
                0.1, false), 1, 1, 1);
    }

    GearSheet bus() {
        return new GearSheet("6-speed automatic", new Gears.Automatic(new Ladder(3.36, 1.91, 1.42, 1.0, 0.72, 0.62),
                new Converter(50, 1.9, 0.88, 1_900, 0.5), 0.35), Optional.of(new Shifting(1_350, 2_200, 900, 1_200, 1,
                        1.5)), 4.2, 6.2, 0.9);
    }
}
