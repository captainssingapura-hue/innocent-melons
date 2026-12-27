package melons.innocent.earth.studies.russia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Central Siberia. Ground, warmth, rain and ice are from general knowledge, and rough. */
record CentralSiberianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Byrranga mountains and Severnaya Zemlya", "in common use",
                        new Line(75.3, 100, 79.5, 97, 78.6, 102, 80.5, 95, 79.975, 91.625, 75.375, 82.058,
                                81.142, 90.642, 80.892, 79.525, 77.108, 96.392, 76.625, 96.208, 76.725, 97.608,
                                78.125, 107.442, 77.292, 107.525, 77.242, 89.442, 74.525, 84.925).spots(),
                        "slate, sandstone and old lavas",
                        new Climate(-29, -29, 3.5, 280),
                        "ice sheet; ice caps still on the islands",
                        List.of("broad rounded ridges", "low rounded hills"),
                        List.of("frozen ground in patterns", "ice caps", "fjords"), 0x749b8c),
                new Region("Low plain of the Khatanga and the Lena delta", "the North Siberian low plain in common use",
                        new Line(72.5, 98, 72.7, 126.5, 74.442, 112.142, 73.042, 79.225, 74.092, 83.308).spots(),
                        "sand, clay and ice in the ground",
                        new Climate(-32, -32, 11.5, 270),
                        "ice sheet of an older time in the west",
                        List.of("flat plain", "hollows and lakes of thawed ice"),
                        List.of("frozen ground in patterns", "river delta", "thick ice in the ground", "lakes "
                                + "behind old ice"), 0xafd392),
                new Region("Putorana", "in common use",
                        new Line(69, 95).spots(),
                        "flat old lavas",
                        new Climate(-29, -29, 12.5, 550),
                        "ice caps",
                        List.of("flat tops with cliffs round them", "wide valleys cut by ice"),
                        List.of("long lakes in deep valleys", "frozen ground in patterns"), 0xcbc580),
                new Region("Anabar plateau", "in common use",
                        new Line(70, 107).spots(),
                        "very old changed rock and granite, limestone round it",
                        new Climate(-35, -35, 12, 300),
                        "none known for sure in the last cold time",
                        List.of("high plateau", "low rounded hills"),
                        List.of("frozen ground in patterns", "caves and sinkholes"), 0xd7d39c),
                new Region("Plateau of the Olenyok", "in common use",
                        new Line(69.5, 118.5).spots(),
                        "flat limestone",
                        new Climate(-37, -36, 13.5, 290),
                        "none",
                        List.of("flat tops with cliffs round them", "ridges and valleys"),
                        List.of("frozen ground in patterns", "caves and sinkholes", "pillars of rock along the "
                                + "rivers"), 0xbcac82),
                new Region("Plateau of the Tunguska", "in common use",
                        new Line(63.5, 99).spots(),
                        "flat old lavas and ash",
                        new Climate(-34, -31, 16, 420),
                        "none",
                        List.of("high plateau", "ridges and valleys"),
                        List.of("wide valleys", "frozen ground in patterns", "bogs"), 0xbdbb84));
    }

    private List<Region> second() {
        return List.of(
                new Region("Yenisei ridge", "in common use",
                        new Line(59.2, 93.3).spots(),
                        "changed rock and granite",
                        new Climate(-22, -20, 17.5, 500),
                        "none",
                        List.of("broad rounded ridges", "low rounded hills"),
                        List.of("wide valleys", "caves and sinkholes"), 0xb3c18d),
                new Region("Plateau of the Angara", "in common use",
                        new Line(57.8, 100).spots(),
                        "sandstone and old lavas",
                        new Climate(-23, -21.5, 18, 400),
                        "none",
                        List.of("high plateau", "ridges and valleys"),
                        List.of("long ridges with one steep side"), 0xb7a779),
                new Region("Plain of Kansk and Irkutsk", "in common use",
                        new Line(55.2, 98.5).spots(),
                        "sandstone, coal beds and loess",
                        new Climate(-20, -19, 18, 400),
                        "none",
                        List.of("low rounded hills", "flat plain"),
                        List.of("shallow round hollows with grass"), 0xd2d599),
                new Region("Plateau of the upper Lena", "in common use",
                        new Line(56.2, 106.5).spots(),
                        "limestone, salt beds and red sandstone",
                        new Climate(-26, -24, 17, 400),
                        "none",
                        List.of("high plateau", "ridges and valleys"),
                        List.of("caves and sinkholes", "frozen ground in patterns"), 0xbab17f),
                new Region("Plateau of the Vilyuy", "in common use",
                        new Line(64.8, 112.5).spots(),
                        "flat old lavas and limestone",
                        new Climate(-35, -33, 16, 320),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("frozen ground in patterns", "bogs"), 0xd4cb95),
                new Region("Plateau of the middle Lena", "in common use",
                        new Line(60.8, 116).spots(),
                        "flat limestone",
                        new Climate(-32, -29, 17.5, 360),
                        "none",
                        List.of("high plateau", "wide valleys"),
                        List.of("caves and sinkholes", "frozen ground in patterns", "pillars of rock along the "
                                + "river"), 0xd2d8a0));
    }

    private List<Region> third() {
        return List.of(
                new Region("Low plain of central Yakutia", "in common use",
                        new Line(63.5, 125).spots(),
                        "river sand and silt with ice in the ground",
                        new Climate(-39, -34, 19, 250),
                        "none, but glaciers at its eastern rim",
                        List.of("flat plain", "hollows and lakes of thawed ice"),
                        List.of("frozen ground in patterns", "river terraces", "dunes"), 0xd0b38b));
    }
}
