package melons.innocent.earth.studies.russia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of northeastern Siberia. Ground, warmth, rain and ice are from general knowledge, and rough. */
record NortheastSiberianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Verkhoyansk range", "in common use",
                        new Line(66, 128).spots(),
                        "sandstone and slate",
                        new Climate(-38, -36, 12, 350),
                        "glaciers",
                        List.of("broad rounded ridges", "sharp ridges and deep valleys"),
                        List.of("frozen ground in patterns", "wide valleys cut by ice", "stone rivers"), 0xbeb886),
                new Region("Suntar-Khayata and Sette-Daban", "in common use",
                        new Line(61.3, 139.5).spots(),
                        "sandstone, limestone and lavas",
                        new Climate(-36, -34, 13, 400),
                        "glaciers; some still",
                        List.of("sharp ridges and deep valleys", "broad rounded ridges"),
                        List.of("frozen ground in patterns", "ice-carved peaks", "caves and sinkholes"), 0xbbc390),
                new Region("Plateaus of the Yana and Oymyakon", "in common use",
                        new Line(67, 134, 63.7, 142).spots(),
                        "sandstone and slate",
                        new Climate(-46, -44, 14.5, 210),
                        "glaciers from the ranges round it",
                        List.of("high plateau", "broad rounded ridges"),
                        List.of("frozen ground in patterns", "basins between mountains", "river ice that lasts "
                                + "into summer"), 0xba9f7f),
                new Region("Chersky range", "in common use",
                        new Line(66.3, 143.5).spots(),
                        "slate and granite",
                        new Climate(-42, -40, 12.5, 280),
                        "glaciers; some still",
                        List.of("sharp ridges and deep valleys", "broad rounded ridges"),
                        List.of("frozen ground in patterns", "wide valleys cut by ice", "basins between "
                                + "mountains"), 0xc2be8e),
                new Region("Low plain of the Yana and the Indigirka", "in common use",
                        new Line(70.8, 143).spots(),
                        "silt full of ice",
                        new Climate(-36, -36, 9, 210),
                        "none",
                        List.of("flat plain", "hollows and lakes of thawed ice"),
                        List.of("frozen ground in patterns", "river delta", "cliffs of ice"), 0x8aaa9e),
                new Region("New Siberian Islands", "in common use",
                        new Line(75.3, 141, 73.5, 142, 75.1, 148.5, 75.5, 135.8, 74.208, 140.675, 74.092, 135.792,
                                76.692, 149.192).spots(),
                        "silt full of ice; limestone and slate",
                        new Climate(-29, -31, 2.5, 200),
                        "none; small ice caps on the far islands",
                        List.of("flat plain", "low rounded hills"),
                        List.of("frozen ground in patterns", "cliffs of ice", "hollows and lakes of thawed "
                                + "ice"), 0x90aea7));
    }

    private List<Region> second() {
        return List.of(
                new Region("Low plain of the Kolyma", "in common use",
                        new Line(68.5, 155).spots(),
                        "silt full of ice",
                        new Climate(-35, -34, 12, 230),
                        "none",
                        List.of("flat plain", "hollows and lakes of thawed ice"),
                        List.of("frozen ground in patterns", "bogs", "lakes behind old ice"), 0xdad8a5),
                new Region("Highland of the upper Kolyma", "in common use",
                        new Line(62.5, 153).spots(),
                        "slate, granite and old lavas",
                        new Climate(-34, -31, 13, 380),
                        "glaciers",
                        List.of("broad rounded ridges", "sharp ridges and deep valleys"),
                        List.of("frozen ground in patterns", "ice-carved peaks"), 0xb7a679),
                new Region("Plateau of the Yukaghir and the Omolon", "in common use",
                        new Line(65.5, 160).spots(),
                        "old lavas, granite and changed rock",
                        new Climate(-37, -34, 13.5, 260),
                        "glaciers on the highest",
                        List.of("high plateau", "broad rounded ridges"),
                        List.of("frozen ground in patterns", "river ice that lasts into summer"), 0xc3bd8f),
                new Region("Chukotka", "in common use",
                        new Line(67.5, 172, 66.3, 188, 66.1, 190, 71.2, 180, 64.775, 187.608).spots(),
                        "slate, granite and old lavas",
                        new Climate(-26, -26, 8.5, 300),
                        "glaciers",
                        List.of("broad rounded ridges", "sharp ridges and deep valleys"),
                        List.of("frozen ground in patterns", "ice-carved peaks", "lagoons behind sandbars"), 0x6e967f),
                new Region("Low plain of the Anadyr and the Penzhina", "in common use",
                        new Line(64.7, 172).spots(),
                        "sand, clay and ice in the ground",
                        new Climate(-24, -23, 12, 320),
                        "glaciers from the ranges round it",
                        List.of("flat plain", "hollows and lakes of thawed ice"),
                        List.of("frozen ground in patterns", "lakes behind old ice", "bogs"), 0xd4cb95),
                new Region("Koryak highland", "in common use",
                        new Line(61.6, 171).spots(),
                        "sandstone, slate and lavas",
                        new Climate(-19, -18, 11, 550),
                        "glaciers; some still",
                        List.of("sharp ridges and deep valleys", "broad rounded ridges"),
                        List.of("ice-carved peaks", "fjords", "frozen ground in patterns"), 0x6fb182));
    }

    private List<Region> third() {
        return List.of(
                new Region("West Kamchatka plain", "in common use",
                        new Line(55.5, 156).spots(),
                        "sand, clay and peat",
                        new Climate(-14, -14, 12, 600),
                        "glaciers from the middle range",
                        List.of("flat plain", "bogs"),
                        List.of("beaches and sandbars", "river terraces"), 0xcac97e),
                new Region("Middle range of Kamchatka", "in common use",
                        new Line(56.7, 159.3).spots(),
                        "young and old lavas",
                        new Climate(-19, -18, 11, 700),
                        "glaciers; some still",
                        List.of("volcanic cone", "broad rounded ridges"),
                        List.of("ice-carved peaks", "flat tops with cliffs round them"), 0x69ae76),
                new Region("Volcanoes and central valley of Kamchatka", "in common use",
                        new Line(55, 160, 56.208, 162.792, 55, 166.2, 58.9, 164.1, 54.725, 167.675).spots(),
                        "young lavas and ash",
                        new Climate(-13, -12, 12, 900),
                        "glaciers; some still",
                        List.of("volcanic cone", "wide valleys"),
                        List.of("hot springs", "lakes in fallen craters", "lava flows"), 0xa8c97a));
    }
}
