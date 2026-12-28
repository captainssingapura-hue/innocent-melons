package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the north of the plain and the Ural. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record NorthernPlainRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Lake hills of the eastern Baltic", "in common use",
                        new Line(55.8, 25).spots(),
                        "clay and stones left by ice, sand",
                        new Climate(-4, -2, 17.5, 650),
                        "ice sheet",
                        List.of("low mounds left by ice", "lakes behind old ice"),
                        List.of("gravel plain", "beaches and sandbars"), 0xbfcf89),
                new Region("Plain of Estonia, the Neva and the Ilmen", "in common use",
                        new Line(58.6, 29.5, 58.4, 22.5, 59.025, 22.625).spots(),
                        "flat limestone and sandstone under clay",
                        new Climate(-7, -3.5, 17.8, 670),
                        "ice sheet",
                        List.of("flat plain"),
                        List.of("bogs", "long limestone scarp", "lakes behind old ice"), 0xb7d495),
                new Region("Plain of the Onega and the Northern Dvina", "in common use",
                        new Line(62.5, 39.5).spots(),
                        "clay and sand left by ice; gypsum and limestone",
                        new Climate(-12, -10, 16.5, 570),
                        "ice sheet",
                        List.of("flat plain", "lakes behind old ice"),
                        List.of("bogs", "caves and sinkholes"), 0xcbc780),
                new Region("Uplands of Minsk, Smolensk and Moscow", "in common use",
                        new Line(54.6, 31.5).spots(),
                        "clay and stones of older ice",
                        new Climate(-7.5, -5, 18, 670),
                        "an older ice sheet",
                        List.of("low rounded hills", "low mounds left by ice"),
                        List.of("loess"), 0xbad18f),
                new Region("Low plains of the upper Volga and the Meshchera", "in common use",
                        new Line(57.6, 39.5).spots(),
                        "sand and clay",
                        new Climate(-10, -7.5, 18.5, 600),
                        "an older ice sheet",
                        List.of("flat plain"),
                        List.of("bogs", "wide valleys", "lakes behind old ice"), 0xc7cd85),
                new Region("Plain of the Dvina and the Vychegda", "in common use",
                        new Line(61.8, 47).spots(),
                        "clay and sand",
                        new Climate(-15, -12, 17, 560),
                        "an older ice sheet",
                        List.of("flat plain", "low rounded hills"),
                        List.of("bogs", "river terraces"), 0xc7d08d));
    }

    private List<Region> second() {
        return List.of(
                new Region("Uplands of the Vyatka and the Kama", "in common use",
                        new Line(58.3, 50).spots(),
                        "red clay and sandstone",
                        new Climate(-13, -11.5, 18.5, 560),
                        "an older ice sheet in the northwest",
                        List.of("low rounded hills", "high plain"),
                        List.of("deep gorges"), 0xc1d599),
                new Region("Timan ridge and Kanin", "in common use",
                        new Line(65, 50.5, 67.6, 44.8).spots(),
                        "old slate, limestone and lavas",
                        new Climate(-17, -13, 14, 520),
                        "an older ice sheet; the last one in the north",
                        List.of("broad rounded ridges"),
                        List.of("bogs", "deep gorges", "frozen ground in patterns"), 0xb5ad75),
                new Region("Low plain of the Pechora", "in common use",
                        new Line(66.3, 56, 69.425, 49.058, 69.175, 59.258).spots(),
                        "clay and sand",
                        new Climate(-18, -16, 13.5, 470),
                        "ice sheet in the north",
                        List.of("flat plain"),
                        List.of("bogs", "frozen ground in patterns", "hollows and lakes of thawed ice"), 0xccd496),
                new Region("Pay-Khoy and Novaya Zemlya", "in common use",
                        new Line(68.9, 64, 71.8, 54, 75, 59, 76.2, 66, 70, 59.3).spots(),
                        "slate and limestone",
                        new Climate(-18, -16, 6, 330),
                        "ice sheet; an ice cap still on the north island",
                        List.of("broad rounded ridges", "low rounded hills"),
                        List.of("ice caps", "frozen ground in patterns", "fjords"), 0x6b947b),
                new Region("Polar and Subpolar Ural", "in common use",
                        new Line(65.4, 60.7).spots(),
                        "changed rock and granite",
                        new Climate(-21, -18, 12, 750),
                        "small glaciers; some still",
                        List.of("sharp ridges and deep valleys", "broad rounded ridges"),
                        List.of("ice-carved peaks", "frozen ground in patterns", "wide valleys cut by ice"), 0xa1b779),
                new Region("Northern Ural", "in common use",
                        new Line(61.5, 59.2).spots(),
                        "changed rock and granite",
                        new Climate(-18, -17, 15, 750),
                        "small glaciers",
                        List.of("broad rounded ridges"),
                        List.of("round terraces cut by frost", "bogs"), 0x9ebd84));
    }

    private List<Region> third() {
        return List.of(
                new Region("Middle Ural", "in common use",
                        new Line(57.8, 59.4).spots(),
                        "changed rock, granite and limestone",
                        new Climate(-15, -14.5, 17.5, 560),
                        "none",
                        List.of("high plain", "low rounded hills"),
                        List.of("caves and sinkholes", "bare granite"), 0xcbc680),
                new Region("Southern Ural", "in common use",
                        new Line(54.2, 58.6).spots(),
                        "changed rock and quartzite; limestone in the west",
                        new Climate(-15.5, -14, 17.5, 520),
                        "none",
                        List.of("long parallel ridges", "high plateau"),
                        List.of("caves and sinkholes", "plateau cut by rivers"), 0xb3be86));
    }
}
