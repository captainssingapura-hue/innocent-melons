package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the north of Arabia and the Levant is divided by: drawn from general knowledge, good to some 20 to 60
 * km.
 */
record NorthArabianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("taurus", Follows.EDGE, 0, new Line(37.1, 44.8, 37.15, 43.9, 37.15, 43, 37.28, 42.47,
                37.35, 42.2, 37.4, 41.2, 37.7, 40.6, 37.9, 40, 37.7, 39.2, 37.4, 38.4, 37.2, 37.6, 36.95, 36.9,
                36.6, 36.5, 36.32, 36.22, 36.2, 36.1, 36, 35.9).spots()),
                new Border("zagros", Follows.EDGE, 0, new Line(35, 46.1, 34.4, 45.6, 33.7, 45.9, 33.2, 46.2,
                32.7, 47.2, 32.3, 48.1, 31.8, 48.9, 31.3, 49.6, 30.8, 50, 30.2, 50.3, 29.8, 50.3,
                29.4, 50.2).spots()),
                new Border("zakho", Follows.EDGE, 0, new Line(35, 46.1, 35.5, 46, 35.9, 45.4, 36.6, 45.1,
                37.1, 44.8).spots()),
                new Border("sinai", Follows.EDGE, 0, new Line(31.3, 34.2, 30.6, 34.51, 30.4, 34.6, 29.5, 34.9,
                29.2, 34.9).spots()),
                new Border("zagros hills", Follows.FOOT, 0, new Line(37.28, 42.47, 36.9, 43.2, 36.3, 43.8,
                35.6, 44.1, 35, 44.5, 34.5, 45, 34.1, 45.5, 33.7, 45.9).spots()),
                new Border("jezira south", Follows.GRADUAL, 60, new Line(33.7, 45.9, 34, 45.5, 34.3, 44.6,
                34.2, 43.8, 33.8, 42.9, 33.6, 42.4).spots()),
                new Border("euphrates desert", Follows.GRADUAL, 40, new Line(33.6, 42.4, 32.9, 43.1, 32, 44,
                31.2, 45.3, 30.6, 46.4, 30.1, 47.2, 29.6, 47.9).spots()),
                new Border("euphrates syria", Follows.GRADUAL, 60, new Line(33.6, 42.4, 34.4, 41, 35, 40.3,
                35.6, 39, 36, 38, 36.4, 37.3, 36.6, 36.5).spots()),
                new Border("levant inland", Follows.GRADUAL, 40, new Line(36.32, 36.22, 35.4, 36.8, 34.6, 37,
                33.9, 36.6, 33.3, 36.1, 32.6, 36.1, 31.8, 36, 30.8, 35.8, 29.8, 35.6, 29.3, 35.4, 29.39, 35.14,
                29.45, 34.97).spots()),
                new Border("galilee west", Follows.FOOT, 0, new Line(36.2, 36.1, 35.4, 36.1, 34.7, 36.05, 34, 35.8,
                33.2, 35.4, 32.4, 35.05, 31.7, 34.95, 31, 34.7, 30.6, 34.51).spots()),
                new Border("hauran", Follows.GRADUAL, 40, new Line(33.3, 36.1, 33.4, 37, 32.8, 38, 32.1, 38.2,
                31.4, 38, 30.9, 37.3, 31.4, 36.8, 31.8, 36).spots()),
                new Border("shield north", Follows.GRADUAL, 80, new Line(29.3, 35.4, 29.2, 35.9, 28.4, 36.2,
                27.8, 37.2, 27.3, 38.3, 27.3, 39, 27.6, 39.4, 27.75, 40.6, 27.7, 41.6, 27, 42.6,
                25.8, 43.3).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("nafud north", Follows.FOOT, 0, new Line(27.6, 39.4, 28.3, 39, 28.9, 39.4, 29.3, 40.2,
                29.4, 41.2, 28.9, 42.2, 28.4, 42.9, 27.7, 42.9, 27, 42.6).spots()),
                new Border("hisma", Follows.GRADUAL, 60, new Line(29.4, 41.2, 29.8, 39.8, 29.9, 38.4, 29.6, 37.2,
                29.4, 36.4, 29.2, 35.9).spots()),
                new Border("widyan east", Follows.GRADUAL, 60, new Line(28.4, 42.9, 28.8, 44, 29.2, 45.2, 29.8, 46,
                30.6, 46.4).spots()));
    }
}
