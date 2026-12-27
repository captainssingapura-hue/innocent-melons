package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Finland, Kola and Karelia. Ground, warmth, rain and ice are from general knowledge, and rough. */
record FinnishRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Finnmark and the fells of Lapland", "own",
                        new Line(69, 25.5, 68.2, 23).spots(),
                        "old changed rock and granite",
                        new Climate(-16, -13, 12.5, 430),
                        "ice sheet",
                        List.of("high plateau", "broad rounded ridges"),
                        List.of("bogs", "lakes behind old ice", "frozen ground in patterns"), 0xb9c38f),
                new Region("Kola", "in common use",
                        new Line(67.8, 35, 67, 40.9).spots(),
                        "old granite and changed rock",
                        new Climate(-12, -10, 12, 480),
                        "ice sheet",
                        List.of("high plain", "broad rounded ridges"),
                        List.of("ice-carved peaks", "lake basins", "bogs"), 0xb5ab76),
                new Region("Hills of Kainuu and southern Lapland", "in common use",
                        new Line(66.2, 28).spots(),
                        "old granite and changed rock",
                        new Climate(-14, -12, 15, 580),
                        "ice sheet",
                        List.of("low rounded hills", "bogs"),
                        List.of("single hills over a worn plain", "lakes behind old ice"), 0xc2d392),
                new Region("Plain of Ostrobothnia", "in common use",
                        new Line(64.3, 25, 62.8, 22.4, 63.292, 21.225, 65.025, 24.792).spots(),
                        "sea clay and sand over granite",
                        new Climate(-10, -6, 16, 560),
                        "ice sheet",
                        List.of("flat plain"),
                        List.of("bogs", "land still rising from the sea"), 0xcbce86),
                new Region("Lake country of Finland", "in common use",
                        new Line(62.4, 27).spots(),
                        "granite and changed rock under stones left by ice",
                        new Climate(-10, -7, 17, 620),
                        "ice sheet",
                        List.of("lakes behind old ice", "low rounded hills"),
                        List.of("long ridges of gravel", "low mounds left by ice"), 0xc1cf8a),
                new Region("Coast of southern Finland and Aland", "in common use",
                        new Line(60.5, 24.5, 60.25, 20, 60.158, 21.792, 60.058, 20.525).spots(),
                        "granite with sea clay",
                        new Climate(-6, -3, 17.5, 660),
                        "ice sheet",
                        List.of("flat plain", "many low islands"),
                        List.of("bare rock", "long ridges of gravel"), 0xb8d496));
    }

    private List<Region> second() {
        return List.of(
                new Region("Karelia", "in common use",
                        new Line(63.4, 33.5, 65.108, 35.742).spots(),
                        "granite and changed rock under stones left by ice",
                        new Climate(-12, -9, 16.5, 580),
                        "ice sheet",
                        List.of("lakes behind old ice", "low rounded hills"),
                        List.of("bogs", "long ridges of gravel"), 0xcbc77f));
    }
}
