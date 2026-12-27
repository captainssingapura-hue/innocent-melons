package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the islands of the North Atlantic. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record NorthAtlanticRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Azores", "in common use",
                        new Line(38.45, -28.3, 37.8, -25.4, 38.65, -28, 38.72, -27.2, 38.58, -28.7, 39.45, -31.2,
                                36.97, -25.1).spots(),
                        "young lavas and ash",
                        new Climate(14, 15.5, 21, 1100),
                        "none",
                        List.of("volcanic cone", "lakes in fallen craters"),
                        List.of("hot springs", "coastal cliffs"), 0x8dc879),
                new Region("Madeira", "in common use",
                        new Line(32.75, -17, 33.07, -16.35).spots(),
                        "young lavas",
                        new Climate(15, 16, 20.5, 900),
                        "none",
                        List.of("sharp ridges and deep valleys", "coastal cliffs"),
                        List.of("deep gorges"), 0x90ba7f),
                new Region("Cape Verde islands", "in common use",
                        new Line(15.1, -23.65, 17.05, -25.2, 16.625, -24.292, 16.1, -22.8, 16.72, -22.93,
                                14.93, -24.35, 15.208, -23.208).spots(),
                        "young and old lavas",
                        new Climate(22, 22.5, 26, 200),
                        "none",
                        List.of("volcanic cone", "sharp ridges and deep valleys"),
                        List.of("dunes", "lava flows"), 0xba9e7f),
                new Region("Bermuda", "in common use",
                        new Line(32.3, -64.78).spots(),
                        "dune limestone on an old volcano",
                        new Climate(18, 19, 27, 1450),
                        "none",
                        List.of("flat plain", "coral reefs"),
                        List.of("caves and sinkholes", "beaches and sandbars"), 0x74c684));
    }
}
