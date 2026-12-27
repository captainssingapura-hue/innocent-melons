package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the south of the plain. Ground, warmth, rain and ice are from general knowledge, and rough. */
record SouthernPlainRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Polesye", "in common use",
                        new Line(52, 28).spots(),
                        "river sand and peat",
                        new Climate(-5, -3, 18.8, 600),
                        "an older ice sheet; before the edge of the last",
                        List.of("flat plain"),
                        List.of("bogs", "dunes"), 0xc7cd85),
                new Region("Uplands of Volhynia, Podolia and Moldavia", "in common use",
                        new Line(48.8, 27).spots(),
                        "loess over limestone; gypsum",
                        new Climate(-5, -3, 19, 600),
                        "none",
                        List.of("high plateau", "high plain"),
                        List.of("gullies in soft clay", "caves and sinkholes", "loess"), 0xc3d08b),
                new Region("Upland right of the Dnieper", "in common use",
                        new Line(49, 31).spots(),
                        "loess over granite",
                        new Climate(-5, -3.5, 20, 540),
                        "an older ice sheet in the north",
                        List.of("high plateau"),
                        List.of("gullies in soft clay", "loess"), 0xc3d69a),
                new Region("Low plain left of the Dnieper", "in common use",
                        new Line(50, 33.3).spots(),
                        "loess and river sand",
                        new Climate(-6, -4.5, 20, 550),
                        "an older ice sheet",
                        List.of("flat plain"),
                        List.of("river terraces", "salt lakes", "loess"), 0xcbc580),
                new Region("Donets ridge and the Azov upland", "in common use",
                        new Line(48.1, 38.2).spots(),
                        "coal beds, sandstone and granite",
                        new Climate(-6, -4, 22, 500),
                        "none",
                        List.of("low rounded hills"),
                        List.of("gullies in soft clay", "loess"), 0xc9d495),
                new Region("Low steppe of the Black Sea", "in common use",
                        new Line(46.6, 33, 45.4, 34.2).spots(),
                        "loess over limestone",
                        new Climate(-3, 0, 23, 400),
                        "none",
                        List.of("flat plain", "shallow round hollows with grass"),
                        List.of("lagoons behind sandbars", "river terraces", "salt flats and lakes"), 0xd0c68c));
    }

    private List<Region> second() {
        return List.of(
                new Region("Mountains of Crimea", "in common use",
                        new Line(44.65, 34.2).spots(),
                        "folded limestone",
                        new Climate(-1, 3.5, 21, 600),
                        "none",
                        List.of("long ridges with one steep side", "caves and sinkholes"),
                        List.of("coastal cliffs", "deep gorges"), 0xafb97e),
                new Region("Central Russian upland", "in common use",
                        new Line(52, 36.8).spots(),
                        "loess over chalk and limestone",
                        new Climate(-9, -6.5, 19.5, 580),
                        "an older ice sheet at its rims",
                        List.of("high plateau", "gullies in soft clay"),
                        List.of("caves and sinkholes", "loess"), 0xc0d599),
                new Region("Plain of the Oka and the Don", "in common use",
                        new Line(52.5, 41).spots(),
                        "loess over clay and sand",
                        new Climate(-10, -8.5, 20, 510),
                        "an older ice sheet",
                        List.of("flat plain"),
                        List.of("gullies in soft clay", "loess"), 0xccc382),
                new Region("Volga upland", "in common use",
                        new Line(53, 45.5).spots(),
                        "sandstone, chalk and clay",
                        new Climate(-11, -10, 20, 480),
                        "none, but in the west",
                        List.of("high plateau", "gullies in soft clay"),
                        List.of("chalk cliffs", "river terraces"), 0xcbd496),
                new Region("Plain left of the Volga", "in common use",
                        new Line(53, 50).spots(),
                        "clay, sand and loess",
                        new Climate(-12, -11, 21.5, 420),
                        "none",
                        List.of("flat plain", "river terraces"),
                        List.of("shallow round hollows with grass"), 0xd0c78b),
                new Region("High plains beyond the Volga", "in common use",
                        new Line(53.7, 53.5).spots(),
                        "red clay, limestone and gypsum",
                        new Climate(-13, -12.5, 20, 430),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("caves and sinkholes", "gullies in soft clay"), 0xd2d191));
    }

    private List<Region> third() {
        return List.of(
                new Region("Steppe of the lower Don and the Yergeni", "in common use",
                        new Line(47.8, 42.5).spots(),
                        "loess over clay",
                        new Climate(-6, -4.5, 23.5, 430),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("gullies in soft clay", "loess"), 0xcdd79e),
                new Region("Caspian low plain by the Volga", "in common use",
                        new Line(47, 46).spots(),
                        "clay, salt and river sand",
                        new Climate(-7, -4.5, 25.5, 210),
                        "none",
                        List.of("flat plain", "hills over salt"),
                        List.of("salt flats and lakes", "dunes", "river delta"), 0xd0b18d));
    }
}
