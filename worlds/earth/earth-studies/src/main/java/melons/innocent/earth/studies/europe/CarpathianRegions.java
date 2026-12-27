package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the lands of the Carpathians. Ground, warmth, rain and ice are from general knowledge, and rough. */
record CarpathianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Western Carpathians", "in common use",
                        new Line(49, 19.6).spots(),
                        "granite, limestone and sandstone; old lavas in the south",
                        new Climate(-4.5, -2.5, 16.5, 850),
                        "small glaciers in the highest",
                        List.of("ridges and valleys", "sharp ridges and deep valleys"),
                        List.of("ice-carved peaks", "caves and sinkholes", "deep gorges"), 0x98b575),
                new Region("Vienna basin and the Little Plain", "in common use",
                        new Line(47.8, 17.2, 48.8, 16.9).spots(),
                        "river gravel, clay and loess",
                        new Climate(-1, 0, 20.5, 600),
                        "none",
                        List.of("flat plain"),
                        List.of("river terraces", "shallow lakes"), 0xbed598),
                new Region("Hills beyond the Danube and between Drava and Sava", "in common use",
                        new Line(46.5, 17.8).spots(),
                        "loess, clay and limestone",
                        new Climate(-0.5, 0.5, 21, 700),
                        "none",
                        List.of("low rounded hills", "flat plain"),
                        List.of("caves and sinkholes", "hot springs", "old lava hills"), 0xc2c97b),
                new Region("Great Hungarian Plain", "in common use",
                        new Line(47, 20.6, 45.6, 20).spots(),
                        "river silt, sand and loess",
                        new Climate(-1.5, 0, 21.5, 540),
                        "none",
                        List.of("flat plain"),
                        List.of("dunes", "salt lakes"), 0xc6d394),
                new Region("Eastern Carpathians", "in common use",
                        new Line(47.4, 25.2).spots(),
                        "sandstone and shale; old lavas in the west",
                        new Climate(-5, -3.5, 16.5, 750),
                        "small glaciers on the highest",
                        List.of("ridges and valleys"),
                        List.of("volcanic cone", "ice-carved peaks"), 0xa4b473),
                new Region("Southern Carpathians and Banat", "in common use",
                        new Line(45.4, 24.3, 45.1, 22.2).spots(),
                        "changed rock, granite and limestone",
                        new Climate(-5, -1, 16, 900),
                        "small glaciers",
                        List.of("sharp ridges and deep valleys", "broad rounded ridges"),
                        List.of("ice-carved peaks", "caves and sinkholes", "deep gorges"), 0x93b474));
    }

    private List<Region> second() {
        return List.of(
                new Region("Transylvanian basin and the Apuseni", "in common use",
                        new Line(46.5, 24.2).spots(),
                        "clay, salt and sandstone; limestone and old lavas in the Apuseni",
                        new Climate(-4, -2.5, 19, 620),
                        "none",
                        List.of("low rounded hills"),
                        List.of("caves and sinkholes", "hills over salt"), 0xbcd597),
                new Region("Plain of the lower Danube", "in common use",
                        new Line(44.3, 25.8, 43.5, 26).spots(),
                        "loess over gravel and clay",
                        new Climate(-2, 0, 22.5, 560),
                        "none",
                        List.of("flat plain", "high plain"),
                        List.of("river terraces", "gullies in soft clay"), 0xcbc680),
                new Region("Dobruja and the Danube delta", "in common use",
                        new Line(44.8, 28.6).spots(),
                        "loess over limestone and old rock; river silt in the delta",
                        new Climate(0, 1.5, 22.5, 420),
                        "none",
                        List.of("low rounded hills", "river delta"),
                        List.of("lagoons behind sandbars", "coastal cliffs"), 0xd0d598));
    }
}
