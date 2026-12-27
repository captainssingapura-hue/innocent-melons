package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the mountains of Central Asia. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record CentralAsianMountainsRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Kopetdag", "Vitchenko",
                        new Line(38.35, 56.6).spots(),
                        "folded limestone and clay",
                        new Climate(0, 2, 26, 280),
                        "none",
                        List.of("long parallel ridges"),
                        List.of("deep gorges", "gullies in soft clay"), 0xb8986c),
                new Region("Western Altay and Kalba", "own; named in Vitchenko",
                        new Line(49.6, 83.8).spots(),
                        "granite, shale and old lavas",
                        new Climate(-16, -15, 17.5, 600),
                        "large glaciers in the east",
                        List.of("ridges and valleys"),
                        List.of("ice-carved peaks", "lakes behind old ice", "bare granite"), 0x78a07c),
                new Region("Zaisan basin", "own; named in Vitchenko",
                        new Line(48, 84).spots(),
                        "lake clay, sand and gravel",
                        new Climate(-17, -16.5, 22, 230),
                        "none",
                        List.of("lake basin", "flat plain"),
                        List.of("dunes", "gullies in soft clay"), 0xd4d0a0),
                new Region("Saur and Tarbagatay", "Vitchenko",
                        new Line(47.18, 82.6).spots(),
                        "granite, shale and old lavas",
                        new Climate(-14, -13, 18, 450),
                        "small glaciers on the highest",
                        List.of("broad rounded ridges"),
                        List.of("sharp ridges and deep valleys", "fans of gravel at the foot"), 0x90a078),
                new Region("Dzungarian Alatau", "Vitchenko",
                        new Line(44.9, 79.6).spots(),
                        "granite, shale and limestone",
                        new Climate(-12, -10, 15, 600),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "high plateau"), 0x7c9c84),
                new Region("Northern Tian Shan", "Vitchenko; its line is ours",
                        new Line(42.7, 77).spots(),
                        "granite, sandstone and limestone",
                        new Climate(-12, -9, 14, 600),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "lake basins", "deep gorges"), 0x84a490));
    }

    private List<Region> second() {
        return List.of(
                new Region("Inner Tian Shan", "Vitchenko; its line is ours",
                        new Line(41.5, 75.8).spots(),
                        "limestone, shale and granite",
                        new Climate(-19, -16, 11, 350),
                        "ice cap in places; glaciers still",
                        List.of("high plateau", "long parallel ridges"),
                        List.of("ice-carved peaks", "lake basins"), 0x9cb09c),
                new Region("Western Tian Shan and Karatau", "Vitchenko; its line is ours",
                        new Line(41.9, 71, 43.6, 68.8).spots(),
                        "limestone, granite and old lavas",
                        new Climate(-7, -4, 19, 700),
                        "glaciers in the high valleys",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "deep gorges", "fans of gravel at the foot"), 0x98a878),
                new Region("Fergana basin", "own; named in Vitchenko",
                        new Line(40.6, 71.5).spots(),
                        "gravel, silt and loess",
                        new Climate(-1.5, 0.5, 27.5, 190),
                        "none",
                        List.of("flat plain", "river fans"),
                        List.of("dunes", "gullies in soft clay"), 0xd8dc9c),
                new Region("Gissar and Alay ranges", "Vitchenko, of the Pamir-Alay",
                        new Line(39.4, 70).spots(),
                        "limestone, shale and granite",
                        new Climate(-10, -5, 15, 650),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "deep gorges", "caves and sinkholes", "landslide lakes"), 0x8c9c88),
                new Region("Tajik depression", "Vitchenko",
                        new Line(37.8, 68.6).spots(),
                        "soft red sandstone, clay and salt under loess",
                        new Climate(1.5, 4.5, 29, 400),
                        "none",
                        List.of("long parallel ridges", "wide valleys"),
                        List.of("low hills over salt", "gullies in soft clay"), 0xd4bc84),
                new Region("Western Pamir", "Vitchenko; its line is ours",
                        new Line(38.3, 72).spots(),
                        "changed rock and granite",
                        new Climate(-13, -8, 14, 500),
                        "large glaciers; the longest of them still there",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "deep gorges", "landslide lakes"), 0x9ca4b0));
    }

    private List<Region> third() {
        return List.of(
                new Region("Eastern Pamir", "Vitchenko; its line is ours",
                        new Line(38.4, 73.7).spots(),
                        "changed rock, granite and limestone",
                        new Climate(-19, -17.5, 8, 110),
                        "glaciers in the high valleys",
                        List.of("high plateau", "wide valleys"),
                        List.of("lake basins", "ice-carved peaks", "gravel plain"), 0xb8b0a8));
    }
}
