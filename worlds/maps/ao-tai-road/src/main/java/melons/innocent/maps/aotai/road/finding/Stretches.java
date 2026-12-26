package melons.innocent.maps.aotai.road.finding;

import melons.innocent.maps.aotai.road.Joining;
import melons.innocent.maps.aotai.road.Landing;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.maps.land.Plan;

import java.util.List;
import java.util.Optional;

/** The stretches that lines are known to be wanted for, and how high each is to be. */
record Stretches() {

    /** The {@code number}th from the west, counted from one. */
    Stretch stretch(final int number) {
        final List<Landing> landings = new RidgeRoads().landings();
        final Plan plan = switch (number) {
            case 1 -> plan("to the first ramp", 700, 3_448, 2_900, 3_338, 6_500, 3_446, 7_500, 3_396, 8_300, 3_420,
                    9_900, 3_350);
            case 2 -> plan("from the first ramp to the winding road", 9_900, 3_230, 10_800, 3_191, 12_300, 3_217,
                    16_400, 3_020, 17_875, 3_086);
            case 3 -> plan("from the winding road to the third ramp", 17_875, 3_284, 20_600, 3_402, 25_000, 3_222,
                    25_850, 3_251);
            case 4 -> plan("from the third ramp to the fourth", 25_850, 3_333, 27_000, 3_378, 29_900, 3_245, 30_400,
                    3_263);
            case 5 -> plan("from the fourth ramp to the fifth", 30_400, 3_378, 33_600, 3_500, 34_000, 3_500, 34_600,
                    3_525);
            case 6 -> plan("from the fifth ramp to where the road turns back", 34_600, 3_624, 37_700, 3_746);
            default -> throw new IllegalArgumentException("no stretch " + number + " is planned yet");
        };
        return new Stretch(number, number > 1 ? Optional.of((Joining) landings.get(number - 2)) : Optional.empty(),
                landings.get(number - 1), plan);
    }

    /** Heights by the crest, {@code told} how far along it and how high in turn, in metres. */
    private Plan plan(final String name, final double... told) {
        final Plan.Level[] levels = new Plan.Level[told.length / 2];
        for (int k = 0; k < levels.length; k++) {
            levels[k] = new Plan.Level(told[2 * k], told[2 * k + 1]);
        }
        return new Plan(name, List.of(levels));
    }
}
