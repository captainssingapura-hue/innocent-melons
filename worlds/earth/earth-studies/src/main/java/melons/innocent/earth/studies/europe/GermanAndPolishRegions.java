package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Germany, Bohemia and Poland. Ground, warmth, rain and ice are from general knowledge, and rough. */
record GermanAndPolishRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Vosges and Black Forest", "in common use",
                        new Line(48.1, 6.95, 48.2, 8.25, 49.4, 7.6).spots(),
                        "granite and red sandstone",
                        new Climate(-1, 0, 16.5, 1200),
                        "small glaciers",
                        List.of("broad rounded ridges"),
                        List.of("ice-carved peaks", "wide valleys cut by ice"), 0x75ac64),
                new Region("Plain of the upper Rhine", "in common use",
                        new Line(48.7, 7.95, 49.6, 8.35).spots(),
                        "river gravel and loess",
                        new Climate(1.5, 2, 20, 650),
                        "none",
                        List.of("flat plain"),
                        List.of("small volcanoes", "river terraces"), 0xbfcf89),
                new Region("Scarplands of Swabia and Franconia", "in common use",
                        new Line(49.3, 10.3).spots(),
                        "limestone, clay and sandstone",
                        new Climate(-1, 0.5, 18.5, 700),
                        "none",
                        List.of("long ridges with one steep side", "high plain"),
                        List.of("caves and sinkholes", "hollows made by a fall from the sky"), 0xa2be86),
                new Region("Foreland of the Alps", "in common use",
                        new Line(48.1, 11.5, 46.9, 7.5).spots(),
                        "river gravel and stones left by ice over soft sandstone",
                        new Climate(-1.5, 0, 18, 950),
                        "glaciers from the Alps",
                        List.of("high plain", "low mounds left by ice"),
                        List.of("lakes behind old ice", "gravel plain"), 0xa6c572),
                new Region("Slate mountains of the Rhine and Ardennes", "in common use",
                        new Line(50.4, 7.7, 50.1, 5.4).spots(),
                        "slate and sandstone; young lavas in the Eifel",
                        new Climate(0.5, 1.5, 17, 850),
                        "none",
                        List.of("high plateau", "deep gorges"),
                        List.of("craters with lakes", "river terraces"), 0x96b87b),
                new Region("Uplands of Hesse, Thuringia and the Harz", "in common use",
                        new Line(51.3, 9.8).spots(),
                        "red sandstone, limestone and old lavas; granite in the Harz",
                        new Climate(-0.5, 0.5, 17.5, 700),
                        "none, but at the Harz",
                        List.of("low rounded hills", "ridges and valleys"),
                        List.of("caves and sinkholes", "volcanic cone"), 0xa8b475));
    }

    private List<Region> second() {
        return List.of(
                new Region("Bohemian basin and highlands", "in common use",
                        new Line(49.5, 14.8).spots(),
                        "granite and changed rock; sandstone in the north",
                        new Climate(-2.5, -1, 18, 580),
                        "none",
                        List.of("high plain", "low rounded hills"),
                        List.of("rounded domes of bare rock", "deep gorges"), 0xc5d08c),
                new Region("Ore Mountains and Sudetes", "in common use",
                        new Line(50.6, 13.3, 50.55, 16.4).spots(),
                        "granite, changed rock and sandstone",
                        new Climate(-3.5, -2, 16, 850),
                        "small glaciers on the highest",
                        List.of("broad rounded ridges"),
                        List.of("towers and walls of sandstone", "ice-carved peaks"), 0x95bb81),
                new Region("Plain of northern Germany, left by older ice", "the old and young ice in common use",
                        new Line(52.7, 9, 51.7, 13).spots(),
                        "sand, clay and peat",
                        new Climate(1, 2, 18, 650),
                        "an older ice sheet; before the edge of the last",
                        List.of("flat plain"),
                        List.of("bogs", "dunes", "loess"), 0xc7ca7d),
                new Region("Lake plain of the Baltic, left by the last ice", "in common use; the lake lands of "
                                + "Kondracki",
                        new Line(53.7, 13, 53.6, 17.5, 54.458, 11.142).spots(),
                        "clay and stones left by ice, sand",
                        new Climate(-3, 1.5, 17.8, 600),
                        "ice sheet",
                        List.of("low mounds left by ice", "lakes behind old ice"),
                        List.of("gravel plain", "beaches and sandbars", "coastal cliffs"), 0xc0d291),
                new Region("Plains of middle Poland", "the central lowlands of Kondracki",
                        new Line(51.9, 19.5, 52.6, 21.8).spots(),
                        "sand and clay left by older ice",
                        new Climate(-3.5, -1.5, 18.8, 550),
                        "an older ice sheet",
                        List.of("flat plain"),
                        List.of("dunes", "wide old valleys of melted ice"), 0xccce87),
                new Region("Uplands and basins of southern Poland", "the uplands of Kondracki",
                        new Line(50.6, 20.4).spots(),
                        "limestone, loess and sandstone",
                        new Climate(-3.5, -2, 18.5, 620),
                        "an older ice sheet",
                        List.of("low rounded hills", "high plain"),
                        List.of("caves and sinkholes", "gullies in soft clay"), 0xc1cf8a));
    }
}
