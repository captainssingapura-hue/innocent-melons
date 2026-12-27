package melons.innocent.earth.studies.russia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * Central Siberia in regions, from the Yenisei to the foot of the Verkhoyansk range and from Severnaya Zemlya to
 * Baikal. Its edges are how far it goes, and no country's border.
 */
record CentralSiberia() {

    /** It as it stands. */
    Study study() {
        return new Study("Central Siberia in regions", "After the plateaus and low plains in common use among "
                + "Russian geographers. How they are cut is ours. Where the lines run and the climate are from "
                + "general knowledge. Its edges are only how far it goes.",
                new Spot(64.5, 108), 3000, new CentralSiberianBorders().all(),
                new CentralSiberianRegions().all(),
                new CentralSiberianPlaces().all(), List.of(
                "Central Siberian Plateau: https://en.wikipedia.org/wiki/Central_Siberian_Plateau",
                "Great Russian Regions, after Gvozdetsky and Mikhailov: "
                + "https://en.wikipedia.org/wiki/Great_Russian_Regions"));
    }
}
