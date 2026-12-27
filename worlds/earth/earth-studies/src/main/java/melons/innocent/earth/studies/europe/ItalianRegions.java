package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Italy. Ground, warmth, rain and ice are from general knowledge, and rough. */
record ItalianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Plain of the Po and Veneto", "in common use",
                        new Line(45.1, 10.2).spots(),
                        "river gravel, sand and silt",
                        new Climate(2, 3.5, 24.5, 800),
                        "glaciers from the Alps at its northern rim",
                        List.of("flat plain"),
                        List.of("low mounds left by ice", "river delta", "lagoons behind sandbars"), 0xb3ca7e),
                new Region("Northern Apennines and Liguria", "in common use",
                        new Line(44.3, 10.2, 42.6, 13.2).spots(),
                        "sandstone and shale; limestone in the south",
                        new Climate(2, 6, 21.5, 1100),
                        "small glaciers on the highest",
                        List.of("ridges and valleys", "sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "gullies in soft clay", "ice-carved peaks"), 0x7eb06d),
                new Region("Hills and volcanoes of the Tyrrhenian side", "own",
                        new Line(43.2, 11.2, 41.5, 13.2, 42.775, 10.375).spots(),
                        "clay, sandstone and volcanic ash",
                        new Climate(6.5, 9.5, 24.5, 800),
                        "none",
                        List.of("low rounded hills", "crater lakes and old volcanoes"),
                        List.of("flat plain", "volcanic cone", "hot springs"), 0xaad291),
                new Region("Hills of the Adriatic side", "own",
                        new Line(43.2, 13.4, 42.1, 14.4).spots(),
                        "clay, marl and sandstone",
                        new Climate(5.5, 7.5, 24, 700),
                        "none",
                        List.of("low rounded hills", "ridges and valleys"),
                        List.of("gullies in soft clay"), 0xabb16f),
                new Region("Southern Apennines", "in common use",
                        new Line(40.8, 15.3).spots(),
                        "limestone, clay and sandstone",
                        new Climate(4, 8, 23, 900),
                        "small glaciers on the highest",
                        List.of("ridges and valleys"),
                        List.of("caves and sinkholes", "gullies in soft clay", "volcanic cone"), 0x91b77a),
                new Region("Plains and tablelands of Apulia", "in common use",
                        new Line(40.9, 16.8, 41.4, 15.7).spots(),
                        "flat limestone; clay and sand in the north",
                        new Climate(7.5, 9.5, 25.5, 580),
                        "none",
                        List.of("flat plain", "high plain"),
                        List.of("caves and sinkholes", "coastal cliffs"), 0xc9cd86));
    }

    private List<Region> second() {
        return List.of(
                new Region("Calabria", "own",
                        new Line(39.2, 16.5).spots(),
                        "granite and changed rock",
                        new Climate(7, 11, 25, 900),
                        "none",
                        List.of("high plateau", "sharp ridges and deep valleys"),
                        List.of("river terraces", "gullies in soft clay"), 0x93b474),
                new Region("Mountains of northern Sicily", "in common use",
                        new Line(37.9, 14.3).spots(),
                        "limestone, clay, changed rock and young lavas",
                        new Climate(7, 11.5, 25.5, 750),
                        "none, but on Etna",
                        List.of("ridges and valleys"),
                        List.of("volcanic cone", "lava flows", "caves and sinkholes"), 0x9ebd84),
                new Region("Hills of southern Sicily", "own",
                        new Line(37.35, 13.9).spots(),
                        "clay, gypsum and limestone",
                        new Climate(8, 12, 26, 520),
                        "none",
                        List.of("low rounded hills", "high plateau"),
                        List.of("gullies in soft clay", "caves and sinkholes", "deep gorges"), 0xccc381),
                new Region("Sardinia", "in common use",
                        new Line(40, 9).spots(),
                        "granite, old lavas and limestone",
                        new Climate(7, 10, 24.5, 600),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("bare granite", "caves and sinkholes", "coastal cliffs"), 0xc0d291),
                new Region("Corsica", "in common use",
                        new Line(42.1, 9.1).spots(),
                        "granite and changed rock",
                        new Climate(5, 9, 23, 850),
                        "small glaciers",
                        List.of("sharp ridges and deep valleys"),
                        List.of("bare granite", "ice-carved peaks", "red towers of rock at the sea"), 0x9ab270),
                new Region("Malta", "in common use",
                        new Line(35.9, 14.4).spots(),
                        "flat limestone and clay",
                        new Climate(12.5, 12.5, 26.5, 550),
                        "none",
                        List.of("flat tops with cliffs round them"),
                        List.of("coastal cliffs", "caves and sinkholes"), 0xc8d08d));
    }
}
