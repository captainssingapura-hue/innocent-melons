package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Central Africa is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record CentralAfricanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("cameroon west", Follows.EDGE, 0, new Line(4.4, 8.5, 5.5, 8.8, 6.5, 9.6, 7, 11, 8, 12.3,
                9.2, 13, 10.5, 13.5, 11.5, 14.3, 12.8, 14.5, 15.3, 14.5).spots()),
                new Border("sahel", Follows.EDGE, 0, new Line(15.3, 14.5, 15.5, 17, 16, 20, 16, 23).spots()),
                new Border("sudan", Follows.EDGE, 0, new Line(16, 23, 14.5, 22.2, 13, 22, 11.5, 22.6, 10, 23.5,
                8.7, 24.2, 7.5, 25.5, 6, 27.2, 5, 28.8, 5, 31).spots()),
                new Border("rift", Follows.EDGE, 0, new Line(5, 31, 3.5, 30.2, 2, 29.9, 1, 29.2, 0, 28.8, -1, 28.3,
                -2, 28, -3.5, 28, -5, 28.6, -6.5, 29, -8.2, 29).spots()),
                new Border("congo south", Follows.EDGE, 0, new Line(-6.1, 12.2, -5.9, 13.5, -5.1, 14.9, -5.3, 16.2,
                -6.3, 17.5, -7, 19, -7.4, 21, -7.6, 23, -7.6, 25, -8, 27, -8.2, 29).spots()),
                new Border("cameroon highlands south", Follows.FOOT, 0, new Line(3.7, 9.3, 4.7, 9.7, 5.2, 10.6,
                5.6, 11.2, 6.2, 12).spots()),
                new Border("cameroon highlands north", Follows.GRADUAL, 40, new Line(6.2, 12, 7, 11).spots()),
                new Border("adamawa north", Follows.FOOT, 0, new Line(8, 12.3, 7.9, 13.4, 7.7, 14.5,
                7.3, 15.2).spots()),
                new Border("adamawa south", Follows.GRADUAL, 60, new Line(6.2, 12, 5.8, 13.5, 6, 15, 6.3, 16.2,
                7.3, 15.2).spots()),
                new Border("logone west", Follows.GRADUAL, 60, new Line(7.7, 14.5, 9, 14.4, 10, 14.5,
                11.5, 14.3).spots()),
                new Border("guera west", Follows.GRADUAL, 60, new Line(15.5, 17, 13.5, 17.3, 11.8, 17, 10.8, 17.8,
                10.6, 19.5, 10.4, 21.5, 10, 23.5).spots()),
                new Border("shari", Follows.GRADUAL, 60, new Line(7.7, 14.5, 8, 16, 8.5, 18, 8.8, 20, 9.3, 22,
                10, 23.5).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("ubangi", Follows.GRADUAL, 60, new Line(6.3, 16.2, 5, 16.5, 4.5, 18.2, 4.6, 20,
                4.5, 22.5, 4.3, 25, 4.6, 27.3, 5, 28.8).spots()),
                new Border("coast foot", Follows.FOOT, 0, new Line(3.7, 9.3, 3, 10.2, 2, 10.2, 1, 10, 0, 10.3,
                -1, 10.6, -2, 11, -3.2, 11.6, -4.2, 12.4, -5, 12.9, -5.9, 13.5).spots()),
                new Border("gabon north", Follows.GRADUAL, 60, new Line(2, 10.2, 1.8, 12, 1.6, 14, 1.5, 16).spots()),
                new Border("congo west", Follows.GRADUAL, 60, new Line(5, 16.5, 3.3, 16.8, 1.5, 16).spots()),
                new Border("bateke west", Follows.GRADUAL, 60, new Line(1.5, 16, 0.5, 14.6, -1, 13.9, -2.5, 13.8,
                -3.8, 14.2, -4.3, 15.3).spots()),
                new Border("bateke east", Follows.GRADUAL, 60, new Line(1.5, 16, 0, 15.8, -1.5, 16, -2.8, 16.1,
                -4.3, 15.3).spots()),
                new Border("pool", Follows.GRADUAL, 40, new Line(-4.3, 15.3, -5.1, 14.9).spots()),
                new Border("congo rim", Follows.GRADUAL, 60, new Line(4.5, 18.2, 3.2, 19.5, 2.9, 21.5, 2.5, 23.5,
                1.6, 25, 0.5, 25.6, -1, 25.4, -2.5, 25, -3.6, 23.8, -3.5, 22, -3.2, 20, -3.2, 18.2,
                -2.8, 16.1).spots()),
                new Border("lindi", Follows.GRADUAL, 60, new Line(0.5, 25.6, 0, 27, 0, 28.8).spots()),
                new Border("maniema south", Follows.GRADUAL, 60, new Line(-3.6, 23.8, -5, 25, -5.5, 27,
                -5, 28.6).spots()),
                new Border("kwango", Follows.GRADUAL, 60, new Line(-3.2, 18.2, -5, 18.6, -7, 19).spots()));
    }
}
