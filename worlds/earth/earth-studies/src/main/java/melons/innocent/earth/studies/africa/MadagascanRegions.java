package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of Madagascar and the islands round it. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record MadagascanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("High plateau of Madagascar", "in common use",
                        new Line(-19.3, 46.9).spots(),
                        "granite, very old rock and young lavas",
                        new Climate(21, 21, 14.5, 1350),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("bare granite", "hollows torn by water in red earth", "volcanic cone"), 0x70c572),
                new Region("Eastern slope and coast", "in common use",
                        new Line(-18, 49.1, -16.908, 49.908).spots(),
                        "granite and very old rock",
                        new Climate(26.5, 26, 20.5, 2900),
                        "none",
                        List.of("long scarps in steps", "low rounded hills"),
                        List.of("lagoons behind sandbars", "beaches and sandbars"), 0x7bc991),
                new Region("North of Madagascar and the Tsaratanana", "in common use",
                        new Line(-13.8, 49.3, -14.758, 49.925, -13.325, 48.258).spots(),
                        "very old rock, limestone and young lavas",
                        new Climate(26.5, 26, 22.5, 1700),
                        "none",
                        List.of("broad rounded ridges", "volcanic cone"),
                        List.of("caves and sinkholes", "lagoons behind sandbars"), 0x61a458),
                new Region("Basins of the west", "in common use",
                        new Line(-17, 45.3, -21.5, 44.2).spots(),
                        "sandstone and limestone",
                        new Climate(28, 27.5, 23, 950),
                        "none",
                        List.of("long ridges with one steep side", "flat plain"),
                        List.of("caves and sinkholes", "mangroves", "deep gorges"), 0x8cb678),
                new Region("Androy and the Mahafaly tableland", "in common use",
                        new Line(-24.6, 45.2).spots(),
                        "limestone and sand",
                        new Climate(27.5, 27, 20.5, 450),
                        "none",
                        List.of("flat tops with cliffs round them", "flat plain"),
                        List.of("caves and sinkholes", "dunes"), 0xcfc98a),
                new Region("Comoros", "in common use",
                        new Line(-11.65, 43.35, -12.292, 43.708, -12.22, 44.42, -12.8, 45.15).spots(),
                        "young and old lavas",
                        new Climate(26.5, 26.5, 23.5, 2000),
                        "none",
                        List.of("volcanic cone"),
                        List.of("coral reefs", "lava flows", "beaches and sandbars"), 0x6ec475));
    }

    private List<Region> second() {
        return List.of(
                new Region("Mascarene islands", "in common use",
                        new Line(-21.1, 55.5, -20.3, 57.6, -19.7, 63.42).spots(),
                        "young and old lavas",
                        new Climate(25.5, 25, 19.5, 1900),
                        "none",
                        List.of("volcanic cone", "deep gorges"),
                        List.of("coral reefs", "waterfalls", "lakes in fallen craters"), 0x6fb182),
                new Region("Seychelles", "in common use",
                        new Line(-4.68, 55.48, -4.33, 55.73, -5.608, 53.692).spots(),
                        "very old granite; coral limestone on the far islands",
                        new Climate(27, 27, 25.5, 2000),
                        "none",
                        List.of("bare granite", "low islands of coral"),
                        List.of("coral reefs", "beaches and sandbars"), 0x6cbf61));
    }
}
