package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the islands of the southern Indian Ocean. Ground, warmth, rain and ice are from general
 * knowledge, and rough.
 */
record SouthernIndianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Kerguelen", "in common use",
                        new Line(-49.35, 69.4).spots(),
                        "old flat lavas",
                        new Climate(7.5, 5.5, 2, 850),
                        "ice cap; one still in the west",
                        List.of("flat tops with cliffs round them", "fjords"),
                        List.of("glaciers", "bogs"), 0x779c7d),
                new Region("Crozet and Prince Edward islands", "in common use",
                        new Line(-46.458, 51.792, -46.42, 52.2, -46.9, 37.75).spots(),
                        "young lavas",
                        new Climate(8, 6.5, 3.5, 2300),
                        "small glaciers",
                        List.of("volcanic cone", "coastal cliffs"),
                        List.of("bogs", "lava flows"), 0x81a490),
                new Region("Heard", "in common use",
                        new Line(-53.1, 73.5).spots(),
                        "young lavas under ice",
                        new Climate(3.5, 2, 0, 1300),
                        "glaciers, still",
                        List.of("volcanic cone", "glaciers"),
                        List.of("ice cliffs at the sea"), 0xc4dae3),
                new Region("Amsterdam and Saint Paul", "in common use",
                        new Line(-37.83, 77.55).spots(),
                        "young lavas",
                        new Climate(17, 14, 11, 1100),
                        "none",
                        List.of("volcanic cone", "coastal cliffs"),
                        List.of("bogs"), 0x8bcb7f));
    }
}
