package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the basin of the Amazon. Ground, warmth, rain and ice are from general knowledge, and rough. */
record AmazonianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Foothill plain of Colombia, Ecuador and Peru", "the Selva Alta in common use",
                        new Line(-2, -77).spots(),
                        "river gravel, sand and clay",
                        new Climate(25, 25.5, 24, 3300),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("fans of gravel at the foot", "swamps"), 0x6ec475),
                new Region("Plain of the Caqueta and the Negro", "the western Amazon of Ross",
                        new Line(0.5, -71, -1, -65).spots(),
                        "clay and sand; old rock in the north",
                        new Climate(26, 26.5, 25.5, 2900),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("white sand", "river arms and lakes in a plain", "hills standing alone"), 0x7bc991),
                new Region("Flood plain of the Amazon", "the plain of the Amazon of Ross",
                        new Line(-3.4, -63).spots(),
                        "river silt",
                        new Climate(27, 27, 27.5, 2300),
                        "none",
                        List.of("flat plain", "river arms and lakes in a plain"),
                        List.of("swamps", "river terraces", "river delta"), 0x6cbf61),
                new Region("Plain of the Jurua, the Purus and the Madeira", "the western Amazon of Ross",
                        new Line(-5, -66, -5.5, -61.5).spots(),
                        "clay and sand",
                        new Climate(26.5, 26.5, 26, 2500),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("river arms and lakes in a plain", "swamps"), 0x74c684),
                new Region("Hills of the Acre and the Ucayali", "in common use",
                        new Line(-9, -71).spots(),
                        "red clay and sandstone",
                        new Climate(25.5, 26, 24, 1900),
                        "none",
                        List.of("low rounded hills"),
                        List.of("river arms and lakes in a plain"), 0x69c168),
                new Region("Plain of the Mojos and the Beni", "in common use",
                        new Line(-14, -65.5).spots(),
                        "river clay and silt",
                        new Climate(27, 27.5, 23.5, 1900),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("round and square lakes"), 0x6ec475));
    }

    private List<Region> second() {
        return List.of(
                new Region("Tableland of the eastern Amazon", "the eastern Amazon of Ross",
                        new Line(-4.2, -57.5, -3.3, -53.5, 0, -55.5).spots(),
                        "sandstone and clay",
                        new Climate(26.5, 26.5, 26.5, 2100),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("iron crust on flat tops"), 0x7bc991),
                new Region("Low coast from Marajo to Belem", "in common use",
                        new Line(-1, -49.8, -1.6, -47.8, 0.9, -50.2, 0.292, -49.708, 0.575, -50.292,
                                -0.008, -49.625, 2.058, -50.458, 0.125, -50.575).spots(),
                        "river and sea silt",
                        new Climate(26.5, 26.5, 26.5, 2700),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("mangroves", "river delta"), 0x6cbf61));
    }
}
