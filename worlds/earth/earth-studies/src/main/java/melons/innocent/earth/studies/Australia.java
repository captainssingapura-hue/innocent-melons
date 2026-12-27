package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * Australia with Tasmania in regions, after the physiographic provinces of Pain and others.
 */
record Australia() {

    /** It as it stands. */
    Study study() {
        return new Study("Australia in regions", "The mainland and Tasmania, after the 23 physiographic "
                + "provinces of Pain, Gregory, Wilson and McKenzie. The Great Barrier Reef is left out, five of "
                + "the others are cut further by us, and the Mount Isa uplands are our own. Where the lines run "
                + "and the climate are from general knowledge.",
                new Spot(-27, 133.5), 4300, new AustraliaBorders().all(),
                new AustraliaRegions().all(), new AustraliaPlaces().all(), List.of(
                "Pain, Gregory, Wilson and McKenzie, Physiographic Regions of Australia, 2011: "
                + "https://doi.org/10.4225/08/579E72EA873CA"));
    }
}
