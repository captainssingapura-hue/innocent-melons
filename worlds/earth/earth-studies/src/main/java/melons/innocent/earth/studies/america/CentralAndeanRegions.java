package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the central Andes and the desert coast. Ground, warmth, rain and ice are from general knowledge,
 * and rough.
 */
record CentralAndeanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Desert coast of Peru", "in common use",
                        new Line(-7.958, -79.125, -14.2, -75.9).spots(),
                        "sand, gravel and old lavas",
                        new Climate(25.5, 21, 17, 30),
                        "none",
                        List.of("flat plain", "dunes"),
                        List.of("river valleys green in a desert", "coastal cliffs", "high plateau"), 0xd8bea0),
                new Region("Western chain of Peru", "in common use",
                        new Line(-9.4, -77.6).spots(),
                        "old lavas, granite and limestone",
                        new Climate(11, 11, 9, 700),
                        "glaciers; many still",
                        List.of("sharp ridges and deep valleys", "deep gorges"),
                        List.of("ice-carved peaks", "lake basins", "pillars of rock in groups"), 0x6fb182),
                new Region("Eastern chains and forest slopes of Peru", "in common use",
                        new Line(-12.8, -73, -6.5, -77.3).spots(),
                        "folded slate, limestone and granite",
                        new Climate(15, 15, 13.5, 1500),
                        "glaciers; some still",
                        List.of("ridges and valleys", "sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "long parallel ridges", "caves and sinkholes"), 0x61a458),
                new Region("Volcanoes of the western chain", "in common use",
                        new Line(-19.5, -68.8, -15.6, -72.2).spots(),
                        "young lavas and ash",
                        new Climate(8, 7.5, 4, 250),
                        "glaciers; small ones still on the highest",
                        List.of("volcanic cone", "high plateau"),
                        List.of("deep gorges", "salt flats and lakes", "hot springs"), 0x91afa9),
                new Region("High plain of Lake Titicaca and Oruro", "the Altiplano in common use",
                        new Line(-18, -67.8).spots(),
                        "clay, salt and gravel",
                        new Climate(10.5, 12.5, 5.5, 400),
                        "great lakes in the wet times",
                        List.of("high plateau", "flat plain"),
                        List.of("salt flats and lakes", "old shorelines", "hills standing alone"), 0x8ec572),
                new Region("Eastern Andes of Bolivia and northwest Argentina", "the Cordillera Oriental in common use",
                        new Line(-19.8, -65.3).spots(),
                        "folded slate and sandstone",
                        new Climate(15, 17, 9, 550),
                        "glaciers; small ones still in the north",
                        List.of("ridges and valleys", "sharp ridges and deep valleys"),
                        List.of("fans of gravel at the foot", "tablelands with old worn tops", "deep gorges"),
                        0xb3ba7f));
    }

    private List<Region> second() {
        return List.of(
                new Region("Lower ranges before the eastern Andes", "the Subandean ranges in common use",
                        new Line(-21.3, -64, -24.4, -64.7).spots(),
                        "folded sandstone and clay",
                        new Climate(24.5, 24, 15, 950),
                        "none",
                        List.of("long parallel ridges"),
                        List.of("ridges and valleys"), 0x8bb97e),
                new Region("High tableland of the Puna", "in common use",
                        new Line(-24.6, -66.8).spots(),
                        "old lavas, slate and salt",
                        new Climate(11, 10, 3, 150),
                        "small glaciers on the highest",
                        List.of("high plateau", "basins between mountains"),
                        List.of("salt flats and lakes", "volcanic cone"), 0x8aaa9e),
                new Region("Desert of Atacama", "in common use",
                        new Line(-22.5, -69.5).spots(),
                        "gravel, salt and old lavas",
                        new Climate(20.5, 19, 14.5, 10),
                        "none",
                        List.of("flat plain", "basins between mountains"),
                        List.of("salt flats and lakes", "coastal cliffs", "fans of gravel at the foot"), 0xdbc7a7));
    }
}
