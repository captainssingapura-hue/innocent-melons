package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/** The islands of the southern Indian Ocean, a region to each group. */
record SouthernIndianOceanIslands() {

    /** It as it stands. */
    Study study() {
        return new Study("Islands of the southern Indian Ocean in regions", "Each group of islands is a region of "
                + "its own. The climate is from general knowledge.",
                new Spot(-46, 58), 3600, List.of(),
                new SouthernIndianRegions().all(),
                new SouthernIndianPlaces().all(), List.of(
                "French Southern and Antarctic Lands: "
                + "https://en.wikipedia.org/wiki/French_Southern_and_Antarctic_Lands"));
    }
}
