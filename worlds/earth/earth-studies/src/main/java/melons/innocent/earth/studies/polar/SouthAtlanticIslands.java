package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/** The islands of the open South Atlantic, a region to each group. */
record SouthAtlanticIslands() {

    /** It as it stands. */
    Study study() {
        return new Study("Islands of the South Atlantic in regions", "Each group of islands is a region of its "
                + "own. The climate is from general knowledge.",
                new Spot(-33, -20), 7000, List.of(),
                new SouthAtlanticRegions().all(),
                new SouthAtlanticPlaces().all(), List.of(
                "Mid-Atlantic Ridge: https://en.wikipedia.org/wiki/Mid-Atlantic_Ridge"));
    }
}
