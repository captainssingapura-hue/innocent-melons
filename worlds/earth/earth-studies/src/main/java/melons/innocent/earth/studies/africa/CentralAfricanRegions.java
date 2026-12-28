package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Central Africa. Ground, warmth, rain and ice are from general knowledge, and rough. */
record CentralAfricanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Volcanic highlands of Cameroon", "in common use",
                        new Line(6, 10.4, 3.5, 8.7).spots(),
                        "young and old lavas over granite",
                        new Climate(20, 21, 18.5, 2300),
                        "none",
                        List.of("volcanic cone", "high plateau"),
                        List.of("lakes in fallen craters", "waterfalls", "long scarps in steps"), 0x6ec475),
                new Region("Adamawa plateau", "in common use",
                        new Line(7, 13.5).spots(),
                        "granite and young lavas",
                        new Climate(22, 22.5, 21, 1500),
                        "none",
                        List.of("high plateau"),
                        List.of("volcanic cone", "waterfalls", "iron crust on flat tops"), 0x7bc991),
                new Region("Mandara mountains and the upper Benue", "in common use",
                        new Line(9.6, 13.7).spots(),
                        "granite, old lavas and sandstone",
                        new Climate(24.5, 26.5, 26.5, 950),
                        "none",
                        List.of("broad rounded ridges", "flat plain"),
                        List.of("hills standing alone", "necks of old volcanoes"), 0x93ad67),
                new Region("Plain of the Logone and the Chari", "in common use",
                        new Line(11, 15.6).spots(),
                        "river clay and sand",
                        new Climate(22.5, 26, 27, 700),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("old lake beds", "dunes"), 0xb7d18e),
                new Region("Guera and Wadai", "in common use",
                        new Line(13, 20).spots(),
                        "granite, sandstone and sand",
                        new Climate(23.5, 25.5, 28, 500),
                        "none",
                        List.of("flat plain", "hills standing alone"),
                        List.of("broad rounded ridges", "dunes"), 0xcfcc88),
                new Region("Uplands of the Ubangi and the Shari", "in common use",
                        new Line(7, 20).spots(),
                        "very old changed rock and sandstone",
                        new Climate(25, 25.5, 24.5, 1450),
                        "none",
                        List.of("low rounded hills", "high plateau"),
                        List.of("iron crust on flat tops", "hills standing alone", "waterfalls"), 0x6ec475));
    }

    private List<Region> second() {
        return List.of(
                new Region("Forest plateau of southern Cameroon", "in common use",
                        new Line(3.6, 13).spots(),
                        "very old changed rock and granite",
                        new Climate(23.5, 24, 23, 1650),
                        "none",
                        List.of("low rounded hills", "high plateau"),
                        List.of("hills standing alone", "swamps"), 0x7bc991),
                new Region("Low coast of Cameroon, Gabon and the Congo mouth", "in common use",
                        new Line(-1.3, 9.6, -4.5, 11.9).spots(),
                        "sand, clay and limestone",
                        new Climate(26.5, 26.5, 24, 2200),
                        "none",
                        List.of("flat plain", "lagoons behind sandbars"),
                        List.of("mangroves", "beaches and sandbars"), 0x6cbf61),
                new Region("Crystal, Chaillu and Mayombe mountains", "in common use",
                        new Line(-1.2, 12, -4.4, 13.5).spots(),
                        "very old rock and granite",
                        new Climate(24, 24.5, 21.5, 1700),
                        "none",
                        List.of("broad rounded ridges", "low rounded hills"),
                        List.of("waterfalls", "caves and sinkholes", "iron crust on flat tops"), 0x69ae76),
                new Region("Bateke plateaus", "in common use",
                        new Line(-1.8, 15).spots(),
                        "sand and sandstone",
                        new Climate(25, 25, 22.5, 1750),
                        "none",
                        List.of("high plateau", "dry valleys"),
                        List.of("round hollows cut by springs"), 0x69c168),
                new Region("Basin of the Congo", "in common use",
                        new Line(0, 20).spots(),
                        "river clay and sand",
                        new Climate(25.5, 25.5, 24.5, 1750),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("river terraces", "river arms and lakes in a plain"), 0x6ec475),
                new Region("Uplands of the Uele and the Ituri", "in common use",
                        new Line(2.8, 27).spots(),
                        "very old rock and granite",
                        new Climate(25, 25, 23.5, 1750),
                        "none",
                        List.of("low rounded hills", "high plateau"),
                        List.of("hills standing alone", "waterfalls"), 0x7bc991));
    }

    private List<Region> third() {
        return List.of(
                new Region("Hills of the Maniema", "in common use",
                        new Line(-2.5, 26.8).spots(),
                        "very old rock and sandstone",
                        new Climate(24.5, 24.5, 23.5, 1800),
                        "none",
                        List.of("low rounded hills", "ridges and valleys"),
                        List.of("waterfalls"), 0x61a458),
                new Region("Tablelands of the Kasai", "in common use",
                        new Line(-5.8, 22.5).spots(),
                        "sandstone and sand over very old rock",
                        new Climate(24.5, 24.5, 23.5, 1550),
                        "none",
                        List.of("high plateau", "wide valleys"),
                        List.of("waterfalls"), 0x74c684),
                new Region("Tablelands of the Kwango and the Kwilu", "in common use",
                        new Line(-5, 17.5).spots(),
                        "sand and sandstone",
                        new Climate(25, 25, 22.5, 1500),
                        "none",
                        List.of("high plateau", "wide valleys"),
                        List.of("deep gorges"), 0x69c168),
                new Region("Sao Tome and Principe", "in common use",
                        new Line(0.2, 6.6, 1.62, 7.4).spots(),
                        "old and young lavas",
                        new Climate(26, 26, 24, 1500),
                        "none",
                        List.of("volcanic cone", "necks of old volcanoes"),
                        List.of("waterfalls"), 0x6ec475));
    }
}
