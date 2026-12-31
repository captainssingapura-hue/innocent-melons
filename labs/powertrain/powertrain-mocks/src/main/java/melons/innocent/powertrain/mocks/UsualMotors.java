package melons.innocent.powertrain.mocks;

import melons.innocent.powertrain.running.Pulling;

import java.util.List;
import java.util.stream.Stream;

/**
 * The engines usual in what is driven, each of no one make: about the middle of what such engines are made as, and
 * Claude's estimates all of them.
 */
record UsualMotors() {

    /** A family car's: a small four, blown. */
    MotorSheet car() {
        return new MotorSheet("A small blown four", Laid.IN_LINE, 4, 1.5, false, true, pulls(new double[][] {{800, 110},
            {1_600, 220}, {4_000, 220}, {5_000, 191}, {6_300, 130}}), 750, 6_400, 0.12, 120, 380);
    }

    /** For bad roads: a diesel four that pulls hard from low down. */
    MotorSheet offRoad() {
        return new MotorSheet("A blown diesel four", Laid.IN_LINE, 4, 2.8, true, true, pulls(new double[][] {{700, 180},
            {1_100, 330}, {1_600, 500}, {2_800, 500}, {3_400, 421}, {4_400, 210}}), 700, 4_400, 0.3, 270, 420);
    }

    /** A road motorcycle's V of two. */
    MotorSheet motorcycle() {
        return new MotorSheet("A V twin", Laid.VEE, 2, 1.0, false, false, pulls(new double[][] {{1_100, 62}, {3_000,
            82}, {6_000, 98}, {7_000, 95}, {8_500, 72}}), 1_100, 8_800, 0.03, 65, 120);
    }

    /** One that draws a sidecar: two lying flat, one to either side. */
    MotorSheet outfit() {
        return new MotorSheet("A flat twin", Laid.FLAT, 2, 0.95, false, false, pulls(new double[][] {{950, 58},
            {2_500, 76}, {5_000, 82}, {6_300, 76}, {7_500, 56}}), 950, 7_600, 0.05, 75, 150);
    }

    /** A quad's one large cylinder. */
    MotorSheet quad() {
        return new MotorSheet("A single", Laid.IN_LINE, 1, 0.65, false, false, pulls(new double[][] {{1_300, 34},
            {3_000, 48}, {5_200, 58}, {6_700, 47}, {8_000, 32}}), 1_300, 8_000, 0.02, 55, 110);
    }

    /** A micro van's: a little four that breathes freely, its best well up. */
    MotorSheet microVan() {
        return new MotorSheet("A little four", Laid.IN_LINE, 4, 1.2, false, false, pulls(new double[][] {{800, 62},
            {2_000, 92}, {4_000, 108}, {5_000, 107}, {6_000, 100}, {6_600, 80}}), 820, 6_600, 0.08, 95, 300);
    }

    /** A micro truck's, smaller still. */
    MotorSheet microTruck() {
        return new MotorSheet("A little three", Laid.IN_LINE, 3, 0.66, false, false, pulls(new double[][] {{850, 36},
            {2_000, 52}, {4_000, 60}, {5_700, 58}, {7_000, 42}}), 850, 7_000, 0.045, 65, 260);
    }

    /** A large trike's: a big slow V of two. */
    MotorSheet cruiser() {
        return new MotorSheet("A big V twin", Laid.VEE, 2, 1.75, false, false, pulls(new double[][] {{850, 112},
            {1_800, 138}, {3_000, 150}, {4_400, 138}, {5_000, 122}, {5_600, 95}}), 850, 5_600, 0.13, 115, 190);
    }

    /** An auto-rickshaw's one small cylinder; a cargo trike's too. */
    MotorSheet rickshaw() {
        return new MotorSheet("A small single", Laid.IN_LINE, 1, 0.24, false, false, pulls(new double[][] {{1_200, 13},
            {2_500, 18}, {4_000, 20}, {5_500, 16.5}, {6_500, 11}}), 1_200, 6_500, 0.01, 28, 60);
    }

    /** A dune buggy's: four lying flat behind its back axle, from an old small car. */
    MotorSheet buggy() {
        return new MotorSheet("A flat four", Laid.FLAT, 4, 1.8, false, false, pulls(new double[][] {{850, 92},
            {2_000, 128}, {3_200, 140}, {4_800, 122}, {5_600, 92}}), 850, 5_700, 0.11, 115, 70);
    }

    /** A farm tractor's. */
    MotorSheet tractor() {
        return new MotorSheet("A tractor's diesel four", Laid.IN_LINE, 4, 4.5, true, true, pulls(new double[][] {{800,
            400}, {1_200, 590}, {1_500, 620}, {2_000, 525}, {2_200, 477}, {2_450, 200}}), 850, 2_450, 0.9, 480, 170);
    }

    /** A truck's. */
    MotorSheet truck() {
        return new MotorSheet("A truck's diesel six", Laid.IN_LINE, 6, 10.8, true, true, pulls(new double[][] {{550,
            1_050}, {800, 1_650}, {1_000, 2_000}, {1_400, 2_000}, {1_700, 1_685}, {2_100, 750}}), 550, 2_100, 3, 950,
                420);
    }

    /** An American road tractor's: the largest six there is on a road, slow, its pipes up behind its cab. */
    MotorSheet americanHauler() {
        return new MotorSheet("A big diesel six", Laid.IN_LINE, 6, 14.9, true, true, pulls(new double[][] {{550,
            1_350}, {800, 2_100}, {1_000, 2_500}, {1_400, 2_500}, {1_700, 2_080}, {2_000, 1_100}}), 580, 2_050, 4,
                1_300, 480);
    }

    /** A European one's, smaller and blown harder. */
    MotorSheet europeanHauler() {
        return new MotorSheet("A long-stroke diesel six", Laid.IN_LINE, 6, 12.8, true, true, pulls(new double[][] {{550,
            1_250}, {750, 2_000}, {900, 2_500}, {1_330, 2_500}, {1_700, 1_960}, {2_050, 950}}), 550, 2_100, 3.4,
                1_080, 380);
    }

    /** A heavy pickup's: a V of eight that burns diesel. */
    MotorSheet heavyPickup() {
        return new MotorSheet("A diesel V eight", Laid.VEE, 8, 6.7, true, true, pulls(new double[][] {{650, 480},
            {1_200, 1_050}, {1_600, 1_420}, {2_200, 1_300}, {2_800, 1_130}, {3_500, 520}}), 650, 3_500, 0.75, 460, 430);
    }

    /** A city bus's, behind its back axle. */
    MotorSheet bus() {
        return new MotorSheet("A bus's diesel six", Laid.IN_LINE, 6, 7.7, true, true, pulls(new double[][] {{600, 620},
            {900, 950}, {1_200, 1_150}, {1_600, 1_150}, {2_100, 955}, {2_500, 420}}), 600, 2_500, 1.8, 620, 220);
    }

    /** A gyroplane's: a light four lying flat and blown, its propeller on it. */
    MotorSheet gyroplane() {
        return new MotorSheet("A blown flat four", Laid.FLAT, 4, 1.35, false, true, pulls(new double[][] {{1_300, 85},
            {3_000, 130}, {4_500, 144}, {5_500, 141}, {5_900, 134}}), 1_400, 5_900, 0.16, 80, 70);
    }

    /** What turns the generator of whatever flies by motors: the same sort, a little larger and blown harder. */
    MotorSheet multicopter() {
        return new MotorSheet("A blown flat four, larger", Laid.FLAT, 4, 1.5, false, true, pulls(new double[][] {{1_300,
            100}, {3_000, 160}, {4_500, 176}, {5_500, 174}, {5_900, 166}}), 1_400, 5_900, 0.17, 84, 72);
    }

    /** One that turns an aerobatic aeroplane's propeller straight: six large ones lying flat. */
    MotorSheet aerobatic() {
        return new MotorSheet("A flat six", Laid.FLAT, 6, 8.9, false, false, pulls(new double[][] {{600, 520}, {1_500,
            740}, {2_200, 820}, {2_700, 792}, {2_950, 720}}), 650, 2_950, 0.6, 200, 60);
    }

    private List<Pulling.At> pulls(final double[][] figures) {
        return Stream.of(figures).map(at -> new Pulling.At(at[0], at[1])).toList();
    }
}
