package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of West Antarctica and the Transantarctic Mountains. Ground, warmth, rain and ice are from general
 * knowledge, and rough.
 */
record WestAntarcticRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Transantarctic Mountains", "in common use",
                        new Line(-75, 162, -85.1, 185, -86.3, 220, -83.7, 304, -73.408, 169.708).spots(),
                        "flat sandstone and dark sills on granite",
                        new Climate(-9, -26, -33, 150),
                        "ice sheet, still; a few dry valleys bare",
                        List.of("tilted block", "sharp ridges and deep valleys"),
                        List.of("glaciers", "dry valleys without ice", "flat tops with cliffs round them"), 0x7fa29e),
                new Region("Ice beyond the pole", "in common use",
                        new Line(-88, 240).spots(),
                        "ice, near three kilometres thick, on old rock",
                        new Climate(-28, -52, -60, 70),
                        "ice sheet, still",
                        List.of("domes and plains of ice"),
                        List.of("flat tops with cliffs round them"), 0xa5b7be),
                new Region("Shelf of the Ross Sea", "in common use",
                        new Line(-81, 185).spots(),
                        "floating ice on the sea; young lavas on Ross Island",
                        new Climate(-8, -28, -37, 120),
                        "ice shelf, still",
                        List.of("floating shelves of ice"),
                        List.of("ice cliffs at the sea", "volcanic cone", "rises of ice over ground"), 0x8caca2),
                new Region("Marie Byrd Land", "in common use",
                        new Line(-76.8, 225).spots(),
                        "ice, with young lavas standing out of it",
                        new Climate(-8, -20, -27, 350),
                        "ice sheet, still",
                        List.of("domes and plains of ice", "volcanic cone"),
                        List.of("floating shelves of ice", "peaks standing out of ice"), 0x89a99c),
                new Region("Ice sheet of West Antarctica", "in common use",
                        new Line(-80, 245, -73.025, 254.958).spots(),
                        "ice on ground far below the sea",
                        new Climate(-14, -28, -36, 200),
                        "ice sheet, still",
                        List.of("domes and plains of ice"),
                        List.of("ice streams", "peaks standing out of ice"), 0x8bab9f),
                new Region("Ellsworth Mountains", "in common use",
                        new Line(-78.6, 274.7).spots(),
                        "folded limestone, sandstone and quartzite",
                        new Climate(-18, -28, -36, 150),
                        "ice sheet, still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("glaciers", "peaks standing out of ice"), 0x7fa29e));
    }

    private List<Region> second() {
        return List.of(
                new Region("Shelves of Ronne and Filchner", "in common use",
                        new Line(-79, 295, -79.5, 312).spots(),
                        "floating ice on the sea",
                        new Climate(-9, -24, -31, 180),
                        "ice shelf, still",
                        List.of("floating shelves of ice"),
                        List.of("rises of ice over ground", "ice cliffs at the sea"), 0x9cb6b7),
                new Region("Ice slope of Coats Land", "in common use",
                        new Line(-78.8, 334).spots(),
                        "ice on old rock",
                        new Climate(-8, -21, -28, 180),
                        "ice sheet, still",
                        List.of("domes and plains of ice"),
                        List.of("ice cliffs at the sea", "peaks standing out of ice"), 0x87a899),
                new Region("Antarctic Peninsula", "in common use",
                        new Line(-66, 296, -71, 290, -72.5, 297, -64.15, 302.25, -66.742, 292.075, -64.358, 296.525,
                                -69.808, 284.875, -63.208, 304.175, -64.192, 297.758, -65.575, 294.275,
                                -64.508, 302.708, -63.058, 303.542, -66.158, 293.308, -63.742, 299.292,
                                -63.842, 302.608, -66.808, 292.575, -64.842, 296.592).spots(),
                        "granite, old lavas and slate",
                        new Climate(0, -5, -11, 700),
                        "ice cap, still",
                        List.of("sharp ridges and deep valleys", "glaciers"),
                        List.of("floating shelves of ice", "fjords", "ice cliffs at the sea"), 0xd4dfea),
                new Region("Southern Shetland and Orkney islands", "in common use",
                        new Line(-62, 301.7, -62.658, 299.642, -60.6, 314.5, -61.15, 304.85, -62.958, 297.525,
                                -62.392, 300.475, -62.475, 300.192, -63.308, 297.825).spots(),
                        "old and young lavas; changed rock",
                        new Climate(1.5, -2, -6, 700),
                        "ice caps, still",
                        List.of("domes and plains of ice", "sharp ridges and deep valleys"),
                        List.of("volcanic cone", "beaches and sandbars", "frozen ground sorted into rings"), 0x618662));
    }
}
