package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the Pacific side and the dry basins. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record PacificAndBasinRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Pacific coast ranges of Oregon and Washington", "the Pacific Border of Fenneman",
                        new Line(45.2, -123.8, 47.7, -123.7).spots(),
                        "sandstone and old sea lavas",
                        new Climate(4.5, 8, 15.5, 2200),
                        "small glaciers still on the northern",
                        List.of("low rounded hills", "ridges and valleys"),
                        List.of("beaches and sandbars", "coastal cliffs", "ice-carved peaks"), 0x63ab69),
                new Region("Trough of the Puget Sound and the Willamette", "the Puget Trough of Fenneman",
                        new Line(44.9, -123, 47.275, -122.3, 48.6, -122.4).spots(),
                        "river silt and stones left by ice",
                        new Climate(4.5, 5, 19, 1050),
                        "ice sheet in the north; floods from a dammed lake in the south",
                        List.of("flat plain", "low mounds left by ice"),
                        List.of("long hills shaped by ice"), 0x8fce88),
                new Region("Cascade Range", "after Fenneman",
                        new Line(47.8, -121, 44, -122.1).spots(),
                        "young lavas and ash; granite in the north",
                        new Climate(-3, 1.5, 14.5, 2000),
                        "glaciers; many still",
                        List.of("volcanic cone", "sharp ridges and deep valleys"),
                        List.of("lava flows", "lakes in fallen craters", "ice-carved peaks"), 0x61a458),
                new Region("Klamath Mountains", "after Fenneman",
                        new Line(41.6, -123.3).spots(),
                        "old deep-sea rock and granite",
                        new Climate(3, 5, 20, 1300),
                        "small glaciers",
                        List.of("ridges and valleys", "sharp ridges and deep valleys"),
                        List.of("caves and sinkholes"), 0x6cb071),
                new Region("Coast Ranges of California", "after Fenneman",
                        new Line(38.9, -123, 36.2, -121.2).spots(),
                        "broken sandstone and shale",
                        new Climate(8.5, 12.5, 17.5, 700),
                        "none",
                        List.of("long parallel ridges", "low rounded hills"),
                        List.of("coastal cliffs", "lines of shifted land along a break", "beaches and "
                                + "sandbars"), 0xa8b475),
                new Region("Great valley of California", "after Fenneman",
                        new Line(37, -120.4).spots(),
                        "river silt and sand",
                        new Climate(7.5, 9, 26, 350),
                        "none",
                        List.of("flat plain"),
                        List.of("fans of gravel at the foot", "swamps"), 0xd3cd94));
    }

    private List<Region> second() {
        return List.of(
                new Region("Sierra Nevada", "after Fenneman",
                        new Line(38, -119.8).spots(),
                        "granite and changed rock",
                        new Climate(-1, 3, 17, 1000),
                        "ice cap",
                        List.of("tilted block", "sharp ridges and deep valleys"),
                        List.of("bare granite", "ice-carved peaks", "waterfalls"), 0x86b87c),
                new Region("Ranges and basins of southern California", "after Fenneman",
                        new Line(34.2, -118.3, 33.3, -116.9, 34.042, -119.792, 33.975, -120.108, 33.375, -118.425,
                                32.875, -118.475).spots(),
                        "granite and young sandstone",
                        new Climate(12.5, 14, 23, 400),
                        "none",
                        List.of("sharp ridges and deep valleys", "basins between mountains"),
                        List.of("fans of gravel at the foot", "river terraces", "beaches and sandbars"), 0xb7a779),
                new Region("Plateau of the Columbia", "the Walla Walla part of Fenneman's Columbia Plateau",
                        new Line(46.8, -119.3).spots(),
                        "flat old lavas under blown silt",
                        new Climate(-3.5, 0, 22.5, 250),
                        "swept by floods from a dammed lake",
                        List.of("flat tops with cliffs round them", "low rounded hills"),
                        List.of("plains swept by great floods from dammed lakes", "deep gorges", "loess"), 0xd7d19e),
                new Region("Blue Mountains", "after Fenneman",
                        new Line(45, -118.5).spots(),
                        "old lavas and changed rock",
                        new Climate(-4, -3, 18, 550),
                        "small glaciers on the highest",
                        List.of("high plateau", "broad rounded ridges"),
                        List.of("deep gorges", "ice-carved peaks"), 0xb6b77a),
                new Region("Lava plains of the Snake River and Oregon", "the Payette, Snake River and Harney "
                                + "parts of Fenneman",
                        new Line(43, -116.5, 43.4, -120.3, 43.3, -113.5).spots(),
                        "young lavas and lake beds",
                        new Climate(-2, -3, 21.5, 270),
                        "none; swept by the flood of a great lake",
                        List.of("lava flows", "flat tops with cliffs round them"),
                        List.of("deep gorges", "volcanic cone", "salt flats and lakes"), 0xd5c997),
                new Region("Great Basin", "after Fenneman",
                        new Line(39.5, -116.5).spots(),
                        "limestone and old lavas; clay and salt in the basins",
                        new Climate(-3.5, 3, 22.5, 230),
                        "glaciers on the highest; great lakes in the basins",
                        List.of("basins between mountains"),
                        List.of("salt flats and lakes", "fans of gravel at the foot", "old shorelines"), 0xdad8a5));
    }

    private List<Region> third() {
        return List.of(
                new Region("Deserts of the Mojave and the Sonora", "after Fenneman",
                        new Line(34.7, -115.5, 33, -113).spots(),
                        "granite, old lavas and gravel",
                        new Climate(8, 13.5, 32.5, 140),
                        "none",
                        List.of("basins between mountains", "hills standing alone"),
                        List.of("fans of gravel at the foot", "salt flats and lakes", "dunes"), 0xd1ad8f),
                new Region("Basins and ranges of the Rio Grande", "the Mexican highland and Sacramento parts "
                                + "of Fenneman",
                        new Line(32.8, -107).spots(),
                        "old lavas, limestone and gravel",
                        new Climate(2.5, 9, 26, 270),
                        "none",
                        List.of("basins between mountains"),
                        List.of("salt flats and lakes", "white dunes of gypsum", "lava flows"), 0xd7d29d));
    }
}
