package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the southern Andes and Chile. Ground, warmth, rain and ice are from general knowledge, and rough. */
record ChileanAndeanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("High Andes of San Juan and Mendoza", "the Principal and Frontal Andes and the "
                                + "Precordillera in common use",
                        new Line(-31.5, -69.8).spots(),
                        "granite, folded limestone and old lavas",
                        new Climate(11, 6, -1, 250),
                        "glaciers; some still",
                        List.of("sharp ridges and deep valleys", "basins between mountains"),
                        List.of("ice-carved peaks", "ridges of stones creeping with ice", "fans of gravel at "
                                + "the foot"), 0x729987),
                new Region("Cross valleys and hills of the near north of Chile", "in common use",
                        new Line(-30.2, -71).spots(),
                        "granite and old lavas",
                        new Climate(18.5, 16, 11.5, 130),
                        "none",
                        List.of("low rounded hills", "ridges and valleys"),
                        List.of("river terraces", "beaches and sandbars"), 0xc2af8d),
                new Region("Long valley of Chile", "in common use",
                        new Line(-35.5, -71.5, -40.3, -72.8).spots(),
                        "river gravel and ash; stones left by ice in the south",
                        new Climate(19, 13.5, 8, 900),
                        "glaciers reached it in the south",
                        List.of("flat plain"),
                        List.of("low mounds left by ice", "long lakes left by ice"), 0xa0d08d),
                new Region("Coast range of Chile and Chiloe", "in common use",
                        new Line(-36.5, -72.8, -42.6, -73.9, -43.592, -74.692).spots(),
                        "old changed rock and granite",
                        new Climate(16.5, 13, 9, 1200),
                        "none, but ice reached the east of Chiloe",
                        List.of("low rounded hills", "coastal cliffs"),
                        List.of("river terraces", "beaches and sandbars"), 0x87c269),
                new Region("Volcanoes and lakes of the southern Andes", "in common use",
                        new Line(-38, -71.2).spots(),
                        "young lavas and granite",
                        new Climate(13, 8, 2, 1700),
                        "glaciers; many still",
                        List.of("volcanic cone", "sharp ridges and deep valleys"),
                        List.of("long lakes left by ice", "lava flows"), 0x689074),
                new Region("Andes of Patagonia, their ice and fjords", "in common use",
                        new Line(-47, -73, -54.6, -69.5, -43.3, -72, -50.3, -74.6, -52.8, -73, -46.4, -73.9,
                                -44.792, -73.708, -49.3, -75, -51.292, -74.625, -55, -69.8, -52.942, -74.408,
                                -51.842, -73.958, -48.092, -75.392, -50.092, -75.242, -45.092, -73.825,
                                -44.475, -74.308, -55.692, -67.508, -44.942, -74.158, -45.508, -73.625,
                                -43.875, -73.825, -44.842, -73.842, -44.025, -73.675, -55.858, -67.592,
                                -51.358, -74.192, -51.075, -74.258, -55.292, -66.958, -44.858, -75.108,
                                -55.225, -66.542).spots(),
                        "granite, slate and changed rock",
                        new Climate(9.5, 6, 0.5, 2800),
                        "ice cap; two great fields still",
                        List.of("sharp ridges and deep valleys", "fjords"),
                        List.of("ice-carved peaks", "long lakes left by ice", "waterfalls"), 0x618662));
    }
}
