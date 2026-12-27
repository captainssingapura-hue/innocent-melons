package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the inner lowlands and the Ozarks. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record InteriorLowlandRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Superior upland", "after Fenneman",
                        new Line(47.6, -92, 45.8, -90).spots(),
                        "old lavas, granite and iron ore under stones left by ice",
                        new Climate(-12, -3.5, 18.5, 760),
                        "ice sheet",
                        List.of("low rounded hills", "lakes behind old ice"),
                        List.of("bogs", "long ridges with one steep side"), 0xb3cd85),
                new Region("Lake plains of the last ice in the west", "the Western Lake part of Fenneman's "
                                + "Central Lowland",
                        new Line(45, -96, 42.8, -93.8).spots(),
                        "clay and stones left by ice; clay of a great old lake",
                        new Climate(-10, 1, 22, 680),
                        "ice sheet",
                        List.of("low mounds left by ice", "flat plain"),
                        List.of("lakes behind old ice", "shallow lakes"), 0xb6d495),
                new Region("Driftless hills", "the Wisconsin Driftless part of Fenneman",
                        new Line(43.6, -90.8).spots(),
                        "flat limestone and sandstone",
                        new Climate(-7.5, 2.5, 22, 880),
                        "left out by the ice sheet",
                        List.of("low rounded hills", "wide valleys"),
                        List.of("caves and sinkholes", "pillars of sandstone"), 0xaec674),
                new Region("Lake plains of the last ice in the east", "the Eastern Lake part of Fenneman's "
                                + "Central Lowland",
                        new Line(41.8, -87, 43.3, -84.8, 40.9, -84.5).spots(),
                        "clay and stones left by ice, lake clay and sand",
                        new Climate(-4.5, 3.5, 22.5, 900),
                        "ice sheet",
                        List.of("flat plain", "low mounds left by ice"),
                        List.of("lakes behind old ice", "beaches and sandbars", "dunes"), 0xa2ce87),
                new Region("Plains of older ice", "the Dissected Till Plains and Till Plains of Fenneman",
                        new Line(40.5, -95, 39, -89).spots(),
                        "clay of older ice under blown silt",
                        new Climate(-4, 5, 25, 900),
                        "an older ice sheet",
                        List.of("low rounded hills", "flat plain"),
                        List.of("loess", "wide valleys"), 0xa8c97a),
                new Region("Osage plains", "after Fenneman",
                        new Line(36.2, -97, 33, -98.7).spots(),
                        "clay, limestone and sandstone",
                        new Climate(2.5, 15, 27.5, 850),
                        "none",
                        List.of("low rounded hills", "long scarps in steps"),
                        List.of("flat plain"), 0xaacc82));
    }

    private List<Region> second() {
        return List.of(
                new Region("Ozark plateaus", "after Fenneman",
                        new Line(37, -92.3).spots(),
                        "flat limestone round old granite",
                        new Climate(0.5, 13, 25, 1130),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("caves and sinkholes", "wide valleys"), 0x86cd85),
                new Region("Ouachita mountains and the Arkansas valley", "after Fenneman",
                        new Line(34.7, -94).spots(),
                        "folded sandstone and shale",
                        new Climate(4, 15.5, 27, 1300),
                        "none",
                        List.of("long parallel ridges", "ridges and valleys"),
                        List.of("hills with flat tops"), 0x6ca75b),
                new Region("Interior low plateaus", "after Fenneman",
                        new Line(37, -86.5).spots(),
                        "flat limestone and sandstone",
                        new Climate(2, 14, 25.5, 1230),
                        "none",
                        List.of("plateau cut by rivers", "caves and sinkholes"),
                        List.of("low rounded hills", "long scarps in steps"), 0x7bc97b));
    }
}
