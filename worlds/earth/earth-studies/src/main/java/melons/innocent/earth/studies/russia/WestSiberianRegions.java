package melons.innocent.earth.studies.russia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of West Siberia and the Altai. Ground, warmth, rain and ice are from general knowledge, and rough. */
record WestSiberianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Yamal and Gyda", "in common use",
                        new Line(69.5, 70, 70.8, 78, 73.15, 70.5, 68.9, 76.1, 73.042, 74.292,
                                73.458, 75.692).spots(),
                        "sand, clay and ice in the ground",
                        new Climate(-24, -23, 8, 350),
                        "none known for sure in the last cold time",
                        List.of("flat plain", "hollows and lakes of thawed ice"),
                        List.of("frozen ground in patterns", "thick ice in the ground"), 0x83a593),
                new Region("Low plain of the Nadym, the Pur and the Taz", "in common use",
                        new Line(65.6, 76).spots(),
                        "sand and peat",
                        new Climate(-24, -22, 15.5, 480),
                        "none known for sure in the last cold time",
                        List.of("flat plain", "bogs"),
                        List.of("frozen ground in patterns", "lakes behind old ice"), 0xc8d79c),
                new Region("Ridges across West Siberia", "the Siberian Uvaly in common use",
                        new Line(63.3, 75).spots(),
                        "sand and stones of older ice",
                        new Climate(-22.5, -21, 17, 540),
                        "an older ice sheet",
                        List.of("low rounded hills", "flat plain"),
                        List.of("bogs", "hollows and lakes of thawed ice"), 0xcbc581),
                new Region("Low plain of the middle Ob", "in common use",
                        new Line(61, 73).spots(),
                        "river sand, clay and peat",
                        new Climate(-20.5, -19, 18, 520),
                        "none; a lake dammed by ice",
                        List.of("flat plain", "bogs"),
                        List.of("river terraces", "swamps"), 0xc8d394),
                new Region("Bog plains of the Vasyugan, the Tobol and the Chulym", "in common use",
                        new Line(58, 75).spots(),
                        "clay and peat",
                        new Climate(-18.5, -17, 18.5, 480),
                        "none",
                        List.of("flat plain", "bogs"),
                        List.of("river terraces"), 0xcfcb89),
                new Region("Forest steppe of the Ishim and the Baraba, with Kulunda", "in common use",
                        new Line(54.8, 74).spots(),
                        "loess and clay; sand and salt in Kulunda",
                        new Climate(-17, -16.5, 19.5, 380),
                        "none",
                        List.of("flat plain", "long low ridges side by side"),
                        List.of("salt flats and lakes", "shallow round hollows with grass", "dunes"), 0xbdb985));
    }

    private List<Region> second() {
        return List.of(
                new Region("Altai", "in common use",
                        new Line(50.6, 86.5).spots(),
                        "slate, granite and changed rock",
                        new Climate(-15, -16, 16.5, 550),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys", "high plateau"),
                        List.of("basins between mountains", "ice-carved peaks", "plains swept by great floods "
                                + "from dammed lakes"), 0xafc18b),
                new Region("Kuznetsk basin, Salair and Kuznetsk Alatau", "in common use",
                        new Line(54.3, 87).spots(),
                        "coal beds, limestone and granite",
                        new Climate(-17, -16.5, 18.5, 500),
                        "small glaciers on the highest",
                        List.of("basins between mountains", "broad rounded ridges"),
                        List.of("caves and sinkholes", "loess"), 0xb5ac75),
                new Region("Minusinsk basin", "in common use",
                        new Line(54, 90.8).spots(),
                        "red sandstone, loess and sand",
                        new Climate(-17.5, -18, 20, 330),
                        "none",
                        List.of("basins between mountains", "long ridges with one steep side"),
                        List.of("salt flats and lakes", "shallow round hollows with grass"), 0xc1c08c),
                new Region("Western Sayan", "in common use",
                        new Line(52.5, 92).spots(),
                        "changed rock and granite",
                        new Climate(-20, -21, 14, 750),
                        "glaciers",
                        List.of("sharp ridges and deep valleys", "broad rounded ridges"),
                        List.of("ice-carved peaks", "bogs"), 0xa4b473),
                new Region("Tuva basins", "in common use",
                        new Line(51.2, 93.5).spots(),
                        "granite and changed rock; sand in the basins",
                        new Climate(-29, -30, 18.5, 230),
                        "glaciers on the ranges",
                        List.of("basins between mountains", "broad rounded ridges"),
                        List.of("dunes", "shallow round hollows with grass", "frozen ground in patterns"), 0xc0b38a),
                new Region("Eastern Sayan", "in common use",
                        new Line(53.3, 97.5).spots(),
                        "changed rock, granite and lavas",
                        new Climate(-19, -20, 14, 500),
                        "glaciers; a few still",
                        List.of("sharp ridges and deep valleys", "high plateau"),
                        List.of("ice-carved peaks", "volcanic cone", "frozen ground in patterns", "lava "
                                + "flows"), 0xb3c18d));
    }
}
