package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the Balkans and Greece is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record BalkanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("turkey", Follows.EDGE, 0, new Line(40.7, 26, 41.3, 26.35, 41.7, 26.4, 42, 27,
                42.1, 28.1).spots()),
                new Border("balkan south", Follows.FOOT, 0, new Line(42.75, 28, 42.7, 27.2, 42.65, 26.3, 42.5, 25,
                42.45, 24.3, 42.45, 23.5).spots()),
                new Border("timok", Follows.GRADUAL, 30, new Line(42.45, 23.5, 42.35, 22.5, 42.9, 22.2, 43.5, 22,
                43.9, 21.8, 44.3, 21.5, 44.8, 21.4).spots()),
                new Border("rhodope north", Follows.FOOT, 0, new Line(42.45, 24.3, 42.15, 24.1, 41.95, 24.8,
                41.8, 25.6, 41.7, 26.4).spots()),
                new Border("struma west", Follows.GRADUAL, 40, new Line(42.35, 22.5, 41.6, 22.8,
                41.2, 22.9).spots()),
                new Border("rhodope south", Follows.GRADUAL, 20, new Line(41.2, 22.9, 41.1, 23.5, 41.15, 24.2,
                41.1, 25, 41.1, 25.9, 41.3, 26.35).spots()),
                new Border("serbia west", Follows.GRADUAL, 40, new Line(44.6, 19.6, 43.9, 20.3, 43.2, 20.7,
                42.5, 20.9, 41.7, 20.9, 41, 21.1, 40.5, 21.8, 40.1, 21.9, 39.8, 21.4, 39.2, 21.9, 38.7, 22.3,
                38.3, 22.5).spots()),
                new Border("doiran", Follows.GRADUAL, 40, new Line(41.2, 22.9, 41, 22.4, 40.8, 21.8,
                40.5, 21.8).spots()),
                new Border("karst inner", Follows.GRADUAL, 40, new Line(45.7, 15.3, 44.8, 16.2, 44, 17.2,
                43.3, 18.4, 42.8, 19.6, 42.5, 20.9).spots()),
                new Border("drin", Follows.GRADUAL, 40, new Line(42.5, 20.9, 42.35, 20.2, 42.2, 19.6).spots()),
                new Border("albania inner", Follows.FOOT, 0, new Line(42.5, 19.3, 42.2, 19.6, 41.4, 19.95,
                40.8, 19.95, 40.4, 19.7, 40.2, 19.4).spots()),
                new Border("skadar", Follows.GRADUAL, 20, new Line(42.5, 19.3, 42.2, 19.05, 42, 19).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("isthmus", Follows.GRADUAL, 10, new Line(38.15, 22.95, 37.8, 23.05).spots()),
                new Border("rion", Follows.GRADUAL, 10, new Line(38.33, 21.55, 38.33, 22).spots()),
                new Border("olympus", Follows.GRADUAL, 30, new Line(40.1, 21.9, 40.05, 22.4, 40.1, 22.8).spots()));
    }
}
