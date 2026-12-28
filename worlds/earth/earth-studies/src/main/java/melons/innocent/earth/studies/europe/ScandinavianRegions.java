package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of Scandinavia, Denmark and Iceland. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record ScandinavianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Lava belt of Iceland", "own",
                        new Line(64.6, -18.5).spots(),
                        "young lavas and ash",
                        new Climate(-1, 0, 10.5, 1400),
                        "ice sheet; ice caps still",
                        List.of("lava plateau", "volcanic cone"),
                        List.of("ice caps with plains of gravel before them", "lava flows", "hot springs",
                        "gravel plain"), 0x779c7d),
                new Region("Basalt tablelands of Iceland", "own",
                        new Line(65.4, -20.5, 65.3, -14.6).spots(),
                        "old flat lavas",
                        new Climate(-1.5, 0, 10.5, 800),
                        "ice sheet",
                        List.of("flat tops with cliffs round them", "wide valleys cut by ice"),
                        List.of("fjords"), 0x81a490),
                new Region("Faroe Islands", "own",
                        new Line(62.13, -7.02, 61.55, -6.83, 62.292, -6.558).spots(),
                        "old flat lavas",
                        new Climate(4, 4, 11, 1300),
                        "ice cap",
                        List.of("flat tops with cliffs round them", "coastal cliffs"),
                        List.of("fjords"), 0x6cbf61),
                new Region("Fjords of western Norway", "own",
                        new Line(61.2, 6, 59.2, 6, 62.358, 5.942, 59.808, 5.175, 60.308, 5.008, 59.875, 5.375,
                                61.142, 4.942).spots(),
                        "granite and changed rock",
                        new Climate(0, 3, 15, 2000),
                        "ice sheet",
                        List.of("fjords", "steep-sided valleys"),
                        List.of("a flat rim of rock at the sea", "ice-carved peaks"), 0x74c684),
                new Region("High fells of southern Norway", "own",
                        new Line(60.5, 8.1, 62.2, 9).spots(),
                        "granite and changed rock",
                        new Climate(-10, -8, 11, 750),
                        "ice sheet; small glaciers still",
                        List.of("high plateau", "ice-carved peaks"),
                        List.of("wide valleys cut by ice", "glaciers"), 0x69c168),
                new Region("Valleys of southeastern Norway", "own",
                        new Line(60.8, 11).spots(),
                        "granite and changed rock; slate round Oslo",
                        new Climate(-9, -3, 16.5, 750),
                        "ice sheet",
                        List.of("wide valleys", "low rounded hills"),
                        List.of("lake basins", "low mounds left by ice"), 0xb4cd86));
    }

    private List<Region> second() {
        return List.of(
                new Region("Trondelag", "own",
                        new Line(63.6, 10.9, 63.575, 8.808, 63.392, 7.992, 63.742, 8.725).spots(),
                        "slate and lavas, with sea clay",
                        new Climate(-4, -2, 14, 950),
                        "ice sheet",
                        List.of("low rounded hills", "fjords"),
                        List.of("river terraces"), 0x9bd08b),
                new Region("Fjords and islands of northern Norway", "own",
                        new Line(66.4, 13.4, 68.3, 14.6, 70.5, 25, 70.8, 27.6, 69.408, 17.608, 68.942, 15.125,
                                70.658, 22.875, 70.558, 23.475, 67.975, 13.008, 70.108, 19.792, 70.325, 22.642,
                                65.942, 12.542, 66.142, 12.558).spots(),
                        "granite and changed rock",
                        new Climate(-5, -1, 12, 1000),
                        "ice sheet; ice caps still",
                        List.of("fjords", "ice-carved peaks"),
                        List.of("a flat rim of rock at the sea"), 0xa0c570),
                new Region("Scandes of Sweden", "the fells of Rudberg",
                        new Line(65, 14.4, 67.6, 18).spots(),
                        "changed rock in sheets pushed one over another",
                        new Climate(-13, -9, 11.5, 750),
                        "ice sheet; small glaciers still",
                        List.of("broad rounded ridges", "wide valleys cut by ice"),
                        List.of("ice-carved peaks", "lake basins"), 0x69ae76),
                new Region("Hills of inland Norrland", "the Norrland of Rudberg",
                        new Line(64, 16.6, 67, 21.5).spots(),
                        "granite and changed rock under stones left by ice",
                        new Climate(-14, -7, 15, 600),
                        "ice sheet",
                        List.of("single hills over a worn plain", "bogs"),
                        List.of("lakes behind old ice", "low mounds left by ice"), 0xc7cd85),
                new Region("Swedish coast of the Bothnian Gulf", "the coast plain of Rudberg",
                        new Line(64.6, 20.8, 62, 17.2).spots(),
                        "granite and changed rock with sea clay",
                        new Climate(-9, -5, 16, 580),
                        "ice sheet",
                        List.of("flat plain", "low rounded hills"),
                        List.of("land still rising from the sea", "river mouths"), 0xc5d08c),
                new Region("Lowlands of middle Sweden", "the oldest worn plain of Rudberg",
                        new Line(59.2, 15.5).spots(),
                        "granite with sea clay; flat old sea rock in places",
                        new Climate(-4, -1, 17.5, 600),
                        "ice sheet",
                        List.of("flat plain", "blocks parted by breaks"),
                        List.of("lake basins", "low mounds left by ice", "many low islands"), 0xbed598));
    }

    private List<Region> third() {
        return List.of(
                new Region("Highland of southern Sweden", "in common use",
                        new Line(57.3, 14.4).spots(),
                        "granite under stones left by ice",
                        new Climate(-3, -1, 16, 750),
                        "ice sheet",
                        List.of("low rounded hills", "bogs"),
                        List.of("lakes behind old ice", "rocky coast"), 0xbdc879),
                new Region("Gotland and Oland", "own",
                        new Line(57.4, 18.5, 56.75, 16.6).spots(),
                        "flat limestone",
                        new Climate(-0.5, 0, 17, 520),
                        "ice sheet",
                        List.of("flat plain"),
                        List.of("stacks of limestone", "coastal cliffs"), 0xc8d394),
                new Region("Scania and the Danish islands", "own",
                        new Line(55.9, 13.6, 55.5, 11.9, 55.35, 10.4, 56.3, 10.2, 54.875, 11.142, 55.192, 14.775,
                                54.908, 10.758).spots(),
                        "clay and stones left by ice over chalk",
                        new Climate(0, 1.5, 17, 620),
                        "ice sheet",
                        List.of("low mounds left by ice", "flat plain"),
                        List.of("coastal cliffs", "low rounded hills"), 0xc5cd84),
                new Region("Western Jutland", "own",
                        new Line(55.8, 8.8).spots(),
                        "sand washed out from the ice",
                        new Climate(0.5, 1, 16, 850),
                        "before the edge of the ice sheet",
                        List.of("flat plain"),
                        List.of("low old hills", "beaches and sandbars"), 0xaacc82));
    }
}
