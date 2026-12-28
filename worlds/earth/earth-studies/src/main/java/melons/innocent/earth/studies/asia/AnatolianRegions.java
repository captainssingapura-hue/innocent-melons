package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Anatolia. Ground, warmth, rain and ice are from general knowledge, and rough. */
record AnatolianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Coast and mountains of the Black Sea", "the Northern Anatolia of the book",
                        new Line(40.5, 39.4, 41.5, 34, 40.8, 36.7).spots(),
                        "old lavas, limestone and sandstone",
                        new Climate(0, 5, 21, 900),
                        "small glaciers in the east; a few still",
                        List.of("ridges and valleys", "sharp ridges and deep valleys"),
                        List.of("deep gorges", "ice-carved peaks", "coastal cliffs"), 0x93b474),
                new Region("Marmara and Thrace", "own",
                        new Line(41.2, 27.3, 40.35, 27.9, 40.7, 30.4, 40.175, 25.908, 40.458, 25.592).spots(),
                        "sandstone, clay and limestone",
                        new Climate(3, 6, 24, 650),
                        "none",
                        List.of("low rounded hills", "flat plain"),
                        List.of("lakes in sunken blocks"), 0xb9d496),
                new Region("Aegean ranges and valleys", "the Western Anatolia of the book",
                        new Line(38.6, 28.2, 36.825, 27.125, 37.575, 26.092).spots(),
                        "changed rock and limestone; silt in the valleys",
                        new Climate(5, 10, 27, 650),
                        "none",
                        List.of("long parallel ridges", "wide valleys"),
                        List.of("hot springs", "small volcanoes", "terraces of white lime"), 0xb0b270),
                new Region("Plateau of central Anatolia", "the Central Anatolia of the book",
                        new Line(38.9, 33, 39.3, 36.4).spots(),
                        "lake clay, limestone and ash",
                        new Climate(-2, 0, 22.5, 380),
                        "none, but on the highest volcanoes",
                        List.of("high plateau", "lake basins"),
                        List.of("volcanic cone", "salt lakes", "gullies in soft clay"), 0xd4d699),
                new Region("Taurus", "the Mediterranean Anatolia of the book",
                        new Line(37.2, 30.6, 36.8, 32.4, 38, 36.9).spots(),
                        "folded limestone",
                        new Climate(2, 8, 24, 800),
                        "small glaciers; a few still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "hollows with flat floors", "deep gorges"), 0x9fb371),
                new Region("Plains of Cilicia", "the Mediterranean Anatolia of the book",
                        new Line(37, 35.5).spots(),
                        "river silt",
                        new Climate(9, 10, 28, 700),
                        "none",
                        List.of("flat plain", "river delta"),
                        List.of("lagoons behind sandbars"), 0xbace88));
    }

    private List<Region> second() {
        return List.of(
                new Region("High land of eastern Anatolia", "the Eastern Anatolia of the book",
                        new Line(39.6, 42).spots(),
                        "lavas, ash and lake clay",
                        new Climate(-11, -4, 20, 500),
                        "glaciers on the highest",
                        List.of("high plateau", "lava plateau"),
                        List.of("volcanic cone", "lake basins", "deep gorges"), 0xc7d69b),
                new Region("Eastern Taurus", "the Eastern and South-eastern Anatolia of the book",
                        new Line(38.2, 40.4, 37.7, 43).spots(),
                        "changed rock, limestone and lavas",
                        new Climate(-4, 1, 26, 800),
                        "small glaciers; a few still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("deep gorges", "ice-carved peaks", "landslide lakes"), 0xa2b06b),
                new Region("Cyprus", "own",
                        new Line(35, 33.1).spots(),
                        "dark deep-sea rock in the south; limestone and clay",
                        new Climate(9, 11, 28, 450),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("sharp ridges and deep valleys", "coastal cliffs"), 0xced497));
    }
}
