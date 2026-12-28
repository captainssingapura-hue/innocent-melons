package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * East Africa in regions, from the western Rift to the Indian Ocean and from Lake Turkana to the Zambezi. Its
 * edges are how far it goes, and no country's border.
 */
record EastAfrica() {

    /** It as it stands. */
    Study study() {
        return new Study("East Africa in regions", "After the two Rifts with their highlands and volcanoes, the "
                + "great plateau between them and the low plains to the ocean, all in common use. How they are "
                + "cut is ours. Where the lines run and the climate are from general knowledge. Its edges are "
                + "only how far it goes, and no country's border.",
                new Spot(-6.5, 35), 2900, new EastAfricanBorders().all(),
                new EastAfricanRegions().all(),
                new EastAfricanPlaces().all(), List.of(
                "East African Rift: https://en.wikipedia.org/wiki/East_African_Rift",
                "Geography of Tanzania: https://en.wikipedia.org/wiki/Geography_of_Tanzania",
                "Eastern Arc Mountains: https://en.wikipedia.org/wiki/Eastern_Arc_Mountains"));
    }
}
