package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Iberia. Ground, warmth, rain and ice are from general knowledge, and rough. */
record IberianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Old rock of Galicia and northern Portugal", "the Hesperian massif of the schools",
                        new Line(42.3, -8).spots(),
                        "granite and slate",
                        new Climate(6, 9.5, 20, 1300),
                        "small glaciers on the highest",
                        List.of("broad rounded ridges", "low rounded hills"),
                        List.of("drowned valleys", "bare granite"), 0x69ad67),
                new Region("Cantabrian mountains", "in common use",
                        new Line(43.1, -5).spots(),
                        "limestone, shale and coal beds",
                        new Climate(5, 8.5, 18.5, 1200),
                        "small glaciers on the highest",
                        List.of("sharp ridges and deep valleys", "ridges and valleys"),
                        List.of("caves and sinkholes", "ice-carved peaks", "coastal cliffs"), 0x75b579),
                new Region("Pyrenees", "in common use",
                        new Line(42.7, 0.6).spots(),
                        "granite, changed rock and limestone",
                        new Climate(-1, 3, 17, 1200),
                        "large glaciers",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "caves and sinkholes", "deep gorges"), 0x78a85e),
                new Region("Basin of the Ebro", "in common use",
                        new Line(41.7, 0).spots(),
                        "gypsum, clay and river gravel",
                        new Climate(5, 7, 24.5, 360),
                        "none",
                        List.of("flat plain", "flat tops with cliffs round them"),
                        List.of("gullies in soft clay", "salt lakes"), 0xd5d69a),
                new Region("Ranges and coast of Catalonia", "in common use",
                        new Line(41.6, 2.2).spots(),
                        "granite, limestone and clay",
                        new Climate(7, 10, 24, 620),
                        "none",
                        List.of("low rounded hills", "ridges and valleys"),
                        List.of("round pillars of pebble rock", "river delta"), 0xb0b677),
                new Region("Iberian system", "in common use",
                        new Line(40.6, -1.3).spots(),
                        "limestone, sandstone and clay",
                        new Climate(2, 6, 21, 520),
                        "small glaciers on the highest",
                        List.of("high plateau", "ridges and valleys"),
                        List.of("caves and sinkholes", "deep gorges"), 0xb6bb80));
    }

    private List<Region> second() {
        return List.of(
                new Region("Northern Meseta", "in common use",
                        new Line(41.6, -4.8).spots(),
                        "clay, sand and flat limestone",
                        new Climate(3, 4, 21.5, 440),
                        "none",
                        List.of("high plain", "flat tops with cliffs round them"),
                        List.of("deep gorges"), 0xccd79e),
                new Region("Central ranges", "in common use",
                        new Line(40.35, -5.2).spots(),
                        "granite and changed rock",
                        new Climate(0, 6, 20, 900),
                        "small glaciers",
                        List.of("broad rounded ridges"),
                        List.of("bare granite", "ice-carved peaks"), 0x98ae68),
                new Region("Southern Meseta", "in common use",
                        new Line(39.2, -4.5, 38.3, -7.6).spots(),
                        "clay and flat limestone in the east; slate and granite in the west",
                        new Climate(5, 9, 26, 480),
                        "none",
                        List.of("high plain", "low rounded hills"),
                        List.of("volcanic craters", "shallow lakes"), 0xcbd496),
                new Region("Basin of the Tagus and Sado, with the coast", "in common use",
                        new Line(39, -8.6).spots(),
                        "sand and clay; limestone hills at the coast",
                        new Climate(9.5, 11, 22.5, 700),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("caves and sinkholes", "coastal cliffs", "drowned valleys"), 0xbdcc81),
                new Region("Basin of the Guadalquivir", "in common use",
                        new Line(37.3, -5.7).spots(),
                        "clay, marl and river silt",
                        new Climate(9, 11.5, 28, 550),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("marshes", "dunes"), 0xc8d08d),
                new Region("Betic ranges", "in common use",
                        new Line(37.3, -3).spots(),
                        "limestone, changed rock and marl",
                        new Climate(5, 12, 25, 480),
                        "small glaciers on the highest",
                        List.of("sharp ridges and deep valleys", "basins between mountains"),
                        List.of("gullies in soft clay", "caves and sinkholes", "ice-carved peaks"), 0xb5c28d));
    }

    private List<Region> third() {
        return List.of(
                new Region("Plain of Valencia", "own",
                        new Line(39.3, -0.6).spots(),
                        "river silt and gravel",
                        new Climate(10, 11.5, 26, 450),
                        "none",
                        List.of("flat plain"),
                        List.of("lagoons behind sandbars", "beaches and sandbars"), 0xcdbf84),
                new Region("Balearic islands", "in common use",
                        new Line(39.65, 3, 39.95, 4.05, 39, 1.4).spots(),
                        "folded limestone; flat limestone on Menorca",
                        new Climate(9.5, 11.5, 25, 480),
                        "none",
                        List.of("ridges and valleys", "flat plain"),
                        List.of("caves and sinkholes", "coastal cliffs"), 0xb7bf87));
    }
}
