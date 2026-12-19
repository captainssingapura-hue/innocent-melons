package melons.innocent.maps.aotai.road;

import melons.innocent.maps.land.Plan;

import java.util.List;

/**
 * The road's heights, planned roughly along the ridge's crest, for both carriageways alike: from the level ground by
 * the top of Ao to the shoulder under the top of Tai. Nowhere steeper than 5%, and over the dips no more than 100 m
 * above the crest; where it is below the crest it is to go round the mountainside. Corners are not rounded yet.
 */
public record RoughLevels() {

    /** The plan: how far along the crest from 鳌山, in metres, and how high over the sea. */
    public Plan plan() {
        return new Plan("Road, rough plan", List.of(
                new Plan.Level(700, 3_448),
                new Plan.Level(2_900, 3_338),
                new Plan.Level(6_100, 3_434),
                new Plan.Level(10_700, 3_204),
                new Plan.Level(12_300, 3_217),
                new Plan.Level(16_400, 3_012),
                new Plan.Level(22_700, 3_327),
                new Plan.Level(25_100, 3_210),
                new Plan.Level(27_700, 3_340),
                new Plan.Level(29_500, 3_250),
                new Plan.Level(34_400, 3_495)));
    }
}
