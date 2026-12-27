package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * The plains of the middle Nile, Ethiopia and the Somali lands in regions. Its edges are how far it goes, and no
 * country's border.
 */
record HornOfAfrica() {

    /** It as it stands. */
    Study study() {
        return new Study("Sudan and the Horn of Africa in regions", "After the plains of the Nile, the highlands "
                + "of Ethiopia on both sides of the Rift, and the Somali tableland, all in common use. How they "
                + "are cut is ours. Where the lines run and the climate are from general knowledge. Its edges "
                + "are only how far it goes, and no country's border.",
                new Spot(9, 37), 2900, new HornBorders().all(),
                new HornRegions().all(),
                new HornPlaces().all(), List.of(
                "Ethiopian Highlands: https://en.wikipedia.org/wiki/Ethiopian_Highlands",
                "Geography of Sudan: https://en.wikipedia.org/wiki/Geography_of_Sudan",
                "Afar Triangle: https://en.wikipedia.org/wiki/Afar_Triangle"));
    }
}
