package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * Japan in regions: by their climate after Yoshino, and divided further by the ground. Its edges are how far it goes,
 * and no country's border.
 */
record Japan() {

    /** It as it stands. */
    Study study() {
        return new Study("Japan in regions", "The four large islands, the Nansei and the Izu islands: divided by "
                + "climate after Yoshino, and further by the ground, which is our own. Where the lines run and "
                + "the ground are from general knowledge. Its edges are only how far it goes, and no country's border.",
                new Spot(34.5, 135), 2200, new JapanBorders().all(), new JapanRegions().all(), new JapanPlaces().all(),
                List.of("Yoshino, The climatic regions of Japan, Erdkunde 34, 1980: "
                        + "https://www.erdkunde.uni-bonn.de/article/download/1903/1892/1906"));
    }
}
