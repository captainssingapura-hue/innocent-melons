package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of Greenland, Svalbard and Franz Josef Land. Ground, warmth, rain and ice are from general
 * knowledge, and rough.
 */
record GreenlandicRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Ice sheet of Greenland", "in common use",
                        new Line(72, -40, 71.308, -53.025, 60.775, -46.575, 71.625, -53.342,
                                70.925, -52.058).spots(),
                        "ice, up to three kilometres thick, on old rock",
                        new Climate(-38, -24, -9, 350),
                        "ice sheet, still",
                        List.of("domes and plains of ice"),
                        List.of("lakes on the ice", "ice streams"), 0x83a593),
                new Region("Western border of Greenland", "in common use",
                        new Line(66.5, -52, 69.8, -53.5, 61.2, -47, 72.792, -54.175, 74.542, -56.958,
                                69.692, -50.558, 70.725, -54.125, 60.875, -45.275, 60.492, -44.758, 69.842, -51.025,
                                71.225, -53.658, 64.492, -50.992, 60.292, -45.308, 65.575, -53.108, 73.342, -55.975,
                                64.442, -51.292, 73.475, -55.792).spots(),
                        "very old changed rock; old lavas round Disko",
                        new Climate(-19, -5.5, 7, 450),
                        "ice sheet, over all but the highest",
                        List.of("fjords", "low rounded hills"),
                        List.of("lakes behind old ice", "volcanic cone", "beaches and sandbars"), 0x85a797),
                new Region("Northwest of Greenland", "in common use",
                        new Line(76.542, -68.542, 78.5, -71.5, 77.375, -72.058, 77.425, -71.025).spots(),
                        "old changed rock and sandstone",
                        new Climate(-26, -21, 5, 130),
                        "ice sheet",
                        List.of("high plateau", "fjords"),
                        List.of("glaciers", "frozen ground sorted into rings"), 0x8baba0),
                new Region("North of Greenland", "in common use",
                        new Line(82.5, -45, 83, -35, 81.5, -60, 81.925, -22.475, 81.958, -27.358, 82.208, -53.975,
                                83.275, -41.225, 82.042, -19.308, 82.775, -49.025, 81.658, -17.758).spots(),
                        "folded limestone and sandstone",
                        new Climate(-31, -28, 3, 100),
                        "ice sheet in part; the far north had ice of its own",
                        List.of("sharp ridges and deep valleys", "fjords"),
                        List.of("frozen ground sorted into rings", "glaciers"), 0x89a6a9),
                new Region("Fjord country of eastern Greenland", "in common use",
                        new Line(73.542, -23.792, 77, -20.5, 70.8, -26.5, 72.8, -23.5, 70.6, -23.5, 70.358, -28.508,
                                73.358, -24.925, 75.325, -17.975, 74.958, -20.392, 76.675, -19.008, 78.408, -19.008,
                                76.342, -20.458, 77.792, -17.658, 80.142, -19.325, 74.608, -18.892, 76.458, -20.858,
                                70.808, -27.642, 79.108, -17.808, 71.075, -25.425).spots(),
                        "old folded rock, sandstone and old lavas",
                        new Climate(-24, -15, 4, 280),
                        "ice sheet, with bare tops",
                        List.of("fjords", "sharp ridges and deep valleys"),
                        List.of("glaciers", "flat tops with cliffs round them"), 0x6f9782),
                new Region("Southeast coast of Greenland", "in common use",
                        new Line(65.792, -37.258, 60.475, -43.458, 62.258, -42.958, 67.925, -32.225,
                                64.058, -41.458, 66.175, -37.975, 64.725, -40.558, 69.475, -28.525).spots(),
                        "very old changed rock",
                        new Climate(-9, -4, 6, 1400),
                        "ice sheet",
                        List.of("sharp ridges and deep valleys", "fjords"),
                        List.of("glaciers", "ice cliffs at the sea"), 0x658b6b));
    }

    private List<Region> second() {
        return List.of(
                new Region("Jan Mayen", "in common use",
                        new Line(71.05, -8.3).spots(),
                        "young lavas",
                        new Climate(-5, -5, 5, 680),
                        "ice cap, still on the top",
                        List.of("volcanic cone"),
                        List.of("lava flows", "beaches and sandbars"), 0x81a490),
                new Region("Mountains of Svalbard", "in common use",
                        new Line(78.2, 16, 78.9, 13.5, 78.825, 10.608, 74.442, 19.025).spots(),
                        "folded old rock, sandstone and coal beds",
                        new Climate(-14, -7, 6.5, 300),
                        "ice sheet; much ice still",
                        List.of("sharp ridges and deep valleys", "fjords"),
                        List.of("glaciers", "frozen ground sorted into rings"), 0x699176),
                new Region("Ice caps of eastern Svalbard", "in common use",
                        new Line(79.8, 23, 77.8, 22.5, 78.4, 22, 78.85, 28, 80.242, 32.575).spots(),
                        "flat sandstone and old changed rock",
                        new Climate(-16.5, -14.5, 3, 250),
                        "ice sheet; ice caps still",
                        List.of("domes and plains of ice", "flat tops with cliffs round them"),
                        List.of("ice cliffs at the sea", "river terraces"), 0x91afa9),
                new Region("Franz Josef Land", "in common use",
                        new Line(80.392, 53.042, 80.542, 57.875, 80.7, 50, 81, 56, 80.208, 56.208, 80.708, 47.292,
                                80.725, 61.525, 81.108, 64.408, 80.408, 58.042, 81.342, 56.558, 81.025, 61.042,
                                81.508, 57.508, 80.792, 54.958, 81.658, 62.758, 81.775, 58.792, 79.992, 50.942,
                                80.808, 58.542, 80.008, 59.225, 80.142, 49.875, 81.158, 57.692,
                                80.542, 54.008).spots(),
                        "flat old lavas on sandstone",
                        new Climate(-23, -22, 0.5, 250),
                        "ice sheet; ice caps still",
                        List.of("domes and plains of ice", "flat tops with cliffs round them"),
                        List.of("ice cliffs at the sea", "river terraces"), 0x86a898));
    }
}
