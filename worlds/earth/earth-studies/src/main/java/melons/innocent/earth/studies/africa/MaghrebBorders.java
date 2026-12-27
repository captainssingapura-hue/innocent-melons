package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the Maghreb is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record MaghrebBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("middle of the sahara", Follows.EDGE, 0, new Line(33.95, 10.3, 33.4, 9.3).spots()),
                new Border("tell south", Follows.FOOT, 0, new Line(35.3, -6.3, 34.7, -5.2, 34.2, -4.2, 34.3, -3.2,
                34.6, -2.2, 34.7, -1.2, 35, 0, 35.4, 1.2, 35.8, 2.5, 36, 4, 36, 5.2, 36.2, 6.5, 36.4, 7.8, 36.6, 9,
                36.9, 10.5).spots()),
                new Border("atlas north", Follows.FOOT, 0, new Line(30.7, -10, 31.1, -8.8, 31.5, -7.8, 31.9, -6.8,
                32.5, -6, 33.2, -5.5, 33.9, -4.6, 34.2, -4.2).spots()),
                new Border("high plains west", Follows.FOOT, 0, new Line(34.2, -4.2, 33.6, -3.7, 32.9, -3.5,
                32.5, -3).spots()),
                new Border("high plains south", Follows.FOOT, 0, new Line(32.5, -3, 32.7, -1.6, 33.3, -0.2,
                33.9, 1.2, 34.5, 2.6, 35, 4, 35.4, 5.2, 36, 5.2).spots()),
                new Border("souss", Follows.GRADUAL, 40, new Line(30.7, -10, 30.5, -8.8, 30.7, -8, 30.9, -6.8,
                31.2, -5.5, 31.4, -4.2).spots()),
                new Border("sahara north", Follows.FOOT, 0, new Line(28.6, -11.3, 28.9, -9.8, 29.5, -8.2,
                30.3, -6.5, 30.9, -5, 31.4, -4.2, 31.9, -3, 32, -1.5, 32.5, -0.3, 33.1, 1.2, 33.8, 2.8, 34.5, 4.6,
                34.8, 5.8, 34.7, 7, 34.4, 8.2, 34, 9, 33.95, 10.3).spots()),
                new Border("saharan atlas west", Follows.GRADUAL, 40, new Line(32.5, -3, 31.9, -3).spots()),
                new Border("aures west", Follows.GRADUAL, 40, new Line(35.4, 5.2, 34.8, 5.8).spots()),
                new Border("dorsal", Follows.FOOT, 0, new Line(36.8, 11, 36.3, 10.2, 35.6, 9.5, 35, 9,
                34.4, 8.2).spots()));
    }
}
