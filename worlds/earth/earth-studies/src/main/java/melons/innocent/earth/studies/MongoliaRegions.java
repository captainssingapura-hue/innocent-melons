package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of Mongolia. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record MongoliaRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Khubsugul mountains", "Grubov; Ulambadrakh",
                        new Line(50.5, 100.5).spots(),
                        "limestone, granite and changed rock; young lavas in the east",
                        new Climate(-23.5, -22, 14.5, 330),
                        "ice cap",
                        List.of("ridges and valleys", "lake basins"),
                        List.of("ice-carved peaks", "lakes behind old ice"), 0x6c9c84),
                new Region("Khentey mountains", "Grubov; Ulambadrakh",
                        new Line(48.8, 109).spots(),
                        "granite, sandstone and shale",
                        new Climate(-24, -21.5, 15, 350),
                        "small glaciers on the highest",
                        List.of("broad rounded ridges", "wide valleys"),
                        List.of("ice-carved peaks", "bare granite"), 0x78a47c),
                new Region("Khangay mountains", "Grubov; Ulambadrakh",
                        new Line(47.7, 99.5).spots(),
                        "granite, sandstone and shale; young lavas in the valleys",
                        new Climate(-22, -20, 13.5, 320),
                        "ice cap on the highest",
                        List.of("broad rounded ridges", "wide valleys"),
                        List.of("lava flows", "ice-carved peaks", "volcanic cone"), 0x88a878),
                new Region("Hills of the Orkhon and Selenge", "Ulambadrakh; Mongolian Dauria in part in Grubov",
                        new Line(48.9, 104.8).spots(),
                        "granite, sandstone and lavas, with river gravel",
                        new Climate(-23, -20.5, 18.5, 290),
                        "none",
                        List.of("low rounded hills", "wide valleys"),
                        List.of("small volcanoes", "river terraces"), 0xa4b884),
                new Region("Hills of Mongolian Dauria", "Grubov; its line is ours",
                        new Line(49, 112).spots(),
                        "granite, lavas and sandstone",
                        new Climate(-24, -21.5, 18.5, 320),
                        "none",
                        List.of("low rounded hills", "wide valleys"),
                        List.of("shallow lakes"), 0xb0bc88),
                new Region("Khovd mountains", "Grubov",
                        new Line(49.6, 90.4).spots(),
                        "granite, shale and sandstone",
                        new Climate(-22, -20, 13, 230),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys", "lake basins"),
                        List.of("ice-carved peaks", "lakes behind old ice"), 0x90a4a8));
    }

    private List<Region> second() {
        return List.of(
                new Region("Mongolian Altay", "Grubov; Ulambadrakh",
                        new Line(47.6, 90.9).spots(),
                        "granite, shale and sandstone",
                        new Climate(-22, -18.5, 12.5, 230),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "flat tops cut by old weather", "fans of gravel at the "
                                + "foot"), 0xa09c98),
                new Region("Basin of the Great Lakes", "Grubov; Ulambadrakh",
                        new Line(48.8, 93.3, 46.3, 95.5).spots(),
                        "gravel, sand and lake clay; granite hills",
                        new Climate(-31, -23, 20, 130),
                        "none",
                        List.of("lake basins", "gravel plain"),
                        List.of("dunes", "salt lakes", "single low hills"), 0xd4c494),
                new Region("Valley of Lakes", "Grubov; with the Great Lakes in Ulambadrakh",
                        new Line(45.5, 101).spots(),
                        "gravel, sand and lake clay",
                        new Climate(-18.5, -17.5, 19.5, 140),
                        "none",
                        List.of("gravel plain", "lake basins"),
                        List.of("dunes", "salt lakes"), 0xdcd0a0),
                new Region("Gobi-Altay", "Grubov; Ulambadrakh",
                        new Line(45, 99).spots(),
                        "granite, changed rock, lavas and limestone",
                        new Climate(-18.5, -15, 17, 150),
                        "small glaciers on the highest",
                        List.of("long parallel ridges", "fans of gravel at the foot"),
                        List.of("deep gorges", "gravel plain"), 0xb49878),
                new Region("Dzungarian Gobi", "Grubov; Baruun Khuuray in Ulambadrakh",
                        new Line(45.4, 92.5).spots(),
                        "gravel and clay over soft rock",
                        new Climate(-19, -17.5, 22, 110),
                        "none",
                        List.of("gravel plain"),
                        List.of("single low hills", "dunes", "salt lakes"), 0xdcbc8c),
                new Region("Transaltay Gobi", "Grubov",
                        new Line(43.6, 98.8).spots(),
                        "gravel over soft red rock; granite hills",
                        new Climate(-15, -13, 24, 60),
                        "none",
                        List.of("gravel plain", "single low hills"),
                        List.of("gullies in soft clay", "flat tops with cliffs round them"), 0xd8a87c));
    }

    private List<Region> third() {
        return List.of(
                new Region("Alashan Gobi", "Grubov",
                        new Line(42.4, 103.4).spots(),
                        "gravel, sand and red clay",
                        new Climate(-14, -12.5, 25, 80),
                        "none",
                        List.of("gravel plain"),
                        List.of("dunes", "salt lakes"), 0xe0b488),
                new Region("East Gobi", "Grubov",
                        new Line(44, 108).spots(),
                        "red clay and sandstone, granite and lavas",
                        new Climate(-18, -14.5, 23.5, 115),
                        "none",
                        List.of("gravel plain", "low rounded hills"),
                        List.of("gullies in soft clay", "dunes", "flat tops with cliffs round them"), 0xdcc498),
                new Region("Middle Khalkha", "Grubov; Central Gobi in Ulambadrakh",
                        new Line(46.3, 107).spots(),
                        "granite, sandstone and old lavas",
                        new Climate(-20.5, -18, 20.5, 190),
                        "none",
                        List.of("high plain", "low rounded hills"),
                        List.of("bare granite", "salt lakes"), 0xccc894),
                new Region("Plains of eastern Mongolia", "Grubov; Khoit Kherulen in Ulambadrakh",
                        new Line(47.5, 113.5).spots(),
                        "clay, sand and sandstone; old lavas",
                        new Climate(-21, -18.5, 20.5, 240),
                        "none",
                        List.of("high plain"),
                        List.of("shallow lakes", "low rounded hills"), 0xc4d098),
                new Region("Dariganga lavas", "own; named in the national atlas",
                        new Line(45.4, 113.9).spots(),
                        "young lavas",
                        new Climate(-20, -19, 20, 220),
                        "none",
                        List.of("lava plateau", "small volcanoes"),
                        List.of("dunes"), 0xb88c70));
    }
}
