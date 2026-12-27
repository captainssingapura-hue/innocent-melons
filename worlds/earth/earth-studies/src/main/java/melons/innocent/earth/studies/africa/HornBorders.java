package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the plains of the Nile and the Horn of Africa is divided by: drawn from general knowledge, good to
 * some 20 to 60 km.
 */
record HornBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("sahel", Follows.EDGE, 0, new Line(16, 23, 15.8, 26, 15.5, 29, 15.8, 32.5, 16.2, 34.5,
                17, 36.5, 18, 38.6).spots()),
                new Border("sudan west", Follows.EDGE, 0, new Line(16, 23, 14.5, 22.2, 13, 22, 11.5, 22.6, 10, 23.5,
                8.7, 24.2, 7.5, 25.5, 6, 27.2, 5, 28.8, 5, 31).spots()),
                new Border("kenya north", Follows.EDGE, 0, new Line(5, 31, 4.3, 33, 4.6, 35, 4.3, 36.2, 3.6, 38,
                3.9, 40, 4.2, 41.9, 2.5, 41, 0, 41, -1.7, 41.7).spots()),
                new Border("darfur east", Follows.GRADUAL, 60, new Line(15.8, 26, 14, 26, 12, 25.8,
                10.3, 25.5).spots()),
                new Border("sudd north", Follows.GRADUAL, 60, new Line(8.7, 24.2, 9.5, 25, 10.3, 25.5, 10, 28,
                10, 30.5, 10.2, 32.5, 10.5, 34.4).spots()),
                new Border("white nile", Follows.GRADUAL, 60, new Line(15.8, 32.5, 13.5, 32.2, 11.5, 32.3,
                10.2, 32.5).spots()),
                new Border("ironstone", Follows.GRADUAL, 60, new Line(8.7, 24.2, 8.6, 26.5, 8.1, 28.3, 7.1, 29.4,
                6.1, 30.2, 5, 31).spots()),
                new Border("ethiopia west", Follows.FOOT, 0, new Line(17, 36.5, 15.5, 36.9, 14.2, 36.7, 13, 36.1,
                11.8, 35.1, 10.5, 34.4, 9, 34.2, 8, 34.4, 7, 35.2, 6, 35.6, 5.2, 36, 4.3, 36.2).spots()),
                new Border("rift west", Follows.FOOT, 0, new Line(4.3, 36.2, 5.5, 37, 6.5, 37.6, 7.5, 38.1,
                8.3, 38.4, 9, 39.4, 9.6, 39.9).spots()),
                new Border("afar west", Follows.FOOT, 0, new Line(9.6, 39.9, 11, 39.8, 12.5, 39.7, 14, 39.8,
                15, 39.6, 15.7, 39.7).spots()),
                new Border("rift east", Follows.FOOT, 0, new Line(3.6, 38, 5, 38, 6, 38.2, 7, 38.8, 8, 39.4,
                8.8, 40).spots()),
                new Border("afar south", Follows.GRADUAL, 40, new Line(9.6, 39.9, 8.8, 40).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("afar east", Follows.FOOT, 0, new Line(8.8, 40, 9.3, 41, 9.9, 42, 10.7, 42.9,
                11.3, 43.6).spots()),
                new Border("ogaden north", Follows.FOOT, 0, new Line(3.9, 40, 5, 40.2, 6, 40.9, 7.2, 41.9,
                8.4, 42.6, 9.6, 43.2, 10.7, 42.9).spots()),
                new Border("haud", Follows.GRADUAL, 60, new Line(9.6, 43.2, 9.3, 45, 9.2, 47, 9.5, 49,
                9.4, 51.2).spots()),
                new Border("shebelle", Follows.GRADUAL, 60, new Line(4.2, 41.9, 4, 43.5, 4.3, 45, 4.7, 46.5,
                4.9, 48.6).spots()));
    }
}
