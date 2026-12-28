package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the Caribbean islands. Ground, warmth, rain and ice are from general knowledge, and rough. */
record CaribbeanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Plains and low hills of Cuba", "in common use",
                        new Line(22.708, -81.792, 21.3, -78, 21.7, -82.85, 22.492, -78.408, 22.358, -78.142,
                                21.592, -82.042, 23.192, -78.725).spots(),
                        "flat limestone and red clay",
                        new Climate(22, 23.5, 28, 1350),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("caves and sinkholes", "coral reefs", "mangroves"), 0x70c572),
                new Region("Hills of Pinar del Rio", "in common use",
                        new Line(22.6, -83.8).spots(),
                        "limestone and slate",
                        new Climate(22, 22, 27.5, 1500),
                        "none",
                        List.of("caves and sinkholes", "low rounded hills"),
                        List.of("mangroves"), 0x7bc991),
                new Region("Mountains of eastern Cuba", "in common use",
                        new Line(20.05, -76.5, 20.4, -75).spots(),
                        "old lavas and dark deep-sea rock",
                        new Climate(22, 22.5, 26, 1500),
                        "none",
                        List.of("sharp ridges and deep valleys", "ridges and valleys"),
                        List.of("river terraces", "coral reefs", "iron crust on flat tops"), 0x61a458),
                new Region("Bahamas and Turks", "in common use",
                        new Line(24.8, -78, 26.625, -78.258, 26.4, -77.1, 23.3, -75.1, 22.6, -74, 21.042, -73.292,
                                21.8, -71.75, 24.4, -75.5, 22.4, -73.1, 25.03, -77.4, 24.208, -77.692,
                                24.742, -76.225, 23.642, -75.958, 23.692, -74.875, 24.058, -74.475, 25.542, -77.792,
                                21.808, -72.292, 24.625, -75.658, 25.492, -76.675, 26.758, -77.392, 21.492, -72.992,
                                25.092, -76.242).spots(),
                        "flat coral limestone",
                        new Climate(21, 24.5, 28.5, 1100),
                        "none",
                        List.of("flat plain", "caves and sinkholes"),
                        List.of("coral reefs", "beaches and sandbars", "salt flats and lakes"), 0x8bcb7f),
                new Region("Jamaica", "in common use",
                        new Line(18.15, -77.3).spots(),
                        "limestone; old lavas and slate in the east",
                        new Climate(23.5, 24, 27, 1950),
                        "none",
                        List.of("caves and sinkholes", "ridges and valleys"),
                        List.of("round hollows in limestone", "deep gorges"), 0x5fa85d),
                new Region("Cayman islands", "in common use",
                        new Line(19.32, -81.2).spots(),
                        "flat coral limestone",
                        new Climate(25, 25, 28.5, 1400),
                        "none",
                        List.of("flat plain", "coral reefs"),
                        List.of("mangroves", "caves and sinkholes"), 0x6ec475));
    }

    private List<Region> second() {
        return List.of(
                new Region("Mountains of Hispaniola", "in common use",
                        new Line(18.9, -71, 18.4, -73.5, 18.808, -72.992, 20.058, -72.842).spots(),
                        "old lavas, granite and limestone",
                        new Climate(20, 20.5, 24, 1400),
                        "small glaciers known on the highest",
                        List.of("sharp ridges and deep valleys", "basins between mountains"),
                        List.of("caves and sinkholes", "land under the level of the sea"), 0x6fb182),
                new Region("Cibao, the north coast and the eastern plain of Hispaniola", "in common use",
                        new Line(19.7, -70.8, 18.75, -69.5, 19.35, -70.4).spots(),
                        "river clay, limestone and sandstone",
                        new Climate(23.5, 24, 27, 1500),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("caves and sinkholes", "beaches and sandbars"), 0x6cbf61),
                new Region("Puerto Rico and the Virgin Islands", "in common use",
                        new Line(18.2, -66.4, 18.34, -64.93, 17.73, -64.75, 18.43, -64.62, 18.142, -65.425).spots(),
                        "old lavas and granite; limestone in the north",
                        new Climate(23, 23.5, 26.5, 1700),
                        "none",
                        List.of("ridges and valleys", "low rounded hills"),
                        List.of("caves and sinkholes", "coral reefs"), 0x69ae76),
                new Region("Outer islands of the Lesser Antilles", "in common use",
                        new Line(17.08, -61.8, 17.63, -61.8, 16.32, -61.4, 15.93, -61.27, 13.17, -59.55,
                                18.125, -63.042, 18.07, -63.05).spots(),
                        "flat coral limestone over old lavas",
                        new Climate(24.5, 25.5, 27, 1250),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("coral reefs", "beaches and sandbars", "caves and sinkholes"), 0x7dc36d),
                new Region("Volcanic islands of the Lesser Antilles", "in common use",
                        new Line(16.15, -61.7, 15.42, -61.35, 14.65, -61, 13.88, -60.97, 13.25, -61.2,
                                12.12, -61.68, 17.375, -62.792, 16.73, -62.18).spots(),
                        "young lavas and ash",
                        new Climate(23.5, 24.5, 25.5, 2500),
                        "none",
                        List.of("volcanic cone", "sharp ridges and deep valleys"),
                        List.of("hot springs", "waterfalls", "necks of old volcanoes"), 0x63ab69));
    }
}
