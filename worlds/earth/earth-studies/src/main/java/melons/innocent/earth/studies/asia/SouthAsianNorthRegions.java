package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the north of South Asia. Ground, warmth, rain and ice are from general knowledge, and rough. */
record SouthAsianNorthRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Hindu Kush and Kohistan", "textbooks of Pakistan; its line is ours",
                        new Line(35.6, 72.6).spots(),
                        "granite, changed rock and old lavas",
                        new Climate(-3, 0, 22, 600),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "deep gorges"), 0xafb97e),
                new Region("Karakoram and Ladakh", "textbooks of India; its line is ours",
                        new Line(34.7, 77, 35.9, 75).spots(),
                        "granite and changed rock",
                        new Climate(-10, -7, 18, 130),
                        "large glaciers; the longest of them still there",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "deep gorges", "dunes", "fans of gravel at the foot"), 0xc8c199),
                new Region("Western Himalaya and Kashmir", "textbooks of India",
                        new Line(33, 76.2).spots(),
                        "limestone, shale and granite",
                        new Climate(0, 5, 23, 1100),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys", "ridges and valleys"),
                        List.of("lake basins", "ice-carved peaks", "river terraces"), 0x83aa62),
                new Region("Kumaon and Nepal Himalaya", "textbooks of India; its line is ours",
                        new Line(28.6, 83.5).spots(),
                        "changed rock, granite and sandstone",
                        new Climate(8, 10, 23, 1700),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys", "ridges and valleys"),
                        List.of("ice-carved peaks", "deep gorges", "river terraces"), 0x69ae76),
                new Region("Eastern Himalaya", "textbooks of India",
                        new Line(27.3, 89.8).spots(),
                        "changed rock and granite",
                        new Climate(8, 9, 20, 2600),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "deep gorges", "lakes behind old ice"), 0x5fa85d),
                new Region("Potwar plateau and Salt Range", "textbooks of Pakistan",
                        new Line(33.2, 72.6).spots(),
                        "soft sandstone and clay under loess; salt and limestone in the range",
                        new Climate(10, 11.5, 31, 750),
                        "none",
                        List.of("high plain", "gullies in soft clay"),
                        List.of("long parallel ridges", "salt lakes"), 0xb4cd86));
    }

    private List<Region> second() {
        return List.of(
                new Region("Peshawar basin and Waziristan", "own; in the western hills of textbooks",
                        new Line(33, 70.8).spots(),
                        "folded limestone and sandstone; silt in the basins",
                        new Climate(8, 11, 32, 420),
                        "none",
                        List.of("long parallel ridges", "basins between mountains"),
                        List.of("gullies in soft clay", "fans of gravel at the foot"), 0xbac38f),
                new Region("Sulaiman and Kirthar ranges", "textbooks of Pakistan",
                        new Line(30.2, 68.9).spots(),
                        "folded limestone, sandstone and clay",
                        new Climate(4, 15, 30, 240),
                        "none",
                        List.of("long parallel ridges"),
                        List.of("deep gorges", "gullies in soft clay", "fans of gravel at the foot"), 0xbaa07e),
                new Region("Plateau and basins of Balochistan", "textbooks of Pakistan",
                        new Line(28.6, 64.8).spots(),
                        "gravel, sand and silt; old lavas in the north",
                        new Climate(4, 11, 32, 110),
                        "none",
                        List.of("high plateau", "basins between mountains"),
                        List.of("salt lakes", "dunes", "volcanic cone"), 0xdacba3),
                new Region("Makran", "textbooks of Pakistan, in Balochistan",
                        new Line(26.2, 64.2).spots(),
                        "folded clay and sandstone",
                        new Climate(16, 19, 32, 130),
                        "none",
                        List.of("long parallel ridges", "gullies in soft clay"),
                        List.of("mud volcanoes", "coastal cliffs"), 0xbfa687),
                new Region("Plain of the Punjab", "textbooks of Pakistan and India",
                        new Line(30.8, 73.2).spots(),
                        "river silt and sand",
                        new Climate(11.5, 13, 33, 420),
                        "none",
                        List.of("flat plain"),
                        List.of("river terraces", "dunes"), 0xd2d192),
                new Region("Plain of the lower Indus", "textbooks of Pakistan",
                        new Line(26.8, 68.2).spots(),
                        "river silt and clay",
                        new Climate(15, 19, 33, 140),
                        "none",
                        List.of("flat plain", "old river beds"),
                        List.of("river delta", "salt lakes"), 0xdcd4a8));
    }

    private List<Region> third() {
        return List.of(
                new Region("Thar", "textbooks of India and Pakistan",
                        new Line(27, 71.5).spots(),
                        "wind-blown sand over sandstone and old lavas",
                        new Climate(13, 18, 33, 230),
                        "none",
                        List.of("dunes"),
                        List.of("salt lakes", "bare rock hills"), 0xd0b28c),
                new Region("Aravalli hills", "textbooks of India",
                        new Line(25.6, 74.1).spots(),
                        "old folded quartzite, marble and granite",
                        new Climate(15, 17, 29, 620),
                        "none",
                        List.of("long parallel ridges", "low rounded hills"),
                        List.of("bare granite", "lake basins"), 0xabbc83),
                new Region("Plain of the upper and middle Ganges", "textbooks of India",
                        new Line(26.8, 81).spots(),
                        "river silt and clay",
                        new Climate(14, 17, 30, 1000),
                        "none",
                        List.of("flat plain", "river flood plain"),
                        List.of("old river beds", "river fans"), 0x9cc776),
                new Region("Bengal plain and delta", "textbooks of India",
                        new Line(23.6, 89.6, 22.258, 91.125, 22.508, 91.475, 22.358, 91.042).spots(),
                        "river silt and clay",
                        new Climate(17, 19.5, 29, 1900),
                        "none",
                        List.of("river delta", "river flood plain"),
                        List.of("swamps", "shallow lakes"), 0x6ec475),
                new Region("Assam valley", "textbooks of India",
                        new Line(26.6, 92.8).spots(),
                        "river silt and sand",
                        new Climate(16.5, 17.5, 28.5, 2100),
                        "none",
                        List.of("river flood plain"),
                        List.of("river terraces", "swamps", "single low hills"), 0x7bc991),
                new Region("Meghalaya plateau", "textbooks of India",
                        new Line(25.5, 91.4).spots(),
                        "granite and changed rock; sandstone and limestone in the south",
                        new Climate(10, 17, 23, 4500),
                        "none",
                        List.of("plateau cut by rivers", "low rounded hills"),
                        List.of("caves and sinkholes", "deep gorges"), 0x6cbf61));
    }
}
