package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * West Africa in regions, from the Sahel to the Gulf of Guinea and from Senegal to Lake Chad. Its edges are how
 * far it goes, and no country's border.
 */
record WestAfrica() {

    /** It as it stands. */
    Study study() {
        return new Study("West Africa in regions", "After the parts in common use: the old worn plain, the "
                + "sandstone tablelands, the highlands of Guinea and Jos, and the basins of the Niger, the "
                + "Volta and Chad. How they are cut is ours. Where the lines run and the climate are from "
                + "general knowledge. Its edges are only how far it goes, and no country's border.",
                new Spot(11, -2), 2700, new WestAfricanBorders().all(),
                new WestAfricanRegions().all(),
                new WestAfricanPlaces().all(), List.of(
                "West Africa: https://en.wikipedia.org/wiki/West_Africa",
                "Geography of Nigeria: https://en.wikipedia.org/wiki/Geography_of_Nigeria"));
    }
}
