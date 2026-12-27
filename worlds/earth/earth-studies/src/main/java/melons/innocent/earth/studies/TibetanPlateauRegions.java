package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the Tibetan plateau. Ground, warmth, rain and ice are from general knowledge, and rough. */
record TibetanPlateauRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Qilian and Altun mountains", "Li; Qilian with eastern Qinghai in Zheng",
                        new Line(38.4, 99).spots(),
                        "old changed rock, granite, sandstone and slate, in long ranges",
                        new Climate(-17, -11, 12, 330),
                        "glaciers, and many small ones today",
                        List.of("sharp ridges and deep valleys", "ice-carved peaks", "valley basins",
                                "gravel fans"),
                        List.of(), 0x8f9c8c),
                new Region("Qinghai lake and Huangshui valleys", "Zheng, with Qilian; Li joins it with Qaidam",
                        new Line(36.5, 100.9).spots(),
                        "loess and red beds in the valleys, granite and slate between",
                        new Climate(-13, -6, 15, 380),
                        "none in the valleys",
                        List.of("valley basins", "river terraces", "ridges and valleys"),
                        List.of("dunes", "gullies in soft sandstone"), 0xa8c4b0),
                new Region("Qaidam basin", "Zheng; with Huangshui in Li",
                        new Line(37.2, 94.5).spots(),
                        "salt and lake clay in the middle, gravel and blown sand round it",
                        new Climate(-13, -10, 16.5, 60),
                        "none in the basin",
                        List.of("salt lakes", "gravel fans", "flat plain"),
                        List.of("ridges cut by the wind", "dunes"), 0xe0b890),
                new Region("Kunlun mountains", "Li, Zheng",
                        new Line(36, 83).spots(),
                        "granite and old changed rock, slate",
                        new Climate(-19, -12, 8, 120),
                        "glaciers, large ones in the west, and many today",
                        List.of("ice-carved peaks", "sharp ridges and deep valleys", "high plateau"),
                        List.of("small volcanoes"), 0x9a92a8),
                new Region("Karakoram and eastern Pamir", "Li, for the Karakoram",
                        new Line(37.2, 75.4).spots(),
                        "granite, gneiss, limestone and slate",
                        new Climate(-14, -11, 14, 90),
                        "glaciers, very long ones, and today's are among the longest",
                        List.of("ice-carved peaks", "deep gorges", "valley basins"),
                        List.of(), 0x7c8ca4),
                new Region("Qiangtang lake basins", "Li, Zheng",
                        new Line(33.2, 86.5).spots(),
                        "sandstone, slate and limestone, worn level, lake clay between",
                        new Climate(-15, -10, 10, 200),
                        "glaciers on the highest tops; frozen ground",
                        List.of("high plateau", "lake basins", "low rounded hills"),
                        List.of("small volcanoes"), 0xc4b4d0));
    }

    private List<Region> second() {
        return List.of(
                new Region("Headwaters of southern Qinghai", "Zheng; with Golog and Nagqu in Li",
                        new Line(34.4, 94).spots(),
                        "sandstone and slate, worn level, gravel and silt in broad valleys",
                        new Climate(-18, -15, 7.5, 320),
                        "glaciers on the highest tops; frozen ground throughout",
                        List.of("high plateau", "wide wet valleys", "low rounded hills"),
                        List.of("dunes"), 0xb0c0bc),
                new Region("Golog and Nagqu hilly plateau", "Zheng; with the headwaters in Li",
                        new Line(33.4, 100).spots(),
                        "sandstone and slate; peat round Zoige",
                        new Climate(-14, -9, 9.5, 580),
                        "glaciers on the highest tops; frozen ground in patches",
                        List.of("low rounded hills", "wide wet valleys", "high plateau"),
                        List.of("ice-carved peaks"), 0x9cb894),
                new Region("Ngari mountains", "Zheng",
                        new Line(32.6, 80).spots(),
                        "granite, sandstone and old sea bed; lake clay deeply cut",
                        new Climate(-13, -8, 13.5, 90),
                        "glaciers, and some today",
                        List.of("ridges and valleys", "lake basins"),
                        List.of("gullies in soft clay"), 0xc8a890),
                new Region("Southern Tibet valleys", "Zheng",
                        new Line(29.4, 89.5).spots(),
                        "granite north of the Yarlung Tsangpo, slate and sandstone south of it, sand and gravel by it",
                        new Climate(-9, -1, 14, 380),
                        "glaciers on the highest tops, and some today",
                        List.of("valley basins", "ridges and valleys", "lake basins"),
                        List.of("deep gorges", "dunes"), 0xd4bc98),
                new Region("Himalaya", "Li",
                        new Line(28.1, 87.3).spots(),
                        "gneiss and granite, old sea bed on the north side",
                        new Climate(-10, -2, 10.5, 450),
                        "glaciers, large ones, and many today",
                        List.of("ice-carved peaks", "sharp ridges and deep valleys", "deep gorges"),
                        List.of(), 0x8898b8),
                new Region("Southern slopes of the eastern Himalaya", "own",
                        new Line(28.2, 94.8).spots(),
                        "gneiss, granite and slate, rising very fast",
                        new Climate(3, 15, 24, 2800),
                        "glaciers on the highest tops, and today",
                        List.of("sharp ridges and deep valleys", "deep gorges"),
                        List.of(), 0x6ca47c));
    }
}
