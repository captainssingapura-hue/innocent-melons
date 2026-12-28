package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the Brazilian Highlands and the lands round them. Ground, warmth, rain and ice are from general
 * knowledge, and rough.
 */
record BrazilianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Sill of the southern Amazon", "the southern Amazon units of Ross",
                        new Line(-9, -57).spots(),
                        "granite and very old rock",
                        new Climate(26, 25.5, 25, 2300),
                        "none",
                        List.of("low rounded hills", "hills standing alone"),
                        List.of("iron ore on flat tops", "waterfalls"), 0x6ec475),
                new Region("Tableland of the Parecis", "a unit of Ross",
                        new Line(-13.5, -57.5).spots(),
                        "flat sandstone",
                        new Climate(24.5, 24.5, 22, 1900),
                        "none",
                        List.of("high plateau"),
                        List.of("waterfalls"), 0x7bc991),
                new Region("Pantanal and the plain of the Guapore", "units of Ross",
                        new Line(-18, -57, -16.8, -61, -14.63, -57.38).spots(),
                        "river sand and silt",
                        new Climate(27.5, 27.5, 21.5, 1200),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("round lakes, fresh and salt"), 0x87c269),
                new Region("Tablelands of the Parana basin", "a unit of Ross",
                        new Line(-22, -51.5).spots(),
                        "flat old lavas and sandstone",
                        new Climate(23.5, 22.5, 16.5, 1500),
                        "none",
                        List.of("high plateau", "long scarps in steps"),
                        List.of("waterfalls", "deep gorges"), 0x74c684),
                new Region("Outer lowland of the Parana basin", "the outer depression of Ross",
                        new Line(-23.2, -47.6, -25.4, -49.9).spots(),
                        "sandstone, clay and coal beds",
                        new Climate(23.5, 20.5, 16, 1350),
                        "none",
                        List.of("low rounded hills", "long ridges with one steep side"),
                        List.of("walls of sandstone"), 0x64a95f),
                new Region("Plain of the Araguaia and the Tocantins", "units of Ross",
                        new Line(-11, -49.7).spots(),
                        "river sand and old changed rock",
                        new Climate(26.5, 26, 25.5, 1700),
                        "none",
                        List.of("flat plain", "river arms and lakes in a plain"),
                        List.of("hills standing alone"), 0x6ec475));
    }

    private List<Region> second() {
        return List.of(
                new Region("High tableland of Goias", "units of Ross",
                        new Line(-16, -49).spots(),
                        "very old folded rock and iron crust",
                        new Climate(23, 22.5, 20, 1550),
                        "none",
                        List.of("high plateau", "long ridges side by side"),
                        List.of("waterfalls", "iron crust on flat tops"), 0x6fb182),
                new Region("Tablelands of the Parnaiba", "a unit of Ross",
                        new Line(-7.5, -44.5).spots(),
                        "flat sandstone and old lavas",
                        new Climate(26.5, 26, 27.5, 1200),
                        "none",
                        List.of("flat tops with cliffs round them", "high plateau"),
                        List.of("towers and walls of sandstone"), 0x87c269),
                new Region("Low coast of Maranhao", "units of Ross",
                        new Line(-2.4, -45.2, -2.7, -43, -2.842, -44.525, -1.325, -44.958).spots(),
                        "clay and sand",
                        new Climate(27, 26.5, 26.5, 2000),
                        "none",
                        List.of("flat plain", "mangroves"),
                        List.of("a sheet of dunes with rain lakes", "drowned river mouths"), 0x74c684),
                new Region("Basin and tablelands of the Sao Francisco", "units of Ross",
                        new Line(-13, -44.7).spots(),
                        "flat sandstone, limestone and river sand",
                        new Climate(25.5, 24, 22, 1050),
                        "none",
                        List.of("high plateau", "wide valleys"),
                        List.of("caves and sinkholes"), 0x96c674),
                new Region("Espinhaco and the Diamantina tableland", "units of Ross",
                        new Line(-12.9, -41.8, -18.2, -43.7).spots(),
                        "quartzite and very old folded rock",
                        new Climate(24, 21, 19, 900),
                        "none",
                        List.of("broad rounded ridges", "flat tops with cliffs round them"),
                        List.of("waterfalls", "caves and sinkholes", "long cliffs"), 0x93b474),
                new Region("Dry uplands of the northeast", "the Sertao and Borborema units of Ross",
                        new Line(-6, -38.8, -7.3, -37).spots(),
                        "granite and very old rock",
                        new Climate(27, 26.5, 24.5, 700),
                        "none",
                        List.of("flat plain", "hills standing alone"),
                        List.of("high plateau", "dry valleys"), 0xb4d394));
    }

    private List<Region> third() {
        return List.of(
                new Region("Coast tablelands of the east", "units of Ross",
                        new Line(-8, -35, -13.875, -39.125, -19, -40, -2.942, -40.592, -25.592, -48.542).spots(),
                        "sand and clay",
                        new Climate(27, 24.5, 23.5, 1500),
                        "none",
                        List.of("flat plain", "coastal cliffs"),
                        List.of("lagoons behind sandbars", "mangroves", "coral reefs", "dunes"), 0x6cbf61),
                new Region("Highlands and ranges of the southeast", "the eastern and southeastern units of Ross",
                        new Line(-21, -44.5, -15.5, -40.8, -23, -45.6, -23.142, -44.242).spots(),
                        "granite and very old changed rock",
                        new Climate(23, 20, 17.5, 1450),
                        "none",
                        List.of("low rounded hills", "sharp ridges and deep valleys"),
                        List.of("bare domes of rock", "long scarps in steps"), 0x69ae76),
                new Region("Uplands of southern Rio Grande and Uruguay", "the southern units of Ross",
                        new Line(-33, -55.5).spots(),
                        "granite and very old rock; old lavas in the west",
                        new Climate(25, 22.5, 11.5, 1300),
                        "none",
                        List.of("low rounded hills", "flat plain"),
                        List.of("hills standing alone"), 0x77c36b),
                new Region("Low plain of the southern lagoons", "a unit of Ross",
                        new Line(-30.958, -50.792).spots(),
                        "sand and clay",
                        new Climate(24.5, 22.5, 13, 1300),
                        "none",
                        List.of("flat plain", "lagoons behind sandbars"),
                        List.of("beaches and sandbars", "dunes", "ridges of old beaches"), 0x74c572),
                new Region("Lowlands of eastern Paraguay and Corrientes", "in common use",
                        new Line(-25.5, -56.7, -29.2, -57.8).spots(),
                        "clay, sandstone and river sand",
                        new Climate(27.5, 26, 17, 1450),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("low rounded hills", "river arms and lakes in a plain"), 0x7bc991));
    }
}
