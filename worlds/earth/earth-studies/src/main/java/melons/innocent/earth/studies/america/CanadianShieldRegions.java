package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the Canadian Shield and the lands round it. Ground, warmth, rain and ice are from general
 * knowledge, and rough.
 */
record CanadianShieldRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Uplands of the Great Bear and Great Slave lakes", "the Bear and Slave uplands of Bostock",
                        new Line(65, -112).spots(),
                        "granite and very old rock scraped by ice",
                        new Climate(-29, -25, 14.5, 270),
                        "ice sheet",
                        List.of("low rounded hills", "lakes behind old ice", "bare rock"),
                        List.of("frozen ground in patterns", "long ridges of gravel"), 0xd5c997),
                new Region("Barren lands of the Kazan and the Thelon", "the Kazan region of Bostock",
                        new Line(62.5, -101).spots(),
                        "granite and very old rock under stones left by ice",
                        new Climate(-31, -27, 12, 260),
                        "the middle of the ice sheet",
                        List.of("low rounded hills", "lakes behind old ice"),
                        List.of("frozen ground in patterns", "long ridges of gravel", "long hills shaped by "
                                + "ice"), 0xdadaa4),
                new Region("Arctic plains of the Back River, Boothia and Melville", "after Bostock",
                        new Line(67.3, -97, 67.5, -84, 71.3, -94.7, 69.775, -91.492).spots(),
                        "very old rock and sea clay",
                        new Climate(-33, -33, 8.5, 180),
                        "ice sheet",
                        List.of("flat plain", "low rounded hills"),
                        List.of("frozen ground in patterns", "lakes behind old ice", "thick ice in the "
                                + "ground", "land still rising from the sea"), 0x87a899),
                new Region("Uplands of the Churchill and the Nelson", "after Bostock",
                        new Line(56, -100).spots(),
                        "granite and very old rock scraped by ice",
                        new Climate(-25, -19.5, 16.5, 460),
                        "ice sheet",
                        List.of("low rounded hills", "lakes behind old ice"),
                        List.of("bogs", "frozen ground in patterns"), 0xcdd497),
                new Region("Lowland of Hudson Bay", "after Bostock",
                        new Line(55, -86, 53, -81.3, 53.308, -80.025).spots(),
                        "sea clay and peat over flat limestone",
                        new Climate(-25.5, -19, 13.5, 520),
                        "ice sheet",
                        List.of("flat plain", "bogs"),
                        List.of("frozen ground in patterns", "land still rising from the sea", "river "
                                + "mouths"), 0xcecd88),
                new Region("Uplands from Lake Winnipeg to the Abitibi", "the Severn and Abitibi uplands of Bostock",
                        new Line(50.8, -91, 48.8, -82).spots(),
                        "granite and old lavas under clay and stones left by ice",
                        new Climate(-22, -11.5, 17.5, 700),
                        "ice sheet",
                        List.of("low rounded hills", "lakes behind old ice"),
                        List.of("bogs", "bare rock"), 0xbace88));
    }

    private List<Region> second() {
        return List.of(
                new Region("Laurentian highlands", "after Bostock",
                        new Line(48.5, -73, 51, -63).spots(),
                        "granite and changed rock",
                        new Climate(-21, -9.5, 16.5, 1000),
                        "ice sheet",
                        List.of("low rounded hills", "lakes behind old ice"),
                        List.of("wide valleys", "long lakes in deep valleys", "bogs"), 0x95cf89),
                new Region("Lake plateau of Quebec and Labrador", "after Bostock",
                        new Line(54.5, -70, 56.542, -79.208, 56.342, -78.742, 52.008, -79.375, 56.875, -79.825,
                                57.142, -76.708).spots(),
                        "granite and very old folded rock",
                        new Climate(-23, -18, 13, 780),
                        "the middle of the ice sheet",
                        List.of("low rounded hills", "lakes behind old ice", "bogs"),
                        List.of("long ridges of gravel", "frozen ground in patterns"), 0xb9c878),
                new Region("Plateau of northern Ungava", "after Bostock",
                        new Line(60.3, -74.5, 63.408, -78.392, 60.492, -68.192, 59.825, -80.008, 62.658, -74.175,
                                60.758, -78.558).spots(),
                        "granite and very old rock scraped by ice",
                        new Climate(-25, -24, 10.5, 420),
                        "ice sheet",
                        List.of("low rounded hills", "bare rock"),
                        List.of("frozen ground in patterns", "a round lake in a hollow made by a fall from the "
                                + "sky"), 0x83a592),
                new Region("Torngat mountains and the Labrador coast", "after Bostock",
                        new Line(58.9, -64, 56.592, -61.875, 57.508, -61.875).spots(),
                        "very old changed rock",
                        new Climate(-20, -17, 8, 750),
                        "ice sheet; a few small glaciers still",
                        List.of("sharp ridges and deep valleys", "fjords"),
                        List.of("ice-carved peaks", "wide valleys cut by ice", "frozen ground in patterns"), 0x618662),
                new Region("Lowlands of the Saint Lawrence and southern Ontario", "after Bostock",
                        new Line(43.4, -80.7, 45.7, -73.3).spots(),
                        "sea and lake clay over flat limestone",
                        new Climate(-12.5, -4, 20.5, 950),
                        "ice sheet",
                        List.of("flat plain", "low mounds left by ice"),
                        List.of("long limestone scarp", "hills standing alone"), 0x9fca7e),
                new Region("Appalachian uplands of Gaspe and New Brunswick", "after Bostock",
                        new Line(48.7, -66, 46.5, -66, 47.825, -64.608).spots(),
                        "folded slate and sandstone",
                        new Climate(-12.5, -7.5, 17.5, 1050),
                        "ice sheet",
                        List.of("low rounded hills", "high plateau"),
                        List.of("coastal cliffs", "wide valleys"), 0x8fce88));
    }

    private List<Region> third() {
        return List.of(
                new Region("Nova Scotia and Prince Edward Island", "after Bostock",
                        new Line(45, -63.3, 46.4, -63.3, 46.4, -60.8).spots(),
                        "granite, slate and red sandstone",
                        new Climate(-7.5, -4, 18.5, 1250),
                        "ice sheet",
                        List.of("low rounded hills", "flat plain"),
                        List.of("coastal cliffs", "beaches and sandbars", "long hills shaped by ice"), 0x81c167),
                new Region("Newfoundland and Anticosti", "after Bostock",
                        new Line(48.8, -56.3, 49.5, -63, 48.575, -59.025, 49.675, -54.142, 47.542, -54.208).spots(),
                        "granite, slate and old deep-sea rock; limestone on Anticosti",
                        new Climate(-10, -4, 15.5, 1200),
                        "ice sheet",
                        List.of("low rounded hills", "bogs"),
                        List.of("fjords", "coastal cliffs", "lakes behind old ice"), 0x7fc97c));
    }
}
