package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the northern Andes and the Guianas. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record NorthAndeanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Forest plain of the Pacific", "the Choco in common use",
                        new Line(5, -77.1, 1.5, -78.8).spots(),
                        "river silt and sandstone",
                        new Climate(26, 26.5, 26, 5500),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("mangroves", "swamps"), 0x6ec475),
                new Region("Coast plain and hills of Ecuador", "in common use",
                        new Line(-1.3, -80, -2.742, -80.042).spots(),
                        "river silt, clay and sandstone",
                        new Climate(25.5, 26, 23.5, 1100),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("mangroves", "beaches and sandbars"), 0x8acd86),
                new Region("Galapagos", "in common use",
                        new Line(-0.542, -91.042, -0.65, -90.35, -0.75, -89.4, -0.25, -90.75, -0.4, -91.5,
                                -1.292, -90.442).spots(),
                        "young lavas",
                        new Climate(25, 27, 23, 450),
                        "none",
                        List.of("volcanic cone", "lava flows"),
                        List.of("coastal cliffs"), 0xcdbf84),
                new Region("Western and central Andes of the north", "in common use",
                        new Line(5.5, -75.6, -0.5, -78.5).spots(),
                        "old changed rock, granite and young lavas",
                        new Climate(14, 14.5, 14, 1500),
                        "glaciers; some still on the highest",
                        List.of("sharp ridges and deep valleys", "volcanic cone"),
                        List.of("ice-carved peaks", "basins between mountains"), 0x69ae76),
                new Region("Valley of the Magdalena", "in common use",
                        new Line(6, -74.6).spots(),
                        "river silt, sandstone and ash",
                        new Climate(27, 27.5, 27.5, 1900),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("swamps"), 0x69c168),
                new Region("Eastern Andes of Colombia", "in common use",
                        new Line(5.5, -73.4).spots(),
                        "folded sandstone and limestone",
                        new Climate(15, 15.5, 14.5, 1200),
                        "glaciers; small ones still on the highest",
                        List.of("long parallel ridges", "lake basins"),
                        List.of("ice-carved peaks", "deep gorges"), 0x74af6a));
    }

    private List<Region> second() {
        return List.of(
                new Region("Santa Marta", "in common use",
                        new Line(10.85, -73.75).spots(),
                        "granite and changed rock",
                        new Climate(19, 20, 20, 1900),
                        "glaciers; small ones still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "beaches and sandbars"), 0x6fb182),
                new Region("Low plain of the Caribbean", "in common use",
                        new Line(9.3, -75, 12, -71.8).spots(),
                        "river silt and clay",
                        new Climate(27.5, 28.5, 28.5, 1100),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("river delta", "lagoons behind sandbars", "dunes"), 0x94c36c),
                new Region("Basin of Maracaibo and the Perija", "in common use",
                        new Line(9.3, -72).spots(),
                        "river silt; limestone in the hills",
                        new Climate(27, 28.5, 28.5, 1200),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("long parallel ridges", "lagoons behind sandbars"), 0x7fc97c),
                new Region("Venezuelan Andes", "in common use",
                        new Line(8.8, -70.9).spots(),
                        "granite and changed rock",
                        new Climate(16, 17, 17, 1100),
                        "glaciers; almost none left",
                        List.of("sharp ridges and deep valleys", "basins between mountains"),
                        List.of("ice-carved peaks", "fans of gravel at the foot"), 0x80ad67),
                new Region("Hills of Falcon and Lara", "in common use",
                        new Line(10.9, -69.9, 12.52, -69.98, 12.2, -69, 12.192, -68.275).spots(),
                        "clay, sandstone and limestone",
                        new Climate(25.5, 27.5, 27.5, 550),
                        "none",
                        List.of("low rounded hills", "basins between mountains"),
                        List.of("dunes", "coral reefs"), 0xc8d08d),
                new Region("Coast ranges of Venezuela and Trinidad", "in common use",
                        new Line(9.95, -67, 10.5, -63, 10.4, -61.3, 11, -63.9, 11.242, -60.658,
                                10.942, -65.325).spots(),
                        "changed rock and limestone",
                        new Climate(22.5, 24.5, 24.5, 1100),
                        "none",
                        List.of("ridges and valleys", "basins between mountains"),
                        List.of("caves and sinkholes", "mangroves", "coral reefs"), 0x7cb779));
    }

    private List<Region> third() {
        return List.of(
                new Region("Llanos of the Orinoco", "in common use",
                        new Line(8, -67.8).spots(),
                        "river silt and sand",
                        new Climate(26.5, 28.5, 26, 1400),
                        "none",
                        List.of("flat plain"),
                        List.of("river arms and lakes in a plain", "fans of gravel at the foot", "dunes"), 0x6cbf61),
                new Region("Delta of the Orinoco and coast plain of the Guianas", "in common use",
                        new Line(6.65, -58.2, 9, -61.2, 5.7, -55.7, 8.142, -59.458).spots(),
                        "sea clay and sand",
                        new Climate(26.5, 27.5, 27, 2200),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("mangroves", "ridges of old beaches"), 0x74c684),
                new Region("Great tablelands of the Guianas", "the Gran Sabana in common use",
                        new Line(5.6, -61.8).spots(),
                        "flat hard sandstone",
                        new Climate(20.5, 21.5, 20.5, 2300),
                        "none",
                        List.of("tablelands ringed by cliffs", "flat tops with cliffs round them"),
                        List.of("waterfalls", "towers and walls of sandstone"), 0x69c168),
                new Region("Old rock of the Guianas", "in common use",
                        new Line(3.5, -57.5, 4, -65.5).spots(),
                        "granite and very old rock",
                        new Climate(25.5, 26.5, 25.5, 2200),
                        "none",
                        List.of("low rounded hills", "hills standing alone"),
                        List.of("bare domes of rock", "waterfalls"), 0x6ec475));
    }
}
