package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Britain and Ireland is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record BritishBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("great glen", Follows.FOOT, 0, new Line(56.4, -5.6, 57.1, -4.8, 57.5, -4.2,
                57.7, -3.9).spots()),
                new Border("highland line", Follows.FOOT, 0, new Line(55.9, -5, 56.3, -4.1, 56.7, -3, 57, -2,
                57, -1.9).spots()),
                new Border("southern uplands", Follows.FOOT, 0, new Line(55.15, -5.1, 55.4, -4, 55.75, -3.2,
                56, -2.3).spots()),
                new Border("cheviot", Follows.GRADUAL, 30, new Line(54.9, -3.5, 55.1, -2.8, 55.4, -2.4,
                55.51, -2.23, 55.8, -1.8).spots()),
                new Border("pennines east", Follows.GRADUAL, 30, new Line(55.51, -2.23, 54.9, -1.9, 54.5, -1.7,
                54, -1.6, 53.5, -1.45, 53, -1.5, 52.95, -1.9, 53.3, -2.1, 53.8, -2.3, 54.05, -2.7,
                54.05, -3).spots()),
                new Border("wales", Follows.FOOT, 0, new Line(53.4, -3.4, 52.9, -3.05, 52.3, -3, 51.9, -3,
                51.3, -3.1).spots()),
                new Border("exmoor", Follows.GRADUAL, 30, new Line(51.3, -3.1, 50.9, -3.1, 50.5, -3.3).spots()),
                new Border("oolite", Follows.GRADUAL, 30, new Line(50.5, -2.5, 50.75, -2.6, 51.4, -2.3, 52.1, -1.6,
                52.7, -0.8, 53.5, -0.6, 54.2, -1.1, 54.6, -1.2, 54.7, -0.9).spots()),
                new Border("fens", Follows.GRADUAL, 40, new Line(51.45, 0.8, 51.7, 0, 52.1, 0, 52.6, -0.4,
                53, -0.35, 53.05, 0.45).spots()),
                new Border("donegal", Follows.GRADUAL, 30, new Line(55.25, -7, 54.7, -7.4, 54.35, -8,
                54.3, -8.7).spots()),
                new Border("antrim", Follows.GRADUAL, 30, new Line(55.25, -7, 54.7, -7, 54.35, -6.4,
                54.4, -5.4).spots()),
                new Border("connacht", Follows.GRADUAL, 30, new Line(54.35, -8.9, 53.9, -9.2, 53.4, -9.2,
                53.2, -9.1).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("munster", Follows.GRADUAL, 30, new Line(52.6, -9.8, 52.5, -8.6, 52.3, -8, 52.1, -7.5,
                51.9, -7.4).spots()),
                new Border("leinster", Follows.FOOT, 0, new Line(53.3, -6, 53.1, -6.6, 52.7, -6.9,
                52.1, -7).spots()));
    }
}
