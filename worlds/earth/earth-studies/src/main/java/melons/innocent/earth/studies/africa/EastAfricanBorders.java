package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines East Africa is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record EastAfricanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("congo", Follows.EDGE, 0, new Line(5, 31, 3.5, 30.2, 2, 29.9, 1, 29.2, 0, 28.8, -1, 28.3,
                -2, 28, -3.5, 28, -5, 28.6, -6.5, 29, -8.2, 29).spots()),
                new Border("horn", Follows.EDGE, 0, new Line(5, 31, 4.3, 33, 4.6, 35, 4.3, 36.2, 3.6, 38, 3.9, 40,
                4.2, 41.9, 2.5, 41, 0, 41, -1.7, 41.7).spots()),
                new Border("zambezi", Follows.EDGE, 0, new Line(-8.2, 29, -8.8, 31.1, -9.3, 32.7, -10.5, 33.2,
                -12, 33, -13.6, 32.9, -15, 34.2, -17, 35.3, -17.6, 36.3, -18, 37.2).spots()),
                new Border("west rift east", Follows.FOOT, 0, new Line(5, 31, 3.5, 31.6, 2, 31.6, 1, 30.8,
                0.4, 30.5, -0.6, 30.3, -1.8, 30.4, -3, 30.7, -4.5, 30.3, -6, 30.6, -7.5, 31.1, -8.8, 31.1).spots()),
                new Border("kenya rift west", Follows.FOOT, 0, new Line(4.6, 35, 3, 34.8, 1.5, 34.5, 0, 34.8,
                -1, 34.9, -2, 35, -3.3, 35.2, -4.5, 35.4).spots()),
                new Border("kenya rift east", Follows.FOOT, 0, new Line(4.3, 36.2, 3, 36.8, 2, 36.9, 1, 36.9,
                0.6, 37.5, 0.2, 38.1, -0.7, 37.9, -1.5, 37.2, -2.5, 37, -2.8, 37.8, -3.5, 37.8, -3.8, 36.6,
                -4.5, 35.4).spots()),
                new Border("chalbi east", Follows.GRADUAL, 60, new Line(0.2, 38.1, 1.5, 39, 3.9, 40).spots()),
                new Border("coast foot", Follows.GRADUAL, 60, new Line(0.2, 38.1, -0.7, 38.6, -1.8, 38.9,
                -3.2, 39.2, -4.5, 38.9, -6, 38.3, -7.5, 38.2, -9, 38.5, -10.7, 39.5).spots()),
                new Border("nyika west", Follows.GRADUAL, 60, new Line(-4.5, 35.4, -5.5, 36.3, -6.5, 36.4,
                -7.5, 36).spots()),
                new Border("rukwa north", Follows.GRADUAL, 60, new Line(-7.5, 31.1, -7.2, 32.5, -7.8, 34, -8, 35,
                -7.5, 36).spots()),
                new Border("malawi north", Follows.GRADUAL, 40, new Line(-9.3, 32.7, -9.6, 33.9, -10.2, 34.6,
                -10.8, 35, -11.3, 35.1).spots()),
                new Border("ruvuma north", Follows.GRADUAL, 60, new Line(-9, 36.2, -8.9, 37.3, -9, 38.5).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("ruvuma mouth", Follows.GRADUAL, 40, new Line(-10.7, 39.5, -10.5, 41).spots()),
                new Border("livingstone", Follows.GRADUAL, 60, new Line(-7.5, 36, -9, 36.2, -10.3, 35.6,
                -11.3, 35.1).spots()),
                new Border("malawi east", Follows.FOOT, 0, new Line(-11.3, 35.1, -12.5, 35.2, -14, 35.4,
                -15.2, 35.7, -16.2, 35.7, -17, 35.3).spots()),
                new Border("victoria south", Follows.GRADUAL, 60, new Line(-3, 30.7, -3, 32, -3, 33.5,
                -3.3, 35.2).spots()),
                new Border("mozambique coast", Follows.GRADUAL, 60, new Line(-10.7, 39.5, -12, 40, -14, 40.2,
                -15.5, 39.7, -16.6, 38.6, -17.6, 36.3).spots()));
    }
}
