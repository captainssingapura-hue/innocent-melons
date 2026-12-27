package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * The Sunda islands and the Moluccas in regions, from Sumatra to the Kai islands. New Guinea and what stands on its
 * shelf are left to a study of their own. Its edges are how far it goes, and no country's border.
 */
record SundaIslands() {

    /** It as it stands. */
    Study study() {
        return new Study("Sunda islands and Moluccas in regions", "Sumatra, Java, Borneo, Celebes, Timor and the "
                + "islands between and east of them, but not New Guinea. Java is divided after van Bemmelen, some of "
                + "whose zones are joined; the rest is our own, and near the usual division of its woods. Where the "
                + "lines run and the climate are from general knowledge. Its edges are only how far it goes, and no "
                + "country's border.", new Spot(-2, 114.5), 3400, new SundaIslandsBorders().all(),
                new SundaIslandsRegions().all(), new SundaIslandsPlaces().all(), List.of(
                "van Bemmelen, The Geology of Indonesia, 1949, as told in later papers",
                "Wikramanayake and others, Terrestrial Ecoregions of the Indo-Pacific, 2002, as listed at "
                + "https://en.wikipedia.org/wiki/List_of_ecoregions_in_Indonesia"));
    }
}
