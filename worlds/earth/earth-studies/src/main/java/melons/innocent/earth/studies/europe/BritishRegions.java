package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Britain and Ireland. Ground, warmth, rain and ice are from general knowledge, and rough. */
record BritishRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Northwest Highlands and Hebrides", "in common use",
                        new Line(57.6, -5, 58, -6.7, 57.3, -6.2, 56.45, -5.9, 57.625, -7.225).spots(),
                        "old changed rock and sandstone; old lavas on Skye and Mull",
                        new Climate(2, 4, 13.5, 1900),
                        "ice sheet",
                        List.of("ridges and valleys", "wide valleys cut by ice"),
                        List.of("ice-carved peaks", "bogs", "coastal cliffs"), 0x63ab69),
                new Region("Orkney and Shetland", "in common use",
                        new Line(59, -3.1, 60.4, -1.25, 60.658, -1.075).spots(),
                        "sandstone; old changed rock in Shetland",
                        new Climate(4, 4.5, 12.5, 1100),
                        "ice sheet",
                        List.of("low rounded hills"),
                        List.of("coastal cliffs", "drowned valleys"), 0x8acd86),
                new Region("Grampian Highlands", "in common use",
                        new Line(57, -4, 55.975, -5.908, 55.625, -5.308).spots(),
                        "granite and changed rock",
                        new Climate(0, 2, 13, 1100),
                        "ice sheet",
                        List.of("broad rounded ridges", "wide valleys cut by ice"),
                        List.of("ice-carved peaks", "bogs"), 0x83aa62),
                new Region("Central Lowlands of Scotland", "in common use",
                        new Line(55.9, -4).spots(),
                        "sandstone and coal beds; old lavas in the hills",
                        new Climate(3, 3.5, 15, 950),
                        "ice sheet",
                        List.of("flat plain", "low rounded hills"),
                        List.of("single hills of old lava"), 0x9ccd85),
                new Region("Southern Uplands", "in common use",
                        new Line(55.2, -3.6, 54.325, -4.442).spots(),
                        "shale and sandstone",
                        new Climate(2, 3, 14, 1200),
                        "ice sheet",
                        List.of("broad rounded ridges"),
                        List.of("bogs"), 0x75ac64),
                new Region("Pennines and Lake District", "in common use",
                        new Line(54.5, -2.6).spots(),
                        "limestone and sandstone; old lavas in the Lake District",
                        new Climate(2.5, 3.5, 14.5, 1300),
                        "ice sheet",
                        List.of("broad rounded ridges", "bogs"),
                        List.of("caves and sinkholes", "ice-carved peaks", "lakes behind old ice"), 0x69ad67));
    }

    private List<Region> second() {
        return List.of(
                new Region("Wales", "in common use",
                        new Line(52.4, -3.7, 53.3, -4.4).spots(),
                        "slate, sandstone and old lavas; coal beds in the south",
                        new Climate(3, 5, 15, 1400),
                        "ice sheet",
                        List.of("broad rounded ridges", "ridges and valleys"),
                        List.of("ice-carved peaks", "coastal cliffs"), 0x6fb182),
                new Region("Peninsula of the southwest", "in common use",
                        new Line(50.7, -4).spots(),
                        "slate and sandstone; granite in the moors",
                        new Climate(5, 6.5, 16, 1100),
                        "none",
                        List.of("low rounded hills", "high plain"),
                        List.of("bare granite", "coastal cliffs", "drowned valleys"), 0x94c36c),
                new Region("Midlands and vales of the north", "in common use",
                        new Line(52.6, -2, 54, -1.35).spots(),
                        "red sandstone and clay",
                        new Climate(4, 4.5, 16.5, 700),
                        "ice sheet, but in the far south",
                        List.of("flat plain", "low rounded hills"),
                        List.of("low mounds left by ice"), 0xb7d18e),
                new Region("Scarps and vales of southeastern England", "in common use",
                        new Line(51.6, -1.2, 53.2, -0.35, 51.1, 0.3, 50.675, -1.325).spots(),
                        "limestone, chalk and clay",
                        new Climate(4, 5, 17.5, 680),
                        "none in the south",
                        List.of("long ridges with one steep side", "flat plain"),
                        List.of("chalk cliffs", "dry valleys"), 0xaab575),
                new Region("East Anglia and the Fens", "in common use",
                        new Line(52.5, 0.8).spots(),
                        "clay left by ice over chalk; peat and silt in the Fens",
                        new Climate(4, 4.5, 17.5, 600),
                        "ice sheet of an older time",
                        List.of("flat plain"),
                        List.of("land under the level of the sea", "beaches and sandbars"), 0xc3d08b),
                new Region("Donegal and Sperrin mountains", "own",
                        new Line(54.9, -8).spots(),
                        "granite and changed rock",
                        new Climate(4.5, 5, 14.5, 1300),
                        "ice sheet",
                        List.of("broad rounded ridges", "bogs"),
                        List.of("coastal cliffs", "ice-carved peaks"), 0x72b37d));
    }

    private List<Region> third() {
        return List.of(
                new Region("Basalts of Antrim and Mourne", "own",
                        new Line(54.8, -6.3).spots(),
                        "old lavas; granite in the south",
                        new Climate(4, 4.5, 15, 950),
                        "ice sheet",
                        List.of("high plateau", "low rounded hills"),
                        List.of("columns of lava at the sea", "lake basins"), 0xa6c572),
                new Region("Mountains of Connacht", "own",
                        new Line(53.6, -9.7).spots(),
                        "granite and quartzite",
                        new Climate(5.5, 6, 14.5, 1500),
                        "ice sheet",
                        List.of("broad rounded ridges", "bogs"),
                        List.of("ice-carved peaks", "fjords"), 0x69ae76),
                new Region("Central lowland of Ireland", "in common use",
                        new Line(53.4, -7.8).spots(),
                        "limestone under clay left by ice",
                        new Climate(4.5, 5.5, 15.5, 900),
                        "ice sheet",
                        List.of("flat plain", "bogs"),
                        List.of("long ridges of gravel", "caves and sinkholes", "low mounds left by ice"), 0xa8c97a),
                new Region("Ridges of Munster", "in common use",
                        new Line(52, -9).spots(),
                        "red sandstone and limestone",
                        new Climate(6, 7, 15.5, 1300),
                        "ice caps",
                        List.of("long parallel ridges"),
                        List.of("drowned valleys", "ice-carved peaks"), 0x69ad67),
                new Region("Mountains of Leinster", "in common use",
                        new Line(52.8, -6.5).spots(),
                        "granite and slate",
                        new Climate(5, 6, 15.5, 1000),
                        "ice sheet",
                        List.of("broad rounded ridges"),
                        List.of("wide valleys cut by ice"), 0x86b87c));
    }
}
