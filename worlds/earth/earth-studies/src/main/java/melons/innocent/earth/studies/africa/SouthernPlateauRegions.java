package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the lands south of the Cunene and the Limpopo. Ground, warmth, rain and ice are from general
 * knowledge, and rough.
 */
record SouthernPlateauRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Namib", "in common use",
                        new Line(-21, 13.8, -24.8, 15.2, -17, 12.2).spots(),
                        "wind-blown sand and worn old rock",
                        new Climate(20, 18, 15, 30),
                        "none",
                        List.of("seas of sand", "plains of bare rock and stones"),
                        List.of("hills standing alone", "dry valleys"), 0xd3a893),
                new Region("Highlands of Damaraland and Namaland", "in common use",
                        new Line(-22.5, 17).spots(),
                        "very old rock and flat sandstone",
                        new Climate(23.5, 21.5, 13.5, 270),
                        "none",
                        List.of("high plateau", "flat tops with cliffs round them"),
                        List.of("deep gorges", "volcanic cone", "hills standing alone"), 0xd7d29d),
                new Region("Basins of the Etosha and the Okavango", "in common use",
                        new Line(-18.5, 16.5, -19.5, 22.8).spots(),
                        "sand, clay and salt",
                        new Climate(25.5, 25, 17, 450),
                        "none",
                        List.of("flat plain", "salt flats and lakes"),
                        List.of("river arms and lakes in a plain", "dunes"), 0xcfc98a),
                new Region("Kalahari", "in common use",
                        new Line(-24, 22).spots(),
                        "wind-blown sand of an older time",
                        new Climate(25.5, 21.5, 13, 320),
                        "none",
                        List.of("flat plain", "dunes"),
                        List.of("salt flats and lakes", "old river beds"), 0xd4cb95),
                new Region("Low plain of the Limpopo", "in common use",
                        new Line(-22.4, 29.5, -25, 31.4).spots(),
                        "very old rock, sandstone and old lavas",
                        new Climate(26, 22.5, 15.5, 480),
                        "none",
                        List.of("flat plain", "hills standing alone"),
                        List.of("long ridges with one steep side"), 0xc8d79c),
                new Region("Bushveld basin", "in common use",
                        new Line(-24.6, 28.3).spots(),
                        "granite, dark deep rock and sandstone",
                        new Climate(23.5, 20, 12.5, 620),
                        "none",
                        List.of("basins between mountains", "long ridges with one steep side"),
                        List.of("hills standing alone", "volcanic cone"), 0xb3b371));
    }

    private List<Region> second() {
        return List.of(
                new Region("Highveld", "in common use",
                        new Line(-27.3, 27.5).spots(),
                        "flat sandstone, clay and old lavas",
                        new Climate(21, 16, 9, 650),
                        "none",
                        List.of("high plateau", "flat tops with cliffs round them"),
                        List.of("shallow round hollows with grass"), 0xbbd290),
                new Region("High mountains of Lesotho", "in common use",
                        new Line(-29.5, 28.6).spots(),
                        "thick flat old lavas over sandstone",
                        new Climate(14.5, 9.5, 3, 900),
                        "none known for sure in the last cold time",
                        List.of("high plateau", "deep gorges"),
                        List.of("long cliffs", "waterfalls"), 0x95b16e),
                new Region("Slopes of Natal and the Transkei", "in common use",
                        new Line(-29.7, 30.5, -31.5, 29).spots(),
                        "sandstone, clay and granite",
                        new Climate(22.5, 19.5, 13.5, 850),
                        "none",
                        List.of("low rounded hills", "ridges and valleys"),
                        List.of("deep gorges", "beaches and sandbars"), 0x98b575),
                new Region("Upper Karoo and Bushmanland", "in common use",
                        new Line(-30.3, 22).spots(),
                        "flat sandstone and clay with dark rock",
                        new Climate(24, 17.5, 9, 220),
                        "none",
                        List.of("flat tops with cliffs round them", "flat plain"),
                        List.of("salt flats and lakes", "hills with flat tops"), 0xdad8a6),
                new Region("Great Karoo", "in common use",
                        new Line(-32.6, 22.5).spots(),
                        "clay and sandstone",
                        new Climate(23.5, 18, 10.5, 230),
                        "none",
                        List.of("flat plain", "flat tops with cliffs round them"),
                        List.of("long cliffs"), 0xd0b28c),
                new Region("Cape fold ranges and coast", "in common use",
                        new Line(-33.7, 21).spots(),
                        "hard folded sandstone and slate",
                        new Climate(20.5, 16.5, 11.5, 550),
                        "none",
                        List.of("long parallel ridges"),
                        List.of("coastal cliffs", "beaches and sandbars", "lagoons behind sandbars"), 0xb1bd85));
    }

    private List<Region> third() {
        return List.of(
                new Region("Namaqualand", "in common use",
                        new Line(-30.6, 17.8).spots(),
                        "granite and sand",
                        new Climate(20, 17, 12, 150),
                        "none",
                        List.of("low rounded hills", "flat plain"),
                        List.of("bare granite", "dunes"), 0xd4b995));
    }
}
