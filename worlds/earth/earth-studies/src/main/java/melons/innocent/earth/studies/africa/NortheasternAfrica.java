package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * The eastern Sahara in regions, from Tripolitania to the Red Sea, with the valley of the Nile and Sinai. Its
 * edges are how far it goes, and no country's border.
 */
record NortheasternAfrica() {

    /** It as it stands. */
    Study study() {
        return new Study("Libya, Egypt and the eastern Sahara in regions", "After the deserts, tablelands and sand "
                + "seas in common use, and Said's parts of Egypt as they are taught. How they are cut is ours. "
                + "Where the lines run and the climate are from general knowledge. Its edges are only how far "
                + "it goes, and no country's border.",
                new Spot(25, 23), 3000, new EasternSaharanBorders().all(),
                new EasternSaharanRegions().all(),
                new EasternSaharanPlaces().all(), List.of(
                "Libyan Desert: https://en.wikipedia.org/wiki/Libyan_Desert",
                "Geography of Egypt: https://en.wikipedia.org/wiki/Geography_of_Egypt"));
    }
}
