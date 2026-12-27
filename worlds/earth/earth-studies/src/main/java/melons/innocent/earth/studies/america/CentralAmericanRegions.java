package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Central America. Ground, warmth, rain and ice are from general knowledge, and rough. */
record CentralAmericanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Highlands of Chiapas, Guatemala and Honduras", "a province of the Mexican survey, "
                                + "gone on with",
                        new Line(16.5, -92.5, 14.7, -87).spots(),
                        "limestone, old changed rock and old lavas",
                        new Climate(18.5, 21.5, 21, 1500),
                        "none, or small caps on the highest",
                        List.of("ridges and valleys", "basins between mountains"),
                        List.of("caves and sinkholes", "volcanic cone", "deep gorges"), 0x61a458),
                new Region("Volcanic line and Pacific coast of Central America", "the Central American range "
                                + "of the Mexican survey, gone on with",
                        new Line(14.2, -90.8).spots(),
                        "young lavas and ash, river sand",
                        new Climate(25, 27, 26.5, 1700),
                        "none",
                        List.of("volcanic cone", "flat plain"),
                        List.of("hot springs", "lakes in fallen craters", "beaches and sandbars"), 0x74c684),
                new Region("Mosquito coast", "in common use",
                        new Line(14.5, -83.8).spots(),
                        "sand, clay and gravel",
                        new Climate(25.5, 27.5, 27, 2800),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("lagoons behind sandbars", "beaches and sandbars"), 0x69c168),
                new Region("Mountains and volcanoes of Costa Rica and western Panama", "the Talamanca in common use",
                        new Line(9.5, -83.7).spots(),
                        "granite, old lavas and young ash",
                        new Climate(19, 20.5, 20, 2700),
                        "small glaciers on the highest",
                        List.of("sharp ridges and deep valleys", "volcanic cone"),
                        List.of("hot springs", "waterfalls", "ice-carved peaks"), 0x63ab69),
                new Region("Caribbean plain of Costa Rica", "in common use",
                        new Line(10.6, -83.8).spots(),
                        "river silt and old lava",
                        new Climate(25, 27, 26, 3800),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("lagoons behind sandbars"), 0x7bc991),
                new Region("Pacific hills and peninsulas of Costa Rica and Panama", "own",
                        new Line(9.9, -85.3, 8, -81.2, 7.492, -81.792).spots(),
                        "dark deep-sea rock and sandstone",
                        new Climate(26.5, 28, 26.5, 2400),
                        "none",
                        List.of("low rounded hills", "flat plain"),
                        List.of("beaches and sandbars", "mangroves"), 0x6cbf61));
    }

    private List<Region> second() {
        return List.of(
                new Region("Isthmus of Panama", "in common use",
                        new Line(9.042, -79.208, 8.392, -78.908).spots(),
                        "old lavas and sandstone",
                        new Climate(26, 27.5, 26.5, 2400),
                        "none",
                        List.of("low rounded hills", "ridges and valleys"),
                        List.of("mangroves", "lakes made by people", "hills standing alone"), 0x69ae76));
    }
}
