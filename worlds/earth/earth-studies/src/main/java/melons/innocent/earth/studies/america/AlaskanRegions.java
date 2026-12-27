package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Alaska. Ground, warmth, rain and ice are from general knowledge, and rough. */
record AlaskanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Arctic coastal plain", "after Wahrhaftig",
                        new Line(70.3, 207).spots(),
                        "sand, silt and ice in the ground",
                        new Climate(-27, -27, 6, 120),
                        "none",
                        List.of("flat plain", "hollows and lakes of thawed ice"),
                        List.of("frozen ground in patterns", "lakes behind old ice", "thick ice in the "
                                + "ground"), 0x96b3b1),
                new Region("Arctic foothills", "after Wahrhaftig",
                        new Line(69.2, 207).spots(),
                        "folded sandstone and shale",
                        new Climate(-24, -23, 11, 200),
                        "glaciers from the Brooks Range at their foot",
                        List.of("low rounded hills", "long ridges with one steep side"),
                        List.of("frozen ground in patterns"), 0xaec08b),
                new Region("Brooks Range", "after Wahrhaftig",
                        new Line(68, 208).spots(),
                        "folded limestone and slate",
                        new Climate(-25, -23, 11, 300),
                        "large glaciers; a few still",
                        List.of("sharp ridges and deep valleys", "wide valleys cut by ice"),
                        List.of("ice-carved peaks", "frozen ground in patterns", "caves and sinkholes"), 0x9eaf6a),
                new Region("Yukon Flats and the Porcupine", "after Wahrhaftig",
                        new Line(66.5, 215).spots(),
                        "river sand, silt and gravel",
                        new Climate(-29, -24, 16.5, 180),
                        "none",
                        List.of("flat plain", "river arms and lakes in a plain"),
                        List.of("frozen ground in patterns", "low rounded hills"), 0xd8cea1),
                new Region("Upland between the Yukon and the Tanana", "after Wahrhaftig",
                        new Line(64.8, 216, 62.658, 218.742).spots(),
                        "changed rock and granite under blown silt",
                        new Climate(-24, -19, 15.5, 300),
                        "none, but on the highest",
                        List.of("low rounded hills"),
                        List.of("frozen ground in patterns", "wide valleys"), 0xd2c090),
                new Region("Lowlands of the Tanana and the upper Kuskokwim", "after Wahrhaftig",
                        new Line(64.3, 210.5).spots(),
                        "river gravel, sand and silt",
                        new Climate(-23, -18, 16.5, 290),
                        "glaciers from the Alaska Range at its rim",
                        List.of("flat plain", "river arms and lakes in a plain"),
                        List.of("frozen ground in patterns", "dunes", "bogs"), 0xd4ca96));
    }

    private List<Region> second() {
        return List.of(
                new Region("Uplands of the Koyukuk and the Kuskokwim", "after Wahrhaftig",
                        new Line(65.8, 204, 67.092, 196.908, 62.3, 202.5).spots(),
                        "sandstone, slate and old lavas",
                        new Climate(-22, -18, 14.5, 400),
                        "none, but on the highest",
                        List.of("low rounded hills", "wide valleys"),
                        List.of("frozen ground in patterns", "bogs", "river arms and lakes in a plain"), 0xcfd89f),
                new Region("Seward Peninsula", "after Wahrhaftig",
                        new Line(65.3, 195.5).spots(),
                        "old changed rock and young lavas",
                        new Climate(-17, -15, 11, 400),
                        "small glaciers",
                        List.of("low rounded hills", "broad rounded ridges"),
                        List.of("frozen ground in patterns", "lava flows", "lagoons behind sandbars"), 0x80aa61),
                new Region("Delta of the Yukon and the Kuskokwim", "after Wahrhaftig",
                        new Line(61.5, 196.5, 60.1, 193.5).spots(),
                        "river silt and sand",
                        new Climate(-14, -13, 13, 450),
                        "none",
                        List.of("river delta", "flat plain"),
                        List.of("lakes behind old ice", "frozen ground in patterns", "small cones of lava"), 0xced497),
                new Region("Ahklun mountains", "after Wahrhaftig",
                        new Line(59.7, 199.5, 58.692, 199.108).spots(),
                        "sandstone, slate and old lavas",
                        new Climate(-10, -8, 12.5, 700),
                        "glaciers; a few still",
                        List.of("sharp ridges and deep valleys", "wide valleys cut by ice"),
                        List.of("long lakes in deep valleys"), 0xa8b475),
                new Region("Lowland of Bristol Bay", "after Wahrhaftig",
                        new Line(59.2, 202.7, 55.875, 198.925).spots(),
                        "sand and stones left by ice",
                        new Climate(-10, -7, 12.5, 600),
                        "glaciers from the Aleutian Range",
                        List.of("flat plain", "low mounds left by ice"),
                        List.of("lakes behind old ice", "beaches and sandbars"), 0xc3d08b),
                new Region("Alaska Range", "after Wahrhaftig",
                        new Line(62.95, 209, 63.4, 213.5).spots(),
                        "granite, slate and old lavas",
                        new Climate(-17, -12, 10, 900),
                        "large glaciers; many still",
                        List.of("sharp ridges and deep valleys", "glaciers"),
                        List.of("ice-carved peaks", "wide valleys cut by ice"), 0xd9e2ed));
    }

    private List<Region> third() {
        return List.of(
                new Region("Lowlands of the Susitna and the Copper River", "after Wahrhaftig",
                        new Line(62.2, 212.5, 60.5, 209.2).spots(),
                        "stones and clay left by ice and dammed lakes; young lavas in the east",
                        new Climate(-13, -8, 14, 500),
                        "wholly under glaciers",
                        List.of("flat plain", "low mounds left by ice"),
                        List.of("sharp ridges and deep valleys", "volcanic cone", "bogs"), 0xccc282),
                new Region("Chugach, Kenai and Kodiak mountains", "after Wahrhaftig",
                        new Line(61.2, 214, 57.5, 206.5, 59.958, 212.442, 60.408, 213.408, 60.375, 212.275,
                                56.558, 205.758, 60.025, 211.908, 56.492, 205.325).spots(),
                        "slate, sandstone and dark deep-sea rock",
                        new Climate(-7, -3, 12, 2200),
                        "wholly under glaciers; great ones still",
                        List.of("sharp ridges and deep valleys", "glaciers"),
                        List.of("fjords", "ice-carved peaks"), 0xd4dfea),
                new Region("Aleutian Range and islands", "after Wahrhaftig",
                        new Line(58.3, 205.2, 54.592, 195.775, 53.5, 193, 52.958, 191.208, 52.1, 186.5,
                                51.85, 183.4, 51.8, 182, 51.45, 179.1, 52, 177.5, 52.9, 173, 55.29, 197.87,
                                52.342, 185.775, 55.308, 199.225, 51.758, 182.808, 54.142, 194.025, 55.058, 199.925,
                                52.442, 173.642, 51.958, 179.608, 52.308, 187.475, 54.175, 194.425, 52.642, 189.325,
                                52.842, 190.242, 52.058, 183.892, 54.908, 197.675, 54.425, 197.225).spots(),
                        "young lavas and ash",
                        new Climate(-1, 0, 9.5, 1300),
                        "glaciers; many still in the east",
                        List.of("volcanic cone", "fjords"),
                        List.of("hot springs", "lakes in fallen craters", "coastal cliffs"), 0x729973),
                new Region("Islands of the Bering Sea", "after Wahrhaftig",
                        new Line(63.4, 189.7, 60.4, 187.3, 57.125, 189.725).spots(),
                        "young lavas and granite",
                        new Climate(-11, -11, 8.5, 450),
                        "none, but on the northern",
                        List.of("low rounded hills", "flat plain"),
                        List.of("small cones of lava", "coastal cliffs", "lagoons behind sandbars"), 0x7b9f85));
    }
}
