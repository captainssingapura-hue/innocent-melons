package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the Caucasus is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record CaucasianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("manych", Follows.EDGE, 0, new Line(47.25, 39.2, 47.1, 40, 46.9, 41, 46.5, 42, 46.1, 43,
                45.8, 44.2, 45.5, 45.2, 45, 46.4, 44.8, 47.2).spots()),
                new Border("caucasus north", Follows.FOOT, 0, new Line(45, 37.1, 44.75, 38.3, 44.61, 38.94,
                44.5, 39.4, 44.3, 40.5, 44.1, 41.7, 43.9, 42.8, 43.4, 43.6, 43.1, 44.6, 43.1, 45.6, 42.95, 46.5,
                42.7, 47.4, 42.2, 48, 41.7, 48.5, 41.2, 49, 40.9, 49.3, 40.6, 49.6).spots()),
                new Border("crest", Follows.GRADUAL, 20, new Line(44.61, 38.94, 43.9, 40.1, 43.4, 41.1, 43.2, 42,
                43.15, 42.9, 42.75, 44.3, 42.5, 45.4, 42.1, 46.2, 41.7, 46.9, 41.3, 47.8, 40.9, 48.8,
                40.65, 49.2).spots()),
                new Border("colchis north", Follows.FOOT, 0, new Line(43.4, 39.8, 43, 40.95, 42.75, 41.6,
                42.5, 42.1, 42.35, 42.7, 42.2, 43.4, 42.1, 43.6).spots()),
                new Border("colchis south", Follows.FOOT, 0, new Line(42.1, 43.6, 42, 43, 41.95, 42.4, 41.9, 42,
                41.6, 41.8).spots()),
                new Border("caucasus south", Follows.FOOT, 0, new Line(42.1, 43.6, 42.1, 44.3, 41.95, 45.1,
                41.7, 45.9, 41.4, 46.6, 41, 47.3, 40.8, 48.1, 40.65, 48.7, 40.65, 49.2, 40.6, 49.6).spots()),
                new Border("lesser caucasus north", Follows.FOOT, 0, new Line(42.1, 43.6, 41.8, 44, 41.5, 44.8,
                41.1, 45.4, 40.8, 46, 40.4, 46.7, 39.9, 47.1, 39.65, 47.6, 39.65, 48).spots()),
                new Border("javakheti", Follows.GRADUAL, 40, new Line(41.8, 44, 41.5, 44, 41, 44, 40.75, 44.3,
                40.5, 44.9, 40, 45.8, 39.6, 46.5, 39.2, 46.5, 38.9, 46.5).spots()),
                new Border("ararat north", Follows.FOOT, 0, new Line(40.05, 43.65, 40.25, 44, 40.35, 44.5,
                39.95, 45, 39.6, 45.2).spots()),
                new Border("georgia west", Follows.GRADUAL, 40, new Line(41.6, 41.5, 41.6, 41.8, 41.6, 42.4,
                41.5, 43, 41.2, 43.3, 40.9, 43.5, 40.05, 43.65).spots()));
    }
}
