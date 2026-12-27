package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * The Caribbean islands in regions, from the Bahamas to Grenada. Trinidad and the islands off Venezuela are with
 * the north of South America.
 */
record CaribbeanIslands() {

    /** It as it stands. */
    Study study() {
        return new Study("The Caribbean islands in regions", "After the islands and the kinds of land in common "
                + "use: the great islands of folded rock, the flat ones of coral limestone, and the bow of "
                + "volcanoes. How they are cut is ours. Where the lines run and the climate are from general "
                + "knowledge.",
                new Spot(19, -72), 2900, new CaribbeanBorders().all(),
                new CaribbeanRegions().all(),
                new CaribbeanPlaces().all(), List.of(
                "Caribbean: https://en.wikipedia.org/wiki/Caribbean",
                "Geology of the Lesser Antilles: https://en.wikipedia.org/wiki/Lesser_Antilles"));
    }
}
