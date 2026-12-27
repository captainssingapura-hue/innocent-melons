package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * New Zealand in regions, with Stewart Island and the Chatham Islands.
 */
record NewZealand() {

    /** It as it stands. */
    Study study() {
        return new Study("New Zealand in regions", "The two main islands, Stewart Island and the Chatham "
                + "Islands. No published division could be read, so this one is our own. Where the lines run "
                + "and the climate are from general knowledge.",
                new Spot(-41, 174), 1700, new NewZealandBorders().all(),
                new NewZealandRegions().all(), new NewZealandPlaces().all(), List.of(
                "Geography of New Zealand: https://en.wikipedia.org/wiki/Geography_of_New_Zealand",
                "Climate of New Zealand: https://en.wikipedia.org/wiki/Climate_of_New_Zealand"));
    }
}
