package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the Balkans and Greece. Ground, warmth, rain and ice are from general knowledge, and rough. */
record BalkanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Balkan range and the hills of eastern Serbia", "in common use",
                        new Line(42.75, 24.8, 43.9, 21.9).spots(),
                        "limestone, sandstone and granite",
                        new Climate(-3, -1, 19, 750),
                        "none",
                        List.of("broad rounded ridges", "ridges and valleys"),
                        List.of("caves and sinkholes", "deep gorges"), 0xa4b473),
                new Region("Plain of Thrace", "in common use",
                        new Line(42.2, 25.6).spots(),
                        "river silt and gravel",
                        new Climate(0.5, 2.5, 23.5, 540),
                        "none",
                        List.of("flat plain"),
                        List.of("low rounded hills"), 0xc9d18d),
                new Region("Rhodope, Rila and Pirin", "in common use",
                        new Line(41.7, 24.2).spots(),
                        "old changed rock and granite; marble",
                        new Climate(-3, 1, 17, 750),
                        "small glaciers",
                        List.of("broad rounded ridges", "sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "deep gorges", "caves and sinkholes"), 0x9ebd84),
                new Region("Valleys of the Morava and Vardar", "in common use",
                        new Line(43.3, 21.4, 41.7, 21.9).spots(),
                        "old changed rock; lake clay in the basins",
                        new Climate(-1, 2.5, 22, 560),
                        "none",
                        List.of("ridges and valleys", "basins between mountains"),
                        List.of("old lava hills", "deep gorges"), 0xb4b073),
                new Region("Karst of the Dinaric ranges and Dalmatia", "in common use",
                        new Line(44.4, 15.9, 42.8, 18.6, 44.858, 14.392, 43.325, 16.558, 43.175, 16.592,
                                43.975, 15.092).spots(),
                        "folded limestone",
                        new Climate(-1, 7, 21, 1400),
                        "ice caps on the highest",
                        List.of("caves and sinkholes", "long hollows with flat floors"),
                        List.of("long parallel ridges", "drowned ridges", "deep gorges"), 0x74c684),
                new Region("Inner Dinaric ranges of Bosnia and Serbia", "in common use",
                        new Line(44.1, 18.2).spots(),
                        "shale, sandstone, dark deep-sea rock and limestone",
                        new Climate(-1.5, -1, 19, 900),
                        "small glaciers on the highest",
                        List.of("ridges and valleys"),
                        List.of("deep gorges", "caves and sinkholes"), 0x95b16e));
    }

    private List<Region> second() {
        return List.of(
                new Region("Lowland of Albania", "in common use",
                        new Line(41, 19.7).spots(),
                        "river silt and clay",
                        new Climate(7, 8.5, 24, 1000),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("lagoons behind sandbars"), 0x99ca7d),
                new Region("Pindus and the highlands of Albania", "in common use",
                        new Line(40, 20.8, 41.7, 20.4, 38.258, 20.542, 39.742, 19.792).spots(),
                        "limestone, shale and dark deep-sea rock",
                        new Climate(0, 6, 21, 1200),
                        "small glaciers",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "deep gorges", "basins between mountains"), 0x75b579),
                new Region("Plains of Macedonia and Thrace", "in common use",
                        new Line(40.75, 22.6, 41.02, 24.6, 39.942, 25.158, 40.708, 24.625).spots(),
                        "river silt; granite and changed rock in the hills",
                        new Climate(4, 6, 25.5, 480),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("river delta"), 0xccc183),
                new Region("Plains and ranges of eastern Greece", "in common use",
                        new Line(39.5, 22.3, 38.1, 23.7, 38.6, 23.9, 37.842, 24.892, 38.908, 24.508).spots(),
                        "limestone, changed rock and river silt",
                        new Climate(5, 9.5, 27, 480),
                        "none",
                        List.of("basins between mountains", "ridges and valleys"),
                        List.of("caves and sinkholes", "pillars of pebble rock"), 0xb7bf87),
                new Region("Peloponnese", "in common use",
                        new Line(37.5, 22.2, 37.792, 20.758, 36.242, 22.975).spots(),
                        "limestone, shale and changed rock",
                        new Climate(5, 10.5, 26, 700),
                        "none",
                        List.of("sharp ridges and deep valleys", "basins between mountains"),
                        List.of("caves and sinkholes", "river terraces"), 0xa8b475),
                new Region("Islands of the Aegean", "in common use",
                        new Line(37.1, 25.5, 39.2, 26.2, 36.3, 28, 38.4, 26, 35.525, 27.158, 36.708, 24.475,
                                37.058, 25.192, 37.592, 25.175, 36.842, 25.892).spots(),
                        "changed rock, marble, granite and lavas",
                        new Climate(9.5, 12, 26, 480),
                        "none",
                        List.of("low rounded hills", "coastal cliffs"),
                        List.of("a crater under the sea", "beaches and sandbars"), 0xcfd18f));
    }

    private List<Region> third() {
        return List.of(
                new Region("Crete", "in common use",
                        new Line(35.25, 24.8).spots(),
                        "limestone and changed rock",
                        new Climate(11, 12.5, 26.5, 650),
                        "none",
                        List.of("sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "deep gorges"), 0xa7bf88));
    }
}
