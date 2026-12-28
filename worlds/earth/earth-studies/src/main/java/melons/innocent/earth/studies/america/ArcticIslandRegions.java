package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the Arctic islands of Canada. Ground, warmth, rain and ice are from general knowledge, and rough. */
record ArcticIslandRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Banks Island", "after Bostock",
                        new Line(73, -121).spots(),
                        "sand and shale",
                        new Climate(-31, -30, 5, 120),
                        "mostly none; the ice sheet touched its rim",
                        List.of("flat plain", "low rounded hills"),
                        List.of("frozen ground in patterns", "thick ice in the ground"), 0x96b3b1),
                new Region("Lowlands of Victoria and Prince of Wales islands", "the Arctic Lowlands of Bostock",
                        new Line(71, -109, 72.7, -99, 69.2, -97.5, 73.792, -97.292, 74.058, -97.808,
                                69.542, -95.792, 68.975, -100.392, 68.758, -101.975, 73.108, -96.842,
                                70.592, -100.458, 69.508, -101.242, 69.042, -100.142).spots(),
                        "flat limestone under stones left by ice",
                        new Climate(-32, -32, 6.5, 140),
                        "ice sheet",
                        List.of("flat plain", "long hills shaped by ice"),
                        List.of("frozen ground in patterns", "thick ice in the ground", "lakes behind old "
                                + "ice"), 0x9fb6ba),
                new Region("Plateaus of Somerset, Devon and northern Baffin", "the Lancaster and Boothia "
                                + "plateaus of Bostock",
                        new Line(73.2, -93.5, 75.3, -88, 72.7, -85.5, 75.1, -95, 75.575, -96.308, 70.058, -87.108,
                                75.908, -94.608, 74.592, -95.642, 74.575, -97.408).spots(),
                        "flat limestone; very old rock in the east",
                        new Climate(-32, -32, 4.5, 170),
                        "ice sheet; ice caps still",
                        List.of("high plateau", "coastal cliffs"),
                        List.of("frozen ground in patterns", "fjords", "ice-carved peaks"), 0x88a99b),
                new Region("Islands of the Parry group", "after Bostock",
                        new Line(75.4, -110, 75.9, -99.5, 76.375, -118.708, 75.79, -118.38, 76.208, -103.108,
                                75.375, -104.375, 76.825, -114.242, 75.908, -102.508, 76.692, -100.825).spots(),
                        "folded sandstone and shale",
                        new Climate(-34, -34, 4, 110),
                        "ice sheet, thin",
                        List.of("low rounded hills", "long ridges side by side"),
                        List.of("frozen ground in patterns", "thick ice in the ground"), 0x88a6a9),
                new Region("Sverdrup islands", "the Sverdrup lowland of Bostock",
                        new Line(78.5, -103.5, 78, -100, 77.8, -111.5, 77.3, -105, 79.9, -99.5, 77.792, -114.042,
                                78.7, -110.5, 78.29, -95.63, 77.675, -95.492, 76.608, -104.342,
                                77.808, -102.242).spots(),
                        "sandstone, shale and salt",
                        new Climate(-36, -37, 3, 80),
                        "none known for sure, or thin",
                        List.of("flat plain", "low rounded hills"),
                        List.of("hills over salt", "frozen ground in patterns", "thick ice in the ground"), 0x95b2ae),
                new Region("Mountains of Ellesmere and Axel Heiberg", "the Innuitian region of Bostock",
                        new Line(81, -78, 82.6, -73, 79.6, -91, 79.175, -75.792).spots(),
                        "folded slate, sandstone and lavas",
                        new Climate(-36, -37, 4, 100),
                        "ice sheet; great ice caps still",
                        List.of("sharp ridges and deep valleys", "ice caps"),
                        List.of("fjords", "glaciers", "frozen ground in patterns"), 0x83a5a4));
    }

    private List<Region> second() {
        return List.of(
                new Region("Southeastern Ellesmere", "after Bostock",
                        new Line(77.6, -81, 78.792, -85.092, 77.542, -90.908, 76.758, -90.092, 75.992, -79.208,
                                78.992, -85.892).spots(),
                        "very old changed rock; limestone in the west",
                        new Climate(-31, -31, 4, 200),
                        "ice sheet; ice caps still",
                        List.of("high plateau", "ice sheets on the heights"),
                        List.of("fjords", "glaciers"), 0xd9e2ed),
                new Region("Mountains of Baffin and Bylot", "the Davis highlands of Bostock",
                        new Line(70.925, -71.458, 73.3, -79, 73.3, -82, 72.692, -77.525, 66.8, -64.5,
                                69.625, -67.958, 65.675, -62.308, 67.158, -62.558, 67.325, -63.642).spots(),
                        "very old changed rock and granite",
                        new Climate(-26, -26, 5.5, 260),
                        "ice sheet; ice caps still",
                        List.of("sharp ridges and deep valleys", "fjords"),
                        List.of("ice-carved peaks", "glaciers", "frozen ground in patterns"), 0x6c947c),
                new Region("Uplands of southern Baffin", "after Bostock",
                        new Line(64, -69.5, 69, -72.3, 61.758, -65.175, 64.292, -64.958).spots(),
                        "very old changed rock and granite",
                        new Climate(-26, -25, 7, 300),
                        "the ice sheet; two ice caps still",
                        List.of("low rounded hills", "high plateau"),
                        List.of("frozen ground in patterns", "fjords", "ice caps"), 0x8daca2),
                new Region("Lowland of the Foxe Basin and Southampton", "after Bostock",
                        new Line(68, -74, 70.075, -77.475, 70.475, -80.775, 64.6, -84.5, 62.6, -82.8, 62, -79.8,
                                68, -76, 69.308, -78.525, 68.658, -75.142, 63.625, -77.308, 69.358, -77.225,
                                69.675, -78.175, 63.975, -77.742, 68.292, -79.125, 68.325, -74.192).spots(),
                        "flat limestone and sea clay",
                        new Climate(-28, -28, 7.5, 230),
                        "ice sheet",
                        List.of("flat plain"),
                        List.of("frozen ground in patterns", "lakes behind old ice", "land still rising from "
                                + "the sea"), 0x88a99b));
    }
}
