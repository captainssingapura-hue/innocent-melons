package melons.innocent.earth.studies.russia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of Baikal, the Amur and the islands. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record FarEasternRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Baikal, its rift and its ranges", "in common use",
                        new Line(54.8, 110, 51.5, 104.8).spots(),
                        "granite and changed rock; young lavas in the west",
                        new Climate(-23, -22, 14, 450),
                        "glaciers",
                        List.of("broad rounded ridges", "basins between mountains"),
                        List.of("ice-carved peaks", "hot springs", "frozen ground in patterns"), 0xbcbc83),
                new Region("Patom and North Baikal highlands", "in common use",
                        new Line(58.2, 114.5).spots(),
                        "slate, limestone and granite",
                        new Climate(-30, -28, 16, 420),
                        "glaciers on the highest",
                        List.of("high plateau", "ridges and valleys"),
                        List.of("frozen ground in patterns", "caves and sinkholes"), 0xbac38f),
                new Region("Stanovoy highland with the Muya and Chara basins", "in common use",
                        new Line(56.6, 116).spots(),
                        "granite and changed rock; young lavas in places",
                        new Climate(-31, -31, 14.5, 450),
                        "glaciers; some still",
                        List.of("sharp ridges and deep valleys", "basins between mountains"),
                        List.of("ice-carved peaks", "frozen ground in patterns", "dunes", "lava flows"), 0xb6aa77),
                new Region("Hills and ranges of the Selenga", "in common use",
                        new Line(51, 108).spots(),
                        "granite, old lavas and sand",
                        new Climate(-24, -25, 19, 270),
                        "none",
                        List.of("basins between mountains", "low rounded hills"),
                        List.of("shallow round hollows with grass", "dunes", "frozen ground in patterns"), 0xd7d29d),
                new Region("Vitim plateau", "in common use",
                        new Line(54, 113.5).spots(),
                        "granite and young lavas",
                        new Climate(-29, -30, 15.5, 400),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("frozen ground in patterns", "bogs", "lava flows"), 0xd0c68c),
                new Region("Dauria and the Yablonovy ranges", "in common use",
                        new Line(51.3, 115.5).spots(),
                        "granite, slate and old lavas",
                        new Climate(-26, -28, 18.5, 350),
                        "none",
                        List.of("long parallel ridges", "low rounded hills"),
                        List.of("frozen ground in patterns", "salt flats and lakes", "shallow round hollows "
                                + "with grass"), 0xbeb886));
    }

    private List<Region> second() {
        return List.of(
                new Region("Aldan highland", "in common use",
                        new Line(57.8, 126).spots(),
                        "very old changed rock; limestone in the north",
                        new Climate(-30, -29, 16, 560),
                        "glaciers on the highest",
                        List.of("high plateau", "low rounded hills"),
                        List.of("caves and sinkholes", "frozen ground in patterns"), 0xc1d599),
                new Region("Stanovoy range and Dzhugdzhur", "in common use",
                        new Line(55.4, 125.5, 57.5, 137).spots(),
                        "granite and changed rock; old lavas in the east",
                        new Climate(-28, -26, 14.5, 600),
                        "glaciers on the highest",
                        List.of("broad rounded ridges", "sharp ridges and deep valleys"),
                        List.of("frozen ground in patterns", "stone rivers", "wide valleys cut by ice"), 0xb3b272),
                new Region("Plain of the Zeya and the Bureya", "in common use",
                        new Line(52, 128).spots(),
                        "river sand, clay and gravel",
                        new Climate(-27, -25, 20.5, 550),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("shallow round hollows with grass", "bogs", "river terraces"), 0xc5d393),
                new Region("Bureya and Dzhagdy ranges", "in common use",
                        new Line(51.5, 132.3).spots(),
                        "granite, slate and old lavas",
                        new Climate(-28, -26, 17.5, 700),
                        "glaciers on the highest",
                        List.of("broad rounded ridges", "ridges and valleys"),
                        List.of("wide valleys cut by ice", "frozen ground in patterns"), 0xa8b475),
                new Region("Plain of the lower and middle Amur", "in common use",
                        new Line(50.5, 136.3, 55.125, 137.625, 54.208, 137.392, 55.025, 137.008).spots(),
                        "river sand and clay",
                        new Climate(-23, -21, 20.5, 650),
                        "none",
                        List.of("flat plain", "bogs"),
                        List.of("lakes behind old ice", "hills standing alone"), 0xbfcf89),
                new Region("Sikhote-Alin", "in common use",
                        new Line(47, 137.5, 43.008, 131.858).spots(),
                        "sandstone, slate and old lavas",
                        new Climate(-16, -15, 17, 800),
                        "none",
                        List.of("broad rounded ridges", "ridges and valleys"),
                        List.of("coastal cliffs", "volcanic cone"), 0x99bc83));
    }

    private List<Region> third() {
        return List.of(
                new Region("Plain of Khanka", "in common use",
                        new Line(44.3, 132.2).spots(),
                        "clay, sand and old lava sheets",
                        new Climate(-18, -16.5, 21, 600),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("hills standing alone"), 0xcac97e),
                new Region("Northern Sakhalin", "in common use",
                        new Line(52.5, 143).spots(),
                        "sand and clay",
                        new Climate(-21, -19, 14, 600),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("lagoons behind sandbars", "beaches and sandbars", "bogs"), 0xc0d291),
                new Region("Middle and southern Sakhalin", "in common use",
                        new Line(49.5, 142.8, 48.858, 144.625).spots(),
                        "sandstone, slate and coal beds",
                        new Climate(-15, -14, 16, 850),
                        "small glaciers",
                        List.of("broad rounded ridges", "ridges and valleys"),
                        List.of("coastal cliffs", "river terraces", "lagoons behind sandbars"), 0x9ab270),
                new Region("Kuril islands", "in common use",
                        new Line(45.2, 148, 44, 145.8, 45.458, 148.792, 46.042, 150.042, 50.3, 155.7, 50.7, 156.1,
                                47.1, 152.2, 49.125, 154.542, 49.375, 154.758, 50.792, 156.442, 43.775, 146.675,
                                50.858, 155.575).spots(),
                        "young lavas and ash",
                        new Climate(-6, -6, 11, 1100),
                        "small glaciers",
                        List.of("volcanic cone", "coastal cliffs"),
                        List.of("hot springs", "lakes in fallen craters"), 0x6ec475));
    }
}
