package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Italy is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record ItalianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("alps south", Follows.EDGE, 0, new Line(44.15, 8.3, 44.35, 7.9, 44.6, 7.4, 45.1, 7.4,
                45.5, 7.7, 45.8, 8.5, 45.8, 9.5, 45.6, 10.5, 45.7, 11.4, 46, 12.5, 46.2, 13.3, 45.9, 13.7,
                45.6, 13.65).spots()),
                new Border("apennines north", Follows.FOOT, 0, new Line(44.35, 7.9, 44.55, 8.5, 44.85, 9, 44.8, 9.7,
                44.55, 10.5, 44.4, 11.4, 44.15, 12.1, 43.95, 12.6, 44.05, 12.75).spots()),
                new Border("tuscan hills", Follows.GRADUAL, 40, new Line(44.05, 9.9, 44, 10.5, 43.7, 11.4, 43.2, 12,
                42.6, 12.6, 42, 12.95, 41.5, 13.7, 41.1, 14.4, 40.8, 14.75, 40.6, 14.8).spots()),
                new Border("adriatic hills", Follows.GRADUAL, 40, new Line(43.95, 12.6, 43.4, 13, 42.7, 13.5,
                42, 14, 41.6, 14.7, 41.2, 15.4, 40.8, 15.9, 40.4, 16.2, 40.2, 16.8).spots()),
                new Border("garigliano", Follows.GRADUAL, 60, new Line(41.5, 13.7, 41.75, 14.2, 42, 14).spots()),
                new Border("apulia north", Follows.GRADUAL, 40, new Line(41.6, 14.7, 41.8, 15, 42, 15.2).spots()),
                new Border("pollino", Follows.GRADUAL, 30, new Line(39.95, 15.6, 39.8, 16.2, 39.75, 16.7).spots()),
                new Border("nebrodi south", Follows.FOOT, 0, new Line(38.1, 12.9, 37.75, 13.4, 37.65, 14.2,
                37.75, 14.7, 37.45, 15, 37.4, 15.2).spots()));
    }
}
