package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the plains of Central Asia. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record TuranPlainRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Plains of northern Kazakhstan", "Vitchenko, edge of Western Siberia",
                        new Line(53.9, 68, 52.6, 77).spots(),
                        "clay, loam and river sand",
                        new Climate(-15.5, -15, 19.5, 340),
                        "none",
                        List.of("flat plain"),
                        List.of("shallow lakes", "salt lakes"), 0xb8d098),
                new Region("Turgay plateau", "Vitchenko, in the Turan plain",
                        new Line(50.8, 64).spots(),
                        "clay and sand in flat layers",
                        new Climate(-16, -14, 22, 270),
                        "none",
                        List.of("flat tops with cliffs round them"),
                        List.of("shallow lakes", "salt lakes"), 0xc8d0a0),
                new Region("Kazakh uplands", "Vitchenko",
                        new Line(49.5, 72).spots(),
                        "granite, sandstone, shale and old lavas, worn down",
                        new Climate(-15.5, -13.5, 20.5, 290),
                        "none",
                        List.of("low rounded hills", "high plain"),
                        List.of("bare granite", "salt lakes"), 0xc8b888),
                new Region("Mugodzhar hills and Emba plateau", "own; the hills are of the Ural in Vitchenko",
                        new Line(49.5, 57.5).spots(),
                        "chalk, clay and sandstone; old lavas in the hills",
                        new Climate(-14, -11, 23.5, 270),
                        "none",
                        List.of("flat tops with cliffs round them", "low rounded hills"),
                        List.of("chalk hills", "river terraces"), 0xd0c494),
                new Region("Lowland of the northern Caspian", "own; of the Russian plain in Vitchenko",
                        new Line(48.5, 50.5).spots(),
                        "sea clay and sand, with salt domes",
                        new Climate(-10.5, -6.5, 26, 210),
                        "none",
                        List.of("flat plain", "salt lakes"),
                        List.of("dunes", "low hills over salt"), 0xd0d8a8),
                new Region("Mangyshlak", "own; named in Vitchenko",
                        new Line(43.8, 52.3).spots(),
                        "limestone, chalk and clay",
                        new Climate(-4, -1, 27, 150),
                        "none",
                        List.of("flat tops with cliffs round them"),
                        List.of("hollows below the sea", "chalk cliffs", "long parallel ridges"), 0xe0d4b0));
    }

    private List<Region> second() {
        return List.of(
                new Region("Ustyurt plateau", "own; named in Vitchenko",
                        new Line(44, 56).spots(),
                        "flat limestone",
                        new Climate(-8, -3, 28, 120),
                        "none",
                        List.of("flat tops with cliffs round them"),
                        List.of("caves and sinkholes", "hollows below the sea", "salt lakes"), 0xe4dcb8),
                new Region("Sands and dry bed of the Aral", "own; named in Vitchenko",
                        new Line(47.2, 62.5).spots(),
                        "sand, and the salt clay of the dried sea",
                        new Climate(-12, -7, 27.5, 130),
                        "none",
                        List.of("dunes", "flat plain"),
                        List.of("salt lakes", "flat tops with cliffs round them"), 0xe8d8a0),
                new Region("Plain of the lower Syr Darya", "own; named in Vitchenko",
                        new Line(45, 64.5).spots(),
                        "river silt, clay and sand",
                        new Climate(-9, -3, 28, 150),
                        "none",
                        List.of("flat plain", "old river beds"),
                        List.of("salt lakes", "dunes"), 0xc8d8a0),
                new Region("Betpak-Dala and the Chu-Ili hills", "Vitchenko; the hills added by us",
                        new Line(45.4, 70).spots(),
                        "clay and stones over flat rock; granite in the hills",
                        new Climate(-13, -7, 25.5, 170),
                        "none",
                        List.of("flat tops with cliffs round them", "flat plain"),
                        List.of("salt lakes", "low rounded hills"), 0xd8bc90),
                new Region("Chu valley and Moyynkum", "Vitchenko",
                        new Line(44.2, 70.5).spots(),
                        "river sand, gravel and loess",
                        new Climate(-8, -3.5, 25, 280),
                        "none",
                        List.of("dunes", "fans of gravel at the foot"),
                        List.of("old river beds"), 0xdccc90),
                new Region("Balkhash and Alakol basins", "Vitchenko",
                        new Line(45.8, 76.5).spots(),
                        "river sand, silt and lake clay",
                        new Climate(-13.5, -5.5, 24.5, 190),
                        "none",
                        List.of("dunes", "flat plain"),
                        List.of("old river beds", "salt lakes", "river deltas"), 0xe0d090));
    }

    private List<Region> third() {
        return List.of(
                new Region("Kyzylkum", "Vitchenko",
                        new Line(42.5, 64).spots(),
                        "sand over flat rock; low hills of old rock",
                        new Climate(-6, -0.5, 29.5, 120),
                        "none",
                        List.of("dunes"),
                        List.of("single low hills", "hollows with salt"), 0xe4b888),
                new Region("Khorezm and the Amu Darya delta", "own; named in Vitchenko",
                        new Line(42.7, 59.5).spots(),
                        "river silt and clay",
                        new Climate(-5, -1.5, 28.5, 100),
                        "none",
                        List.of("flat plain", "old river beds"),
                        List.of("salt lakes"), 0xb8d498),
                new Region("Krasnovodsk plateau and Caspian Karakum", "Vitchenko",
                        new Line(39.3, 54.8).spots(),
                        "limestone in the north; sand, silt and salt clay",
                        new Climate(0, 5, 29, 130),
                        "none",
                        List.of("dunes", "flat plain"),
                        List.of("bare rock ranges", "mud volcanoes", "salt lakes"), 0xe4cca0),
                new Region("Zaunguz Karakum", "Vitchenko",
                        new Line(40.6, 59.5).spots(),
                        "sand over sandstone",
                        new Climate(-2.5, 0.5, 30, 110),
                        "none",
                        List.of("dunes"),
                        List.of("hollows with salt", "flat tops with cliffs round them"), 0xe0bc80),
                new Region("Low Karakum", "Vitchenko, central and southeastern Karakum",
                        new Line(38.5, 61).spots(),
                        "river sand; silt at the Murgab and Tejen",
                        new Climate(0.5, 4, 31.5, 130),
                        "none",
                        List.of("dunes"),
                        List.of("clay flats", "river fans"), 0xe8c890),
                new Region("Badkhyz and Karabil", "Vitchenko",
                        new Line(35.9, 62.5).spots(),
                        "soft sandstone and loess",
                        new Climate(2.5, 4.5, 29.5, 260),
                        "none",
                        List.of("low rounded hills"),
                        List.of("hollows with salt", "gullies in soft clay"), 0xccb47c));
    }

    private List<Region> fourth() {
        return List.of(
                new Region("Plains at the foot from Tashkent to Karshi", "own",
                        new Line(39.6, 65.5).spots(),
                        "loess, silt and gravel",
                        new Climate(0, 3.5, 28.5, 330),
                        "none",
                        List.of("flat plain", "river fans"),
                        List.of("bare rock ranges", "gullies in soft clay"), 0xd4d898));
    }
}
