package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Mexico. Ground, warmth, rain and ice are from general knowledge, and rough. */
record MexicanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Peninsula of Baja California", "a province of the Mexican survey",
                        new Line(28, -113.5, 29.292, -113.375, 28.158, -115.225, 24.475, -111.825, 24.992, -110.625,
                                26.008, -111.125, 24.492, -110.358).spots(),
                        "granite, old lavas and sandstone",
                        new Climate(15, 20.5, 27.5, 150),
                        "none",
                        List.of("tilted block", "low rounded hills"),
                        List.of("flat tops with cliffs round them", "beaches and sandbars", "dry valleys"), 0xd6c39b),
                new Region("Plain of Sonora", "a province of the Mexican survey",
                        new Line(30.5, -112, 29, -112.35).spots(),
                        "gravel, sand and old lavas",
                        new Climate(15.5, 23, 32, 260),
                        "none",
                        List.of("basins between mountains", "flat plain"),
                        List.of("dunes", "a field of craters", "salt flats and lakes"), 0xdadaa4),
                new Region("Coast plain of the Pacific", "a province of the Mexican survey",
                        new Line(25.2, -107.8, 21.63, -104.88, 24.908, -108.108).spots(),
                        "river silt and sand",
                        new Climate(19, 25, 30, 550),
                        "none",
                        List.of("flat plain"),
                        List.of("lagoons behind sandbars", "beaches and sandbars"), 0xcbc580),
                new Region("Sierra Madre Occidental", "a province of the Mexican survey",
                        new Line(26.5, -107).spots(),
                        "thick beds of old volcanic ash",
                        new Climate(9, 16.5, 20.5, 700),
                        "none",
                        List.of("high plateau", "deep gorges"),
                        List.of("volcanic cone", "long cliffs"), 0xa4bb80),
                new Region("Ranges and plains of the north", "a province of the Mexican survey",
                        new Line(28.5, -105).spots(),
                        "limestone, old lavas and gravel",
                        new Climate(10, 20, 27.5, 300),
                        "none",
                        List.of("basins between mountains"),
                        List.of("salt flats and lakes", "dunes", "fans of gravel at the foot"), 0xd2c090),
                new Region("Sierra Madre Oriental", "a province of the Mexican survey",
                        new Line(25.2, -101, 22, -99.4).spots(),
                        "folded limestone",
                        new Climate(12.5, 20.5, 24, 600),
                        "none",
                        List.of("long parallel ridges", "ridges and valleys"),
                        List.of("caves and sinkholes", "deep gorges", "fans of gravel at the foot"), 0xafb97e));
    }

    private List<Region> second() {
        return List.of(
                new Region("Great plains and Gulf coast of the north", "two provinces of the Mexican survey "
                                + "put together",
                        new Line(26.5, -99.8, 23, -98.3).spots(),
                        "clay and sand",
                        new Climate(15.5, 24, 29, 700),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("lagoons behind sandbars", "beaches and sandbars", "old lava hills"), 0xb4d394),
                new Region("Central table", "a province of the Mexican survey",
                        new Line(23, -101.8).spots(),
                        "old lavas, limestone and gravel",
                        new Climate(12.5, 18.5, 20, 430),
                        "none",
                        List.of("high plateau", "basins between mountains"),
                        List.of("salt flats and lakes", "flat tops with cliffs round them"), 0xcdbe85),
                new Region("Volcanic belt across Mexico", "a province of the Mexican survey",
                        new Line(19.8, -101).spots(),
                        "young lavas and ash",
                        new Climate(13.5, 18.5, 18, 850),
                        "small glaciers on the highest",
                        List.of("volcanic cone", "lake basins"),
                        List.of("lava flows", "old lake beds", "lakes in fallen craters"), 0xa7cf88),
                new Region("Sierra Madre del Sur", "a province of the Mexican survey",
                        new Line(17.4, -99.2).spots(),
                        "old changed rock, limestone and granite",
                        new Climate(21, 24, 23.5, 1100),
                        "none",
                        List.of("ridges and valleys", "sharp ridges and deep valleys"),
                        List.of("caves and sinkholes", "deep gorges", "beaches and sandbars"), 0x80ad67),
                new Region("Gulf coast plain of the south", "a province of the Mexican survey",
                        new Line(18.3, -95.3, 18.708, -91.675).spots(),
                        "river silt and clay",
                        new Climate(22.5, 27.5, 27.5, 2000),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("river delta", "lagoons behind sandbars", "small cones of lava"), 0x6ec475),
                new Region("Peninsula of Yucatan", "a province of the Mexican survey",
                        new Line(20, -89, 20.492, -86.875, 18.442, -87.408, 17.242, -87.892,
                                17.392, -87.508).spots(),
                        "flat limestone",
                        new Climate(23, 27, 28, 1150),
                        "none",
                        List.of("flat plain", "caves and sinkholes"),
                        List.of("round wells of fallen limestone", "lagoons behind sandbars", "coral reefs"),
                        0x84cd84));
    }
}
