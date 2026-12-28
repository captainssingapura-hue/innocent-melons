package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of West Africa. Ground, warmth, rain and ice are from general knowledge, and rough. */
record WestAfricanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Sandy plain of Senegal and the Gambia", "in common use",
                        new Line(14.5, -15, 11.108, -16.108, 11.542, -15.958, 11.508, -16.258,
                                11.325, -15.825).spots(),
                        "sand and sandstone",
                        new Climate(23, 25, 28, 600),
                        "none",
                        List.of("flat plain"),
                        List.of("drowned river mouths", "mangroves", "iron crust on flat tops"), 0xc3d08b),
                new Region("Fouta Djallon", "in common use",
                        new Line(11, -12.3).spots(),
                        "flat sandstone with old lavas",
                        new Climate(21, 22, 21.5, 1700),
                        "none",
                        List.of("flat tops with cliffs round them", "deep gorges"),
                        List.of("waterfalls", "iron crust on flat tops"), 0x6fb182),
                new Region("Low coast from Guinea to Liberia", "in common use",
                        new Line(9, -12.8, 7, -10.9).spots(),
                        "very old rock, sand and river mud",
                        new Climate(25.5, 26.5, 25, 2900),
                        "none",
                        List.of("flat plain", "mangroves"),
                        List.of("low rounded hills", "lagoons behind sandbars", "hills standing alone"), 0x6cbf61),
                new Region("Highlands of Guinea", "in common use",
                        new Line(8, -9.3).spots(),
                        "granite, very old rock and iron ore",
                        new Climate(24, 24.5, 23.5, 2000),
                        "none",
                        List.of("broad rounded ridges", "low rounded hills"),
                        List.of("hills standing alone", "iron crust on flat tops"), 0x69ae76),
                new Region("Upper Niger and the Manding tablelands", "in common use",
                        new Line(12.5, -9).spots(),
                        "sandstone and very old rock",
                        new Climate(23.5, 25.5, 26, 950),
                        "none",
                        List.of("flat tops with cliffs round them", "flat plain"),
                        List.of("iron crust on flat tops", "river terraces"), 0xa2c878),
                new Region("Inland delta of the Niger", "in common use",
                        new Line(15, -4.8).spots(),
                        "river silt and sand",
                        new Climate(22, 23.5, 28.5, 400),
                        "none",
                        List.of("flat plain", "river arms and lakes in a plain"),
                        List.of("dunes", "swamps"), 0xd3d092));
    }

    private List<Region> second() {
        return List.of(
                new Region("Dogon tableland, Gourma and Liptako", "in common use",
                        new Line(15, -1.5).spots(),
                        "flat sandstone, very old rock and sand",
                        new Climate(22.5, 24.5, 29, 380),
                        "none",
                        List.of("flat tops with cliffs round them", "flat plain"),
                        List.of("long cliffs", "dunes", "hills standing alone"), 0xd1d8a0),
                new Region("Worn plain of the Mossi and the Senufo", "in common use",
                        new Line(11.5, -3).spots(),
                        "granite and very old rock",
                        new Climate(24, 27, 27, 900),
                        "none",
                        List.of("flat plain", "hills standing alone"),
                        List.of("iron crust on flat tops"), 0xacc674),
                new Region("Basin of the Volta", "in common use",
                        new Line(9, -0.8).spots(),
                        "flat sandstone and clay",
                        new Climate(27, 27.5, 26.5, 1050),
                        "none",
                        List.of("flat plain", "long scarps in steps"),
                        List.of("iron crust on flat tops"), 0x91cc81),
                new Region("Forest uplands from Ashanti to Ivory Coast", "in common use",
                        new Line(6.7, -4).spots(),
                        "very old rock and granite",
                        new Climate(26, 27, 25, 1500),
                        "none",
                        List.of("low rounded hills", "flat plain"),
                        List.of("lagoons behind sandbars", "beaches and sandbars", "hills standing alone"), 0x69c168),
                new Region("Atakora and the hills of Togo", "in common use",
                        new Line(9.6, 1.1).spots(),
                        "quartzite and changed rock",
                        new Climate(26, 26.5, 24.5, 1250),
                        "none",
                        List.of("long ridges side by side", "ridges and valleys"),
                        List.of("waterfalls"), 0x6eae68),
                new Region("Lagoon coast from the Volta to Lagos", "in common use",
                        new Line(6.45, 2.4).spots(),
                        "sand and clay",
                        new Climate(27.5, 27.5, 25.5, 1200),
                        "none",
                        List.of("flat plain", "lagoons behind sandbars"),
                        List.of("beaches and sandbars", "swamps"), 0x82cc86));
    }

    private List<Region> third() {
        return List.of(
                new Region("Uplands of Yorubaland and Borgu", "in common use",
                        new Line(8.5, 3.7).spots(),
                        "granite and changed rock",
                        new Climate(25.5, 27, 25, 1200),
                        "none",
                        List.of("low rounded hills", "hills standing alone"),
                        List.of("bare granite"), 0x87c269),
                new Region("Delta of the Niger", "in common use",
                        new Line(5, 6.3).spots(),
                        "river mud and sand",
                        new Climate(26.5, 27, 25.5, 3000),
                        "none",
                        List.of("river delta", "mangroves"),
                        List.of("swamps", "beaches and sandbars"), 0x74c684),
                new Region("Troughs of the Benue and the lower Niger", "in common use",
                        new Line(7.9, 8).spots(),
                        "sandstone, clay and river sand",
                        new Climate(27, 27.5, 26.5, 1250),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("long ridges with one steep side", "volcanic cone"), 0x7dc36d),
                new Region("Jos plateau", "in common use",
                        new Line(9.7, 9.1).spots(),
                        "granite and young lavas",
                        new Climate(20.5, 21.5, 21, 1350),
                        "none",
                        List.of("high plateau", "bare granite"),
                        List.of("volcanic cone", "waterfalls"), 0x70c572),
                new Region("High plains of Hausaland", "in common use",
                        new Line(11, 7.5).spots(),
                        "granite and changed rock",
                        new Climate(21.5, 25, 25.5, 1000),
                        "none",
                        List.of("flat plain", "hills standing alone"),
                        List.of("bare granite", "iron crust on flat tops"), 0x95cf89),
                new Region("Plains of the Sokoto and the Iullemmeden", "in common use",
                        new Line(14.5, 5).spots(),
                        "sandstone, clay and sand",
                        new Climate(22, 25.5, 28, 400),
                        "none",
                        List.of("flat tops with cliffs round them", "flat plain"),
                        List.of("iron crust on flat tops", "old river beds", "dunes"), 0xcdbc86));
    }

    private List<Region> fourth() {
        return List.of(
                new Region("Plain west of Lake Chad", "in common use",
                        new Line(13.3, 11.8).spots(),
                        "sand and lake clay",
                        new Climate(21.5, 24, 28.5, 420),
                        "none",
                        List.of("flat plain", "dunes"),
                        List.of("old lake beds", "swamps"), 0xd0d598));
    }
}
