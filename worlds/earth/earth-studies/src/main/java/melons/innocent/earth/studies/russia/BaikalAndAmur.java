package melons.innocent.earth.studies.russia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * Baikal, Transbaikalia, the lands of the Amur, Sakhalin and the Kurils in regions. Its edges are how far it goes,
 * and no country's border.
 */
record BaikalAndAmur() {

    /** It as it stands. */
    Study study() {
        return new Study("Baikal, the Amur and the Pacific rim of Russia in regions", "After the ranges, highlands "
                + "and low plains in common use among Russian geographers. How they are cut is ours. Where the "
                + "lines run and the climate are from general knowledge. Its edges are only how far it goes, "
                + "and no country's border.",
                new Spot(53, 128), 3600, new FarEasternBorders().all(),
                new FarEasternRegions().all(),
                new FarEasternPlaces().all(), List.of(
                "Great Russian Regions, after Gvozdetsky and Mikhailov: "
                + "https://en.wikipedia.org/wiki/Great_Russian_Regions",
                "South Siberian Mountains: https://en.wikipedia.org/wiki/South_Siberian_Mountains"));
    }
}
