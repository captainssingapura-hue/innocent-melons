package melons.innocent.earth.studies.russia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * West Siberia with the Altai, the Sayan and Tuva in regions, from the foot of the Ural to the Yenisei. Its edges
 * are how far it goes, and no country's border.
 */
record WestSiberia() {

    /** It as it stands. */
    Study study() {
        return new Study("West Siberia and the Altai in regions", "After the parts in common use among Russian "
                + "geographers: the low plain in belts from the tundra to the steppe, and the mountains of the "
                + "south. How the belts are cut is ours. Where the lines run and the climate are from general "
                + "knowledge. Its edges are only how far it goes, and no country's border.",
                new Spot(61, 80), 3400, new WestSiberianBorders().all(),
                new WestSiberianRegions().all(),
                new WestSiberianPlaces().all(), List.of(
                "West Siberian Plain: https://en.wikipedia.org/wiki/West_Siberian_Plain",
                "Great Russian Regions, after Gvozdetsky and Mikhailov: "
                + "https://en.wikipedia.org/wiki/Great_Russian_Regions"));
    }
}
