package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * Alaska in regions, from the Arctic Ocean to the end of the Aleutian Islands. Its eastern edge is how far it
 * goes.
 */
record Alaska() {

    /** It as it stands. */
    Study study() {
        return new Study("Alaska in regions", "After Wahrhaftig's divisions of Alaska, 1965, of which a search "
                + "summary and our own knowledge were used and not the paper itself; his many small ones are "
                + "put together. Where the lines run and the climate are from general knowledge. Its eastern "
                + "edge is only how far it goes.",
                new Spot(63, 200), 3200, new AlaskanBorders().all(),
                new AlaskanRegions().all(),
                new AlaskanPlaces().all(), List.of(
                "Physiographic divisions of Alaska, 1965: https://pubs.usgs.gov/publication/pp482",
                "Encyclopedia Arctica, the relief of Alaska: "
                + "https://collections.dartmouth.edu/arctica-beta/html/EA01-09.html"));
    }
}
