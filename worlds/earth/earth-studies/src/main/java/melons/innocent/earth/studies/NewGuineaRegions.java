package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of New Guinea. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record NewGuineaRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Mountains of the Bird's Head", "own; its woods as in Wikramanayake",
                        new Line(-0.95, 133).spots(),
                        "changed rock, granite and limestone",
                        new Climate(24, 24.5, 24, 2700),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "limestone towers"), 0x74a480),
                new Region("Raja Ampat islands", "own; its woods as in Wikramanayake",
                        new Line(-0.242, 130.842, -1.9, 130.1, -1.05, 130.9).spots(),
                        "limestone and old sea floor",
                        new Climate(27, 27, 26, 2700),
                        "none",
                        List.of("ridges and valleys"),
                        List.of("limestone towers", "caves and sinkholes", "coral terraces"), 0x80b8a8),
                new Region("Lowlands of Bintuni and Bomberai", "own; its woods as in Wikramanayake",
                        new Line(-2.1, 133, -3.2, 133).spots(),
                        "silt, clay and limestone",
                        new Climate(26.5, 27, 25.5, 3000),
                        "none",
                        List.of("flat plain", "mangroves"),
                        List.of("caves and sinkholes", "low rounded hills"), 0xa8cc94),
                new Region("Neck of the Bird's Head", "own; its woods as in Wikramanayake",
                        new Line(-3.2, 134.3).spots(),
                        "folded limestone",
                        new Climate(25, 25.5, 24, 3200),
                        "none",
                        List.of("long parallel ridges"),
                        List.of("lake basins", "caves and sinkholes"), 0x98b078),
                new Region("Snow and Star Mountains", "own; its woods as in Wikramanayake",
                        new Line(-4.2, 138).spots(),
                        "thick limestone and sandstone over old changed rock",
                        new Climate(18, 18, 17, 3800),
                        "ice cap; a little ice still",
                        List.of("sharp ridges and deep valleys", "high plateau"),
                        List.of("ice-carved peaks", "caves and sinkholes"), 0x90a0b0),
                new Region("Highlands of the east", "own; its woods as in Wikramanayake",
                        new Line(-6, 144).spots(),
                        "limestone, shale, granite and old volcanoes",
                        new Climate(20, 20, 18.5, 2700),
                        "small glaciers on the highest",
                        List.of("sharp ridges and deep valleys", "valley basins"),
                        List.of("volcanic cone", "caves and sinkholes", "ice-carved peaks"), 0x88a070));
    }

    private List<Region> second() {
        return List.of(
                new Region("Swamps and lowlands of the south", "own; its woods as in Wikramanayake",
                        new Line(-5.8, 139.5).spots(),
                        "silt, clay and peat; old gravel by the foot",
                        new Climate(27, 27, 25.5, 4000),
                        "none",
                        List.of("flat plain", "peat bogs", "mangroves"),
                        List.of("shallow lakes"), 0x9cc8a0),
                new Region("Dry plains of the Trans-Fly", "own; its woods as in Wikramanayake",
                        new Line(-8.3, 141.5, -9.075, 143.192).spots(),
                        "old clay and silt",
                        new Climate(27.5, 27.5, 25, 1700),
                        "none",
                        List.of("flat plain"),
                        List.of("shallow lakes", "mangroves", "tidal flats"), 0xd4d49c),
                new Region("Basins of the Mamberamo, Sepik and Ramu", "own; its woods as in Wikramanayake",
                        new Line(-3.2, 138.5, -4.2, 143).spots(),
                        "silt, clay and peat",
                        new Climate(27, 27, 26.5, 2600),
                        "none",
                        List.of("flat plain", "lakes"),
                        List.of("old river beds", "mangroves"), 0xb8d8a0),
                new Region("North coast ranges", "own; its woods as in Wikramanayake",
                        new Line(-2.95, 141, -4.9, 145.4).spots(),
                        "sandstone, limestone and old sea floor",
                        new Climate(26, 26, 25.5, 2500),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "coral terraces"), 0x88b07c),
                new Region("Huon peninsula and Finisterre range", "own; its woods as in Wikramanayake",
                        new Line(-6.1, 147).spots(),
                        "old lavas under thick limestone, still rising",
                        new Climate(23, 23, 21.5, 3300),
                        "small glaciers on the highest",
                        List.of("sharp ridges and deep valleys", "coral terraces"),
                        List.of("caves and sinkholes", "deep gorges"), 0xb8a880),
                new Region("Papuan peninsula", "own; its woods as in Wikramanayake",
                        new Line(-8.7, 147.5).spots(),
                        "changed rock and old sea floor; volcanoes in the northeast",
                        new Climate(24, 24.5, 22.5, 2600),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("volcanic cone", "small coastal plains", "mangroves"), 0x80a474));
    }

    private List<Region> third() {
        return List.of(
                new Region("Islands east of Papua", "own; its woods as in Wikramanayake",
                        new Line(-9.35, 150.25, -9.5, 150.65, -10.05, 151.1, -9.108, 152.758, -11.508, 153.442,
                                -10.675, 152.758, -8.558, 151.108).spots(),
                        "changed rock, granite, coral and young lavas",
                        new Climate(27, 27.5, 25.5, 3000),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("coral terraces", "volcanic cone"), 0x90b8a0),
                new Region("New Britain", "own; its woods as in Wikramanayake",
                        new Line(-5.6, 150.3, -5.65, 147.9).spots(),
                        "old lavas and limestone; young volcanoes on the north side",
                        new Climate(26, 26, 25.5, 4000),
                        "none",
                        List.of("sharp ridges and deep valleys", "volcanic cone"),
                        List.of("caldera", "caves and sinkholes"), 0xb88c78),
                new Region("New Ireland and Manus", "own; its woods as in Wikramanayake",
                        new Line(-3.6, 152.3, -2.1, 147, -2.55, 150.25).spots(),
                        "old lavas and limestone",
                        new Climate(27, 27, 26.5, 3300),
                        "none",
                        List.of("ridges and valleys"),
                        List.of("caves and sinkholes", "coral terraces"), 0xa8b890),
                new Region("Biak and Yapen", "own; its woods as in Wikramanayake",
                        new Line(-0.95, 136, -1.77, 136.2).spots(),
                        "coral limestone; changed rock on Yapen",
                        new Climate(27, 27, 26.5, 2900),
                        "none",
                        List.of("coral terraces", "ridges and valleys"),
                        List.of("caves and sinkholes"), 0xc0c49c),
                new Region("Aru islands", "own; its woods as in Wikramanayake",
                        new Line(-6.2, 134.4, -5.792, 134.325, -6.608, 134.308).spots(),
                        "clay and limestone, low",
                        new Climate(27.5, 27.5, 25.5, 2200),
                        "none",
                        List.of("flat plain", "mangroves"),
                        List.of("caves and sinkholes"), 0xb4d0ac));
    }
}
