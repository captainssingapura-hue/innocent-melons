package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * New Guinea in regions, with the islands on its shelf and those to its east as far as New Ireland. Its edges are how
 * far it goes, and no country's border.
 */
record NewGuinea() {

    /** It as it stands. */
    Study study() {
        return new Study("New Guinea in regions", "The island whole, with Raja Ampat, Aru, Biak and the "
                + "islands to the east as far as New Ireland. The division is our own, and near the usual one "
                + "of its woods. Where the lines run and the climate are from general knowledge. Its edges are "
                + "only how far it goes, and no country's border.",
                new Spot(-5, 142), 2800, new NewGuineaBorders().all(),
                new NewGuineaRegions().all(), new NewGuineaPlaces().all(), List.of(
                "Wikramanayake and others, Terrestrial Ecoregions of the Indo-Pacific, 2002, as listed at "
                + "https://en.wikipedia.org/wiki/Ecoregions_of_New_Guinea",
                "Geography of Papua New Guinea: https://en.wikipedia.org/wiki/Geography_of_Papua_New_Guinea"));
    }
}
