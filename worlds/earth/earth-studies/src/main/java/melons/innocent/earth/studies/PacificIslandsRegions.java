package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the islands of the Pacific. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record PacificIslandsRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Palau and Yap", "own; the kinds of islands much as in Nunn",
                        new Line(7.5, 134.57, 9.53, 138.12).spots(),
                        "old lavas and changed rock; raised reefs in the south",
                        new Climate(27.5, 27.5, 27.5, 3500),
                        "none",
                        List.of("low rounded hills", "mangroves"),
                        List.of("limestone islets", "coral terraces"), 0x9cc4a8),
                new Region("Mariana Islands", "own; the kinds of islands much as in Nunn",
                        new Line(13.4, 144.75, 15.19, 145.75, 14.15, 145.2, 15, 145.63).spots(),
                        "raised coral over old lavas; young volcanoes in the north",
                        new Climate(25.5, 26, 27.5, 2300),
                        "none",
                        List.of("coral terraces", "low rounded hills"),
                        List.of("volcanic cone", "caves and sinkholes"), 0xc8c49c),
                new Region("High islands of the Carolines", "own; the kinds of islands much as in Nunn",
                        new Line(6.88, 158.22, 5.32, 162.98).spots(),
                        "old lavas",
                        new Climate(27, 27, 27, 4800),
                        "none",
                        List.of("sharp ridges and deep valleys", "mangroves"),
                        List.of("lagoons and reefs"), 0x7cac84),
                new Region("Bougainville and the western Solomons", "own; the kinds of islands much as in Nunn",
                        new Line(-6.2, 155.2, -7.05, 156.95, -8.25, 157.6, -8, 159.1, -5.358, 154.675,
                                -7.758, 156.658, -7.975, 157.075, -8.558, 157.308, -8.675, 157.992,
                                -8.808, 158.192).spots(),
                        "young and old lavas, coral at the edge",
                        new Climate(27, 27, 26.5, 3300),
                        "none",
                        List.of("volcanic cone", "sharp ridges and deep valleys"),
                        List.of("coral terraces", "lagoons and reefs"), 0xb49070),
                new Region("Eastern Solomons and Santa Cruz", "own; the kinds of islands much as in Nunn",
                        new Line(-9.6, 160.1, -9, 160.95, -10.6, 161.8, -10.75, 165.9).spots(),
                        "old sea floor, lavas and limestone",
                        new Climate(27, 27, 26, 3300),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "coral terraces"), 0x84a878),
                new Region("Rennell and Bellona", "own; the kinds of islands much as in Nunn",
                        new Line(-11.65, 160.25).spots(),
                        "one raised atoll of coral limestone",
                        new Climate(27, 27, 25.5, 2600),
                        "none",
                        List.of("coral terraces"),
                        List.of("lakes", "caves and sinkholes"), 0xd0cca4));
    }

    private List<Region> second() {
        return List.of(
                new Region("Vanuatu", "own; the kinds of islands much as in Nunn",
                        new Line(-15.3, 166.9, -16.3, 167.5, -17.65, 168.4, -18.8, 169.1, -19.5, 169.35,
                                -16.25, 168.1, -16.75, 168.25, -20.18, 169.8, -15.1, 168.1, -15.75, 168.2,
                                -14.25, 167.5).spots(),
                        "young lavas and ash; raised coral",
                        new Climate(27, 26, 22.5, 2500),
                        "none",
                        List.of("volcanic cone", "ridges and valleys"),
                        List.of("coral terraces", "caldera"), 0xc08868),
                new Region("New Caledonia and the Isle of Pines", "own; the kinds of islands much as in Nunn",
                        new Line(-21.3, 165.5, -22.608, 167.475).spots(),
                        "old sea floor weathered red, and changed rock",
                        new Climate(26.5, 26, 20.5, 1600),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("small coastal plains", "caves and sinkholes"), 0xb07c60),
                new Region("Loyalty Islands", "own; the kinds of islands much as in Nunn",
                        new Line(-20.95, 167.25, -21.5, 167.95).spots(),
                        "raised atolls of coral limestone",
                        new Climate(26.5, 26, 20.5, 1600),
                        "none",
                        List.of("coral terraces"),
                        List.of("caves and sinkholes"), 0xd8d0a8),
                new Region("Fiji", "own; the kinds of islands much as in Nunn",
                        new Line(-17.8, 178, -16.6, 179.2, -16.85, 179.98, -19, 178.2, -17.33, 179.4).spots(),
                        "old lavas and sandstone",
                        new Climate(27, 27, 23.5, 2500),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("small coastal plains", "volcanic cone"), 0x90b07c),
                new Region("Tonga", "own; the kinds of islands much as in Nunn",
                        new Line(-21.18, 184.8, -18.65, 186, -21.38, 185.07).spots(),
                        "raised coral under ash; a line of volcanoes to the west",
                        new Climate(26.5, 25.5, 21.5, 1900),
                        "none",
                        List.of("coral terraces"),
                        List.of("volcanic cone"), 0xd4c494),
                new Region("Samoa and Wallis", "own; the kinds of islands much as in Nunn",
                        new Line(-13.6, 187.6, -13.92, 188.25, -14.3, 189.27, -13.28, 183.8).spots(),
                        "young lavas",
                        new Climate(27, 27, 26, 3000),
                        "none",
                        List.of("shield volcano", "ridges and valleys"),
                        List.of("lava flows", "small volcanoes"), 0xa88068));
    }

    private List<Region> third() {
        return List.of(
                new Region("Young shields of Hawaii", "own; the kinds of islands much as in Nunn",
                        new Line(19.6, 204.5, 20.75, 203.75).spots(),
                        "young lavas",
                        new Climate(21, 21, 24, 1700),
                        "ice cap on Mauna Kea",
                        List.of("shield volcano", "lava flows"),
                        List.of("caldera", "sea cliffs", "lava tubes"), 0xa86450),
                new Region("Older islands of Hawaii", "own; the kinds of islands much as in Nunn",
                        new Line(21.45, 202.05, 22.05, 200.5, 21.13, 203, 20.83, 203.08).spots(),
                        "old lavas, cut deep",
                        new Climate(22, 22.5, 25.5, 1500),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("sea cliffs", "small volcanoes"), 0x90a470),
                new Region("Marquesas", "own; the kinds of islands much as in Nunn",
                        new Line(-8.87, 219.88, -9.77, 221, -9.4, 219.92).spots(),
                        "old lavas, half of each volcano gone into the sea",
                        new Climate(26.5, 26.5, 25.5, 1300),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("pillars of lava", "sea cliffs"), 0xac8c74),
                new Region("Society Islands", "own; the kinds of islands much as in Nunn",
                        new Line(-17.65, 210.55, -17.53, 210.17, -16.82, 208.57).spots(),
                        "old lavas, with reefs round them",
                        new Climate(26.5, 26.5, 24, 2600),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("pillars of lava", "lagoons and reefs"), 0x7ca47c),
                new Region("Cook and Austral Islands", "own; the kinds of islands much as in Nunn",
                        new Line(-21.23, 200.22, -21.93, 202.07, -23.38, 210.52).spots(),
                        "old lavas and raised coral",
                        new Climate(26, 25.5, 21, 1950),
                        "none",
                        List.of("ridges and valleys", "coral terraces"),
                        List.of("caves and sinkholes"), 0xa4b894));
    }
}
