package melons.innocent.maps.aotai.road;

import melons.innocent.maps.land.Plan;

import java.util.List;

/**
 * The road's heights, planned roughly along the ridge's crest, for both carriageways alike: from the level ground by
 * the top of Ao, by the shoulder under the top of Tai, where the village and its landing field are to be, to where it
 * turns back just below that top, which is left as it is. Nowhere steeper than 5%, and over the dips no more than 100 m
 * above the crest; where it is below the crest it is to go round the mountainside. At five places it winds up or down,
 * so that it is near the crest again sooner than its slope would have it. Corners are not rounded yet.
 *
 * @param spiral what it winds up and down on
 */
public record RoughLevels(Spiral spiral) {

    public RoughLevels() {
        this(new Spiral());
    }

    /** The plan: how far along the crest from 鳌山, in metres, and how high over the sea. */
    public Plan plan() {
        return new Plan("Road, rough plan", List.of(
                new Plan.Level(700, 3_448),
                new Plan.Level(2_900, 3_338),
                new Plan.Level(6_500, 3_446),
                new Plan.Level(7_500, 3_396),
                new Plan.Level(8_300, 3_436),
                new Plan.Level(9_500, 3_376),
                new Plan.Level(9_500, 3_256),
                new Plan.Level(10_800, 3_191),
                new Plan.Level(12_300, 3_217),
                new Plan.Level(16_400, 3_012),
                new Plan.Level(18_400, 3_112),
                new Plan.Level(18_400, 3_292),
                new Plan.Level(20_600, 3_402),
                new Plan.Level(25_300, 3_207),
                new Plan.Level(26_000, 3_242),
                new Plan.Level(26_000, 3_332),
                new Plan.Level(27_000, 3_382),
                new Plan.Level(29_900, 3_237),
                new Plan.Level(30_800, 3_282),
                new Plan.Level(30_800, 3_402),
                new Plan.Level(32_600, 3_492),
                new Plan.Level(34_400, 3_486),
                new Plan.Level(35_000, 3_516),
                new Plan.Level(35_000, 3_606),
                new Plan.Level(37_800, 3_746)), spiral.rise());
    }
}
