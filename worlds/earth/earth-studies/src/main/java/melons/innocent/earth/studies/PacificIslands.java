package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * The higher islands of the Pacific in regions, group by group, from Palau to the Marquesas. It has no borders, the sea
 * being between them all; atolls are too low and small to be found.
 */
record PacificIslands() {

    /** It as it stands. */
    Study study() {
        return new Study("Pacific islands in regions", "The higher islands from Palau to Hawaii and the "
                + "Marquesas, group by group. The sea parts them all, so there is no border. Atolls are left "
                + "out, being too low and small to be found at this size of cell. The groups are our own. Its "
                + "edges are only how far it goes, and no country's border.",
                new Spot(0, 178), 9200, List.of(),
                new PacificIslandsRegions().all(), new PacificIslandsPlaces().all(), List.of(
                "Nunn, Kumar, Eliot and McLean, Classifying Pacific islands, 2016, of which only a summary "
                + "was read: https://doi.org/10.1186/s40562-016-0041-8"));
    }
}
