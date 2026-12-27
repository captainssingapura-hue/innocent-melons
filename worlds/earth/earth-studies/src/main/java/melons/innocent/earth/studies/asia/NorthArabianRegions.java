package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the north of Arabia and the Levant. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record NorthArabianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Low hills at the foot of the Zagros", "own",
                        new Line(36.2, 44.2, 34.9, 45.2).spots(),
                        "soft sandstone, clay and gravel",
                        new Climate(5, 9, 33, 450),
                        "none",
                        List.of("long parallel ridges"),
                        List.of("gullies in soft clay", "river terraces"), 0xbcbc83),
                new Region("Jezira", "in common use",
                        new Line(35.6, 42).spots(),
                        "limestone, gypsum and clay",
                        new Climate(5, 7, 33, 270),
                        "none",
                        List.of("high plain", "flat plain"),
                        List.of("gullies in soft clay", "salt lakes"), 0xd9daa4),
                new Region("Plain of the Tigris and Euphrates", "in common use",
                        new Line(32.4, 45.4, 31.4, 48.6).spots(),
                        "river silt and clay",
                        new Climate(9, 12, 35, 160),
                        "none",
                        List.of("river flood plain", "flat plain"),
                        List.of("swamps", "salt lakes"), 0xd1ae8e),
                new Region("Coast of the Levant", "in common use",
                        new Line(32, 34.8, 35.3, 35.95).spots(),
                        "sand and river silt",
                        new Climate(11, 13, 27, 650),
                        "none",
                        List.of("flat plain"),
                        List.of("dunes", "beaches and sandbars", "coastal cliffs"), 0xbbd290),
                new Region("Mountains and rift of the Levant", "in common use",
                        new Line(31.5, 35.2, 34.1, 36.1).spots(),
                        "limestone and sandstone",
                        new Climate(6, 9, 24, 550),
                        "none",
                        List.of("broad rounded ridges", "rift valley"),
                        List.of("caves and sinkholes", "deep gorges", "lava flows"), 0xb6b77a),
                new Region("Lava fields of Hauran", "the harrats of the map",
                        new Line(32.4, 37.2).spots(),
                        "young lavas",
                        new Climate(7, 8, 26, 180),
                        "none",
                        List.of("lava plateau", "small volcanoes"),
                        List.of("lava flows", "clay flats"), 0xd6c49a));
    }

    private List<Region> second() {
        return List.of(
                new Region("Syrian Desert and the Widyan", "the northern plains of the map",
                        new Line(31.6, 40.6, 34.4, 39).spots(),
                        "flat limestone and flint",
                        new Climate(6, 9, 31, 90),
                        "none",
                        List.of("high plain", "gravel plain"),
                        List.of("clay flats", "flat tops with cliffs round them"), 0xdcd2aa),
                new Region("Hisma and the Tabuk basin", "own; sandstone plains of the map",
                        new Line(28.9, 37.8).spots(),
                        "sandstone",
                        new Climate(9, 11, 30, 40),
                        "none",
                        List.of("flat tops with cliffs round them", "towers and walls of sandstone"),
                        List.of("dunes", "lava flows"), 0xd3a993),
                new Region("Great Nafud", "the Great Nafud Basin of the map",
                        new Line(28.4, 41).spots(),
                        "red wind-blown sand",
                        new Climate(10, 11, 33, 70),
                        "none",
                        List.of("dunes"),
                        List.of("clay flats"), 0xdac9a5));
    }
}
