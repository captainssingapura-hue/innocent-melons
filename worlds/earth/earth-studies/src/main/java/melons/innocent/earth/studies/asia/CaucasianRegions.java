package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the Caucasus. Ground, warmth, rain and ice are from general knowledge, and rough. */
record CaucasianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Plain of the Kuban and Kuma", "in common use, as Ciscaucasia",
                        new Line(45.5, 40, 44.4, 45.6, 45.2, 42, 45.542, 37.658).spots(),
                        "loess, clay and sand",
                        new Climate(-4, -2, 24, 480),
                        "none",
                        List.of("flat plain"),
                        List.of("river terraces", "dunes", "salt flats and lakes"), 0xcfcb89),
                new Region("Northern slopes of the Greater Caucasus", "in common use; its line is ours",
                        new Line(43.5, 42.3, 42.2, 47).spots(),
                        "limestone, shale and granite",
                        new Climate(-4, -1, 19, 750),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys", "long ridges with one steep side"),
                        List.of("ice-carved peaks", "deep gorges", "volcanic cone"), 0xa1b779),
                new Region("Southern slopes of the Greater Caucasus", "in common use; its line is ours",
                        new Line(42.8, 42.4, 42.25, 45).spots(),
                        "shale, limestone and granite",
                        new Climate(-2, 4, 20, 1600),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "caves and sinkholes", "deep gorges"), 0x6fb182),
                new Region("Colchis", "in common use",
                        new Line(42.25, 42.1).spots(),
                        "river silt and peat",
                        new Climate(5, 6, 23.5, 1700),
                        "none",
                        List.of("flat plain"),
                        List.of("swamps", "low rounded hills"), 0x6cbf61),
                new Region("Plains of the Kura", "in common use",
                        new Line(40.6, 47.2, 39.5, 48.5).spots(),
                        "river silt, clay and gravel",
                        new Climate(1.5, 4, 27, 330),
                        "none",
                        List.of("flat plain"),
                        List.of("dry bare hills", "mud volcanoes", "gullies in soft clay"), 0xd6d59b),
                new Region("Lesser Caucasus", "in common use",
                        new Line(41, 44.6, 39.9, 46.2).spots(),
                        "old lavas and limestone",
                        new Climate(-4, -1, 19, 600),
                        "small glaciers on the highest",
                        List.of("ridges and valleys", "sharp ridges and deep valleys"),
                        List.of("deep gorges", "caves and sinkholes"), 0xb1b678));
    }

    private List<Region> second() {
        return List.of(
                new Region("Lava high land of Armenia and Javakheti", "in common use, as the Armenian highland",
                        new Line(40.35, 44.1, 41.35, 43.65, 39.7, 45.7).spots(),
                        "young lavas and ash",
                        new Climate(-9, -5, 18, 520),
                        "glaciers on the highest",
                        List.of("lava plateau", "volcanic cone"),
                        List.of("lake basins", "deep gorges", "lava flows"), 0xcbd18e),
                new Region("Plain of Ararat", "in common use",
                        new Line(39.95, 44.45).spots(),
                        "lake clay and river silt over lavas",
                        new Climate(-4, -3, 26, 280),
                        "none",
                        List.of("flat plain"),
                        List.of("volcanic cone"), 0xd9daa3));
    }
}
