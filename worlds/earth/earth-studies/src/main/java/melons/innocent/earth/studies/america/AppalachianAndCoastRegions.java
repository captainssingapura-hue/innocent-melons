package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the Appalachian lands and the coastal plains. Ground, warmth, rain and ice are from general
 * knowledge, and rough.
 */
record AppalachianAndCoastRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Lowlands by lakes Erie and Ontario", "the Eastern Lake part of Fenneman, in New York",
                        new Line(43.1, -77.5).spots(),
                        "clay and stones left by ice",
                        new Climate(-6, -3.5, 21, 950),
                        "ice sheet",
                        List.of("flat plain", "long hills shaped by ice"),
                        List.of("long limestone scarp", "lakes behind old ice"), 0xa2c878),
                new Region("Appalachian plateaus", "after Fenneman",
                        new Line(38.6, -81.5, 42, -77).spots(),
                        "flat sandstone, shale and coal beds",
                        new Climate(-5, 5, 22, 1150),
                        "ice sheet in the north only",
                        List.of("high plateau", "ridges and valleys"),
                        List.of("wide valleys", "long narrow lakes left by ice", "caves and sinkholes"), 0x79b06b),
                new Region("Ridges and valleys", "after Fenneman",
                        new Line(38, -79.3, 40.6, -77.3, 35.8, -84.4, 42.6, -73.9).spots(),
                        "folded sandstone, limestone and shale",
                        new Climate(-5, 7, 23, 1050),
                        "none, but in the north",
                        List.of("long parallel ridges"),
                        List.of("caves and sinkholes", "wide valleys"), 0x81b87a),
                new Region("Blue Ridge", "after Fenneman",
                        new Line(35.35, -83.1).spots(),
                        "old changed rock and granite",
                        new Climate(1.5, 3.5, 22, 1400),
                        "none",
                        List.of("broad rounded ridges"),
                        List.of("waterfalls", "bare domes of rock"), 0x61a458),
                new Region("Piedmont", "after Fenneman",
                        new Line(35.5, -80.5).spots(),
                        "old changed rock and granite under red clay",
                        new Climate(0, 8, 25.5, 1170),
                        "none",
                        List.of("low rounded hills"),
                        List.of("single hills over a worn plain"), 0x83ca7d),
                new Region("New England", "after Fenneman",
                        new Line(43.8, -71.8, 41.5, -71.6, 41.408, -70.608, 44.708, -66.808).spots(),
                        "changed rock and granite under stones left by ice",
                        new Climate(-11.5, -1.5, 20, 1100),
                        "ice sheet",
                        List.of("low rounded hills", "broad rounded ridges"),
                        List.of("ice-carved peaks", "lakes behind old ice", "coastal cliffs"), 0x80ad67));
    }

    private List<Region> second() {
        return List.of(
                new Region("Adirondacks", "after Fenneman",
                        new Line(44, -74.2).spots(),
                        "very old changed rock",
                        new Climate(-9, -8, 18, 1050),
                        "ice sheet",
                        List.of("broad rounded ridges", "lakes behind old ice"),
                        List.of("ice-carved peaks", "bare domes of rock"), 0x84b16f),
                new Region("Lowland of Lake Champlain and the upper Saint Lawrence", "after Fenneman",
                        new Line(44.85, -74.9).spots(),
                        "sea clay over flat limestone",
                        new Climate(-9, -7, 20.5, 880),
                        "ice sheet",
                        List.of("flat plain"),
                        List.of("low mounds left by ice"), 0xa2d18e),
                new Region("Atlantic coastal plain", "after Fenneman",
                        new Line(35, -77.6, 32.4, -82, 39.208, -75.542, 40.8, -73, 39.54, -75.13,
                                38.63, -76.79).spots(),
                        "sand and clay",
                        new Climate(0, 12, 27, 1180),
                        "none, but on Long Island",
                        List.of("flat plain"),
                        List.of("beaches and sandbars", "drowned river mouths", "swamps", "shallow round "
                                + "hollows with grass"), 0x8ac269),
                new Region("Florida", "the Floridian part of Fenneman's Coastal Plain",
                        new Line(28.2, -81.8).spots(),
                        "flat limestone under sand",
                        new Climate(12.5, 20, 27.8, 1330),
                        "none",
                        List.of("flat plain", "caves and sinkholes"),
                        List.of("lakes behind old ice", "swamps", "coral reefs", "beaches and sandbars"), 0x77c77f),
                new Region("Gulf coastal plain east of the Mississippi", "after Fenneman",
                        new Line(32, -88, 29.908, -89.492).spots(),
                        "sand, clay and chalk",
                        new Climate(2.5, 11.5, 27.3, 1450),
                        "none",
                        List.of("low rounded hills", "long scarps in steps"),
                        List.of("loess", "beaches and sandbars"), 0x69c168),
                new Region("Mississippi valley and delta", "after Fenneman",
                        new Line(34.5, -90.8, 29.8, -90.7, 29.525, -89.908).spots(),
                        "river silt and clay",
                        new Climate(2, 12, 27.5, 1380),
                        "none; its rivers carried the melted ice",
                        List.of("flat plain", "river delta"),
                        List.of("swamps", "lagoons behind sandbars", "river arms and lakes in a plain"), 0x6fc474));
    }

    private List<Region> third() {
        return List.of(
                new Region("Gulf coastal plain west of the Mississippi", "after Fenneman",
                        new Line(31.5, -94.8, 28.092, -96.892, 29.575, -91.892).spots(),
                        "sand and clay",
                        new Climate(7, 17, 28.8, 1050),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("lagoons behind sandbars", "beaches and sandbars", "hills over salt"), 0x8fce88));
    }
}
