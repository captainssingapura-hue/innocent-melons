package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/** Britain and Ireland in regions, each closed in by its lines and the sea. */
record BritainAndIreland() {

    /** It as it stands. */
    Study study() {
        return new Study("Britain and Ireland in regions", "After the parts in common use since the geographers of "
                + "the last century: the highlands of the north and west on old rock and the scarps and vales "
                + "of the southeast. How they are cut is ours. Where the lines run and the climate are from "
                + "general knowledge.",
                new Spot(54.8, -4.5), 1500, new BritishBorders().all(),
                new BritishRegions().all(),
                new BritishPlaces().all(), List.of(
                "Geography of the United Kingdom: "
                + "https://en.wikipedia.org/wiki/Geography_of_the_United_Kingdom",
                "Geography of Ireland: https://en.wikipedia.org/wiki/Geography_of_Ireland"));
    }
}
