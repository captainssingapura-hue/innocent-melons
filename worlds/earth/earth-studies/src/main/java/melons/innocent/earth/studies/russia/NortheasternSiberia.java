package melons.innocent.earth.studies.russia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * Northeastern Siberia and Kamchatka in regions, from the foot of the Verkhoyansk range to the Bering Strait. Its
 * edges are how far it goes, and no country's border.
 */
record NortheasternSiberia() {

    /** It as it stands. */
    Study study() {
        return new Study("Northeastern Siberia and Kamchatka in regions", "After the ranges and low plains in "
                + "common use among Russian geographers. How they are cut is ours. Where the lines run and the "
                + "climate are from general knowledge. Its edges are only how far it goes.",
                new Spot(64.5, 160), 4200, new NortheastSiberianBorders().all(),
                new NortheastSiberianRegions().all(),
                new NortheastSiberianPlaces().all(), List.of(
                "East Siberian Mountains: https://en.wikipedia.org/wiki/East_Siberian_System",
                "East Siberian Lowland: https://en.wikipedia.org/wiki/East_Siberian_Lowland",
                "Glaciers and ice of northeastern Russia: "
                + "https://e-space.mmu.ac.uk/619059/1/"
                + "Barr%20and%20Clark%20%25282012%2529%20Author%20produced%20preprint.pdf"));
    }
}
