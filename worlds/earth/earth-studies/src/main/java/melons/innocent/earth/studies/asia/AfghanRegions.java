package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Afghanistan. Ground, warmth, rain and ice are from general knowledge, and rough. */
record AfghanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Plain at the foot of the northern Hindu Kush", "own; the northern plains of others",
                        new Line(36.7, 67.2).spots(),
                        "loess, gravel and sand",
                        new Climate(3, 4, 30, 220),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("dunes", "river fans"), 0xd0b18c),
                new Region("Hindu Kush and Badakhshan", "in common use",
                        new Line(35.6, 69, 36.9, 70.9, 35.5, 66.5).spots(),
                        "granite, changed rock and limestone",
                        new Climate(-7, -3, 20, 400),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "deep gorges", "landslide lakes"), 0xbdc08a),
                new Region("Hazarajat and the central hills", "in common use",
                        new Line(33.4, 65.6).spots(),
                        "limestone, shale and granite",
                        new Climate(-5, 1, 22, 280),
                        "small glaciers on the highest",
                        List.of("sharp ridges and deep valleys", "wide valleys"),
                        List.of("deep gorges", "caves and sinkholes"), 0xbcac83),
                new Region("Valleys of Kabul and Ghazni", "own; the eastern hills of others",
                        new Line(33.7, 69).spots(),
                        "changed rock and shale; gravel in the basins",
                        new Climate(-3, 7, 27, 310),
                        "none",
                        List.of("basins between mountains", "ridges and valleys"),
                        List.of("fans of gravel at the foot", "river terraces"), 0xbfb687),
                new Region("Dasht-e Margo and Registan", "the southern plateau of others",
                        new Line(30.6, 64.9, 31.3, 62.9).spots(),
                        "gravel and clay north of the Helmand, sand south of it",
                        new Climate(6, 8, 33, 100),
                        "none",
                        List.of("gravel plain", "dunes"),
                        List.of("clay cut by the wind"), 0xdcd3aa),
                new Region("Sistan basin", "in common use",
                        new Line(31.1, 61.2).spots(),
                        "lake clay and river silt",
                        new Climate(8, 9, 34, 60),
                        "none",
                        List.of("basins between mountains", "flat plain"),
                        List.of("lakes that come and go", "clay cut by the wind"), 0xd2aa92));
    }
}
