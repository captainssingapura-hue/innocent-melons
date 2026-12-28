package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the plateaus, the Rocky Mountains and the Great Plains. Ground, warmth, rain and ice are from
 * general knowledge, and rough.
 */
record RockyAndPlainsRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Northern Rocky Mountains", "after Fenneman",
                        new Line(47.3, -114.8, 44.8, -115).spots(),
                        "granite and old folded rock",
                        new Climate(-6, -6, 16.5, 750),
                        "ice sheet in the north; glaciers",
                        List.of("sharp ridges and deep valleys", "broad rounded ridges"),
                        List.of("ice-carved peaks", "basins between mountains"), 0xa4b473),
                new Region("Middle Rocky Mountains", "after Fenneman",
                        new Line(44.4, -110.3, 44.5, -108.3, 40.8, -110.5, 42.6, -111.2).spots(),
                        "granite, folded limestone and young lavas",
                        new Climate(-9, -5, 15, 480),
                        "ice cap; glaciers",
                        List.of("sharp ridges and deep valleys", "basins between mountains"),
                        List.of("hot springs", "ice-carved peaks", "gullies in soft clay"), 0xb9bc82),
                new Region("Wyoming Basin", "after Fenneman",
                        new Line(42, -108.3, 43.04, -109.04).spots(),
                        "sandstone, clay and salt",
                        new Climate(-6.5, -6, 19, 240),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("dunes", "gullies in soft clay", "salt flats and lakes"), 0xdad9a5),
                new Region("Southern Rocky Mountains", "after Fenneman",
                        new Line(39, -106.2).spots(),
                        "granite and old changed rock; old lavas in the southwest",
                        new Climate(-8, -3, 14, 550),
                        "large glaciers",
                        List.of("broad rounded ridges", "sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "basins between mountains"), 0xb4af74),
                new Region("Canyons and plateaus of the upper Colorado", "the northern parts of Fenneman's "
                                + "Colorado Plateau",
                        new Line(39, -110).spots(),
                        "flat sandstone, clay and limestone",
                        new Climate(-5, -1, 23.5, 250),
                        "small glaciers on the highest",
                        List.of("deep gorges", "flat tops with cliffs round them"),
                        List.of("towers and walls of sandstone", "arches of stone", "gullies in soft clay"), 0xc3bd8f),
                new Region("Grand Canyon, Navajo and Datil country", "the southern parts of Fenneman's "
                                + "Colorado Plateau",
                        new Line(36, -110).spots(),
                        "flat sandstone and limestone; young lavas in the south",
                        new Climate(-1, 2, 22.5, 280),
                        "none, but on the highest",
                        List.of("flat tops with cliffs round them", "deep gorges"),
                        List.of("lava flows", "volcanic cone", "single towers of rock on a plain"), 0xbcac83));
    }

    private List<Region> second() {
        return List.of(
                new Region("Plains of Montana and Dakota left by ice", "the glaciated Missouri Plateau of Fenneman",
                        new Line(48.5, -106).spots(),
                        "clay and stones left by ice",
                        new Climate(-11, -6.5, 20.5, 350),
                        "ice sheet",
                        List.of("high plain", "low mounds left by ice"),
                        List.of("salt lakes", "gullies in soft clay"), 0xd3cd94),
                new Region("Missouri plateau", "the unglaciated Missouri Plateau of Fenneman",
                        new Line(45.8, -105).spots(),
                        "sandstone and clay",
                        new Climate(-8.5, -5, 21.5, 360),
                        "none",
                        List.of("high plateau", "gullies in soft clay"),
                        List.of("hills with flat tops"), 0xd2d8a0),
                new Region("Black Hills", "after Fenneman",
                        new Line(44, -103.8).spots(),
                        "granite ringed by limestone and sandstone",
                        new Climate(-4.5, -4, 19.5, 500),
                        "none",
                        List.of("low rounded hills", "bare granite"),
                        List.of("caves and sinkholes"), 0xccc282),
                new Region("High Plains", "after Fenneman",
                        new Line(40.8, -101.5, 34.5, -102.3).spots(),
                        "sand and gravel from the mountains under blown silt",
                        new Climate(-4, 6.5, 24.5, 450),
                        "none",
                        List.of("flat plain"),
                        List.of("dunes", "shallow lakes in blown hollows"), 0xced497),
                new Region("Piedmont of Colorado and valley of the Pecos", "the Colorado Piedmont, Raton and "
                                + "Pecos parts of Fenneman",
                        new Line(39.3, -104.2, 34, -104.5).spots(),
                        "clay, sandstone and young lavas",
                        new Climate(-1.5, 8, 24, 370),
                        "none",
                        List.of("low rounded hills", "flat tops with cliffs round them"),
                        List.of("volcanic cone", "caves and sinkholes", "salt flats and lakes"), 0xd0c48d),
                new Region("Plains border of Kansas and Oklahoma", "after Fenneman",
                        new Line(38.3, -99).spots(),
                        "clay, chalk and sandstone",
                        new Climate(-4.5, 6.5, 26, 620),
                        "none",
                        List.of("low rounded hills"),
                        List.of("dry valleys", "salt flats and lakes"), 0xc1cf8a));
    }

    private List<Region> third() {
        return List.of(
                new Region("Edwards Plateau", "after Fenneman, with his central Texas section",
                        new Line(30.8, -100.5).spots(),
                        "flat limestone; granite in the east",
                        new Climate(7.5, 10, 28, 580),
                        "none",
                        List.of("flat tops with cliffs round them"),
                        List.of("caves and sinkholes", "deep gorges"), 0xc0d599));
    }
}
