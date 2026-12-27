package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Northwest China. Ground, warmth, rain and ice are from general knowledge, and rough. */
record NorthwestChinaRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Alxa high plain", "Li, Zheng",
                        new Line(40, 103.5).spots(),
                        "blown sand and gravel over red beds; low bare ridges of old rock",
                        new Climate(-12, -8, 25, 110),
                        "none",
                        List.of("dunes", "high plain", "dry hollows", "salt lakes"),
                        List.of("tall dunes with lakes between"), 0xe6d29c),
                new Region("Hexi corridor", "Zheng, with Alxa; named in Li",
                        new Line(39.9, 98.2).spots(),
                        "gravel fans from the Qilian mountains, silt at their lower ends",
                        new Climate(-10, -7.5, 23, 110),
                        "none on the plain",
                        List.of("gravel fans", "flat plain", "river terraces"),
                        List.of("red sandstone cliffs", "ridges cut by the wind"), 0x9cc49a),
                new Region("Beishan hills and Kuruktag", "own, named in Li",
                        new Line(41.6, 96.5).spots(),
                        "granite and old changed rock, worn low, under gravel",
                        new Climate(-12, -8, 25, 60),
                        "none",
                        List.of("low rounded hills", "gravel plain", "dry hollows"),
                        List.of(), 0xb8a898),
                new Region("Turpan and Hami basins", "Zheng, with Tarim; named in Li",
                        new Line(42.8, 91.8).spots(),
                        "gravel fans round deep hollows, red beds, salt",
                        new Climate(-11, -8, 30, 25),
                        "none in the basins",
                        List.of("gravel fans", "dry hollows", "flat plain"),
                        List.of("gullies in soft sandstone", "dunes", "ridges cut by the wind"), 0xdc9c80),
                new Region("Tianshan mountains", "Li",
                        new Line(43.2, 85.8).spots(),
                        "granite and old changed rock, limestone; basins of gravel between the ranges",
                        new Climate(-18, -10, 17, 400),
                        "glaciers, long ones in the west, and many today",
                        List.of("ice-carved peaks", "sharp ridges and deep valleys", "valley basins"),
                        List.of(), 0x8a9cb0),
                new Region("Ili valley", "Zheng",
                        new Line(43.8, 81.6).spots(),
                        "loess and river silt between two ranges",
                        new Climate(-10, -7, 23, 320),
                        "none on the valley floor",
                        List.of("river terraces", "loess tablelands", "flat plain"),
                        List.of(), 0xa4cc84));
    }

    private List<Region> second() {
        return List.of(
                new Region("Junggar basin", "Li, Zheng",
                        new Line(45, 87).spots(),
                        "gravel round the edge, silt within it, blown sand in the middle",
                        new Climate(-20, -13, 25, 170),
                        "none",
                        List.of("gravel fans", "flat plain", "dunes"),
                        List.of("ridges cut by the wind"), 0xeadcae),
                new Region("Hills of western Junggar and Tacheng basin", "Zheng, with the Altay",
                        new Line(46.4, 83.8).spots(),
                        "granite and old changed rock; silt and loess in the basins",
                        new Climate(-14, -11, 21.5, 270),
                        "small glaciers on the highest tops",
                        List.of("low rounded hills", "valley basins", "ridges and valleys"),
                        List.of(), 0xb4a886),
                new Region("Altay mountains", "Li; with Tacheng in Zheng",
                        new Line(48, 88.6).spots(),
                        "granite and changed rock",
                        new Climate(-20, -15, 19, 400),
                        "glaciers, and some today",
                        List.of("ridges and valleys", "ice-carved peaks", "lakes behind old ice"),
                        List.of(), 0x7ea088),
                new Region("Tarim basin", "Li, Zheng",
                        new Line(39.2, 83).spots(),
                        "blown sand, very deep; gravel fans round it, silt along the rivers",
                        new Climate(-8, -4.5, 25.5, 50),
                        "none in the basin",
                        List.of("dunes", "gravel fans", "flat plain"),
                        List.of("ridges cut by the wind", "salt lakes"), 0xf0d088));
    }
}
