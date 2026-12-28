package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/** The islands of the open North Atlantic, a region to each group. */
record NorthAtlanticIslands() {

    /** It as it stands. */
    Study study() {
        return new Study("Islands of the North Atlantic in regions", "Each group of islands is a region of its "
                + "own. The climate is from general knowledge.",
                new Spot(28, -38), 5400, List.of(),
                new NorthAtlanticRegions().all(),
                new NorthAtlanticPlaces().all(), List.of(
                "Macaronesia: https://en.wikipedia.org/wiki/Macaronesia"));
    }
}
