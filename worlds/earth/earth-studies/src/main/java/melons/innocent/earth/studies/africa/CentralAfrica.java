package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * Central Africa in regions, from Lake Chad to the lower Congo and from the Gulf of Guinea to the foot of the
 * western Rift. Its edges are how far it goes, and no country's border.
 */
record CentralAfrica() {

    /** It as it stands. */
    Study study() {
        return new Study("Central Africa in regions", "After the great basin of the Congo and its rims, the "
                + "volcanic line of Cameroon and the plain of Chad, all in common use. How they are cut is "
                + "ours. Where the lines run and the climate are from general knowledge. Its edges are only how "
                + "far it goes, and no country's border.",
                new Spot(3.5, 18.5), 2800, new CentralAfricanBorders().all(),
                new CentralAfricanRegions().all(),
                new CentralAfricanPlaces().all(), List.of(
                "Congo Basin: https://en.wikipedia.org/wiki/Congo_Basin",
                "Geography of Cameroon: https://en.wikipedia.org/wiki/Geography_of_Cameroon"));
    }
}
