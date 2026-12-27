package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the Maghreb. Ground, warmth, rain and ice are from general knowledge, and rough. */
record MaghrebRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Rif and Tell", "in common use",
                        new Line(35.9, 1, 35, -4.5).spots(),
                        "limestone, clay and sandstone",
                        new Climate(9, 11, 26, 650),
                        "small glaciers on the highest",
                        List.of("ridges and valleys", "sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "gullies in soft clay"), 0xaab87c),
                new Region("Plains and tableland of western Morocco", "in common use",
                        new Line(32.8, -7.5).spots(),
                        "clay, limestone and old slate",
                        new Climate(12, 13, 25.5, 350),
                        "none",
                        List.of("high plateau", "flat plain"),
                        List.of("beaches and sandbars"), 0xd3d9a1),
                new Region("High and Middle Atlas", "in common use",
                        new Line(32, -5.5).spots(),
                        "folded limestone, old lavas and granite",
                        new Climate(3, 6, 23, 550),
                        "small glaciers",
                        List.of("sharp ridges and deep valleys", "long parallel ridges"),
                        List.of("caves and sinkholes", "deep gorges", "volcanic cone"), 0xb4af74),
                new Region("Anti-Atlas and the Souss", "in common use",
                        new Line(30, -7.8).spots(),
                        "very old rock, limestone and quartzite",
                        new Climate(11, 13, 28, 200),
                        "none",
                        List.of("broad rounded ridges", "ridges and valleys"),
                        List.of("deep gorges", "river terraces"), 0xc4bb91),
                new Region("High plains of the salt lakes", "in common use",
                        new Line(34.2, -0.5).spots(),
                        "clay, gravel and salt",
                        new Climate(5, 8, 27, 300),
                        "none",
                        List.of("high plateau", "salt flats and lakes"),
                        List.of("shallow round hollows with grass", "dunes"), 0xd2c090),
                new Region("Saharan Atlas", "in common use",
                        new Line(33.6, 1.8).spots(),
                        "folded limestone and sandstone",
                        new Climate(5, 8, 27.5, 300),
                        "none",
                        List.of("long parallel ridges", "ridges and valleys"),
                        List.of("long ridges with one steep side"), 0xbfb688));
    }

    private List<Region> second() {
        return List.of(
                new Region("Aures and the ranges of Tunisia", "in common use",
                        new Line(35.5, 7.5).spots(),
                        "folded limestone and clay",
                        new Climate(6, 8.5, 27, 420),
                        "none",
                        List.of("long parallel ridges", "high plateau"),
                        List.of("deep gorges", "caves and sinkholes", "salt flats and lakes"), 0xbac38f),
                new Region("Low steppe and coast of eastern Tunisia", "in common use",
                        new Line(35.2, 10.3, 34.7, 11.2).spots(),
                        "clay, sand and gypsum",
                        new Climate(11.5, 13.5, 28, 280),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("lagoons behind sandbars", "salt flats and lakes", "beaches and sandbars"), 0xcfb58a));
    }
}
