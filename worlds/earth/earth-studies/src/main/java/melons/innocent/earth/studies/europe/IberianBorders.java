package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Iberia is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record IberianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("pyrenees", Follows.EDGE, 0, new Line(43.45, -1.8, 43.25, -1, 43.1, 0, 43, 0.8,
                42.95, 1.6, 42.8, 2.4, 42.5, 3.2).spots()),
                new Border("galicia east", Follows.GRADUAL, 60, new Line(43.7, -7, 42.8, -6.8, 42.1, -6.6,
                41.4, -6.7, 41, -7, 40.5, -7.3, 40.2, -8.1, 40.2, -9).spots()),
                new Border("cantabrian south", Follows.FOOT, 0, new Line(42.8, -6.8, 42.75, -5.6, 42.85, -4.4,
                42.75, -3.4, 42.7, -2.6, 42.9, -1.9).spots()),
                new Border("euskadi", Follows.GRADUAL, 30, new Line(42.9, -1.9, 43.25, -1.6, 43.45, -1.8).spots()),
                new Border("pyrenees south", Follows.FOOT, 0, new Line(42.9, -1.9, 42.6, -1, 42.3, 0, 42.1, 1,
                42.1, 2, 42.2, 2.6).spots()),
                new Border("emporda", Follows.GRADUAL, 20, new Line(42.2, 2.6, 42.4, 2.95, 42.45, 3.3).spots()),
                new Border("iberian north", Follows.FOOT, 0, new Line(42.7, -2.6, 42.1, -2, 41.6, -1.4, 41.1, -1,
                40.8, -0.2, 40.9, 0.3, 41.1, 0.6).spots()),
                new Border("catalan inland", Follows.FOOT, 0, new Line(41.1, 0.6, 41.4, 1.2, 41.7, 1.8, 42, 2.3,
                42.2, 2.6).spots()),
                new Border("ebro mouth", Follows.GRADUAL, 20, new Line(41.1, 0.6, 40.7, 0.4, 40.5, 0.6).spots()),
                new Border("burgos", Follows.GRADUAL, 30, new Line(42.75, -3.4, 42.1, -3.1, 41.5, -2.7,
                41.2, -2.6).spots()),
                new Border("cuenca west", Follows.GRADUAL, 40, new Line(41.2, -2.6, 40.3, -2.3, 39.7, -1.8,
                39.3, -1.2).spots()),
                new Border("valencia foot", Follows.FOOT, 0, new Line(39.3, -1.2, 39.6, -0.6, 39.8, -0.4,
                40, 0.2).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("central north", Follows.FOOT, 0, new Line(41, -7, 40.6, -6.4, 40.55, -5.6, 40.8, -4.6,
                41.1, -3.8, 41.25, -3.1, 41.2, -2.6).spots()),
                new Border("central south", Follows.FOOT, 0, new Line(40.2, -8.1, 39.9, -7.6, 40.1, -6.2,
                40.1, -5.2, 40.4, -4.3, 40.85, -3.6, 41.05, -3).spots()),
                new Border("central east", Follows.GRADUAL, 20, new Line(41.05, -3, 41.2, -2.6).spots()),
                new Border("alentejo north", Follows.GRADUAL, 40, new Line(39.9, -7.6, 39.4, -7.8, 38.8, -8.1,
                38.2, -8.4, 37.8, -8.9).spots()),
                new Border("morena south", Follows.FOOT, 0, new Line(38.4, -2.8, 38.2, -3.4, 38, -4.4, 37.8, -5.6,
                37.6, -6.4, 37.35, -7, 37.1, -7.3).spots()),
                new Border("betic north", Follows.FOOT, 0, new Line(38.4, -2.8, 37.9, -3.2, 37.6, -4, 37.3, -4.8,
                36.9, -5.5, 36.4, -5.9, 36.05, -6).spots()),
                new Border("mancha east", Follows.GRADUAL, 60, new Line(38.4, -2.8, 38.8, -1.9, 39.3, -1.2).spots()),
                new Border("albacete south", Follows.GRADUAL, 40, new Line(38.8, -1.9, 38.8, -0.9, 38.85, -0.4,
                38.95, 0.1).spots()));
    }
}
