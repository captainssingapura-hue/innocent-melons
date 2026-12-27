package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/** The Philippines in regions, from Batan to Tawi-Tawi. Its edges are how far it goes, and no country's border. */
record Philippines() {

    /** It as it stands. */
    Study study() {
        return new Study("Philippines in regions", "From Batan to Tawi-Tawi, divided much as in the usual list of its "
                + "parts, whose maker is not said. Where the lines run and the climate are from general knowledge. Its "
                + "edges are only how far it goes, and no country's border.", new Spot(12.5, 122.5), 1700,
                new PhilippinesBorders().all(), new PhilippinesRegions().all(), new PhilippinesPlaces().all(), List.of(
                "Geography of the Philippines: https://en.wikipedia.org/wiki/Geography_of_the_Philippines"));
    }
}
