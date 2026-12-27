package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines France, the Low Countries and the Alps is divided by: drawn from general knowledge, good to some 20 to
 * 60 km.
 */
record WesternEuropeanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("pyrenees", Follows.EDGE, 0, new Line(43.45, -1.8, 43.25, -1, 43.1, 0, 43, 0.8,
                42.95, 1.6, 42.8, 2.4, 42.5, 3.2).spots()),
                new Border("alps south", Follows.EDGE, 0, new Line(44.15, 8.3, 44.35, 7.9, 44.6, 7.4, 45.1, 7.4,
                45.5, 7.7, 45.8, 8.5, 45.8, 9.5, 45.6, 10.5, 45.7, 11.4, 46, 12.5, 46.2, 13.3, 45.9, 13.7,
                45.6, 13.65).spots()),
                new Border("alps east", Follows.EDGE, 0, new Line(48.25, 16.35, 47.8, 16.15, 47.4, 16.4, 47, 15.9,
                46.7, 15.9, 46.5, 15.4, 46.25, 14.8, 46, 14.3, 45.8, 14, 45.6, 13.65).spots()),
                new Border("armorica", Follows.GRADUAL, 40, new Line(49.7, -1.2, 49, -0.6, 48.3, -0.1, 47.6, -0.5,
                47, -0.8, 46.4, -1.1, 46.2, -1.6).spots()),
                new Border("poitou", Follows.GRADUAL, 60, new Line(46.4, -1.1, 46.4, 0, 46.3, 1).spots()),
                new Border("limousin foot", Follows.FOOT, 0, new Line(46.3, 1, 45.5, 0.9, 44.9, 1.4, 44.3, 1.9,
                43.6, 2.2, 43.3, 2.2).spots()),
                new Border("bourbonnais foot", Follows.FOOT, 0, new Line(46.3, 1, 46.6, 2, 46.5, 3, 47.1, 3.6,
                47.4, 4.1, 47.1, 4.5).spots()),
                new Border("cevennes foot", Follows.FOOT, 0, new Line(43.3, 2.2, 43.6, 3.2, 44.1, 4.1, 44.7, 4.6,
                45.3, 4.6, 45.8, 4.6, 46.4, 4.6, 47.1, 4.5).spots()),
                new Border("lauragais", Follows.GRADUAL, 30, new Line(43.3, 2.2, 42.95, 1.8, 42.8, 2.4).spots()),
                new Border("burgundy", Follows.GRADUAL, 40, new Line(47.1, 4.5, 47.4, 4.75, 47.9, 5.4,
                47.7, 6.6).spots()),
                new Border("lorraine", Follows.GRADUAL, 40, new Line(47.7, 6.6, 48.5, 6.6, 48.9, 7.3,
                49, 7.75).spots()),
                new Border("saar", Follows.GRADUAL, 40, new Line(49, 7.75, 49.1, 7, 49.6, 5.9).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("ardennes south", Follows.FOOT, 0, new Line(49.6, 5.9, 49.75, 4.8, 50, 4,
                50.3, 3.6).spots()),
                new Border("artois", Follows.GRADUAL, 30, new Line(50.3, 3.6, 50.4, 2.6, 50.8, 1.5).spots()),
                new Border("alps west", Follows.FOOT, 0, new Line(43.4, 7, 43.8, 6.3, 44, 5.6, 44.6, 5.2, 45.2, 5.5,
                45.7, 5.7, 46.1, 6.1).spots()),
                new Border("jura west", Follows.FOOT, 0, new Line(45.7, 5.7, 46.3, 5.5, 46.9, 5.8,
                47.4, 6.9).spots()),
                new Border("belfort", Follows.GRADUAL, 20, new Line(47.7, 6.6, 47.4, 6.9).spots()),
                new Border("jura south", Follows.GRADUAL, 20, new Line(46.1, 6.1, 46.6, 6.45, 47, 6.95, 47.3, 7.6,
                47.5, 8.3, 47.6, 8.6).spots()),
                new Border("jura north", Follows.GRADUAL, 20, new Line(47.4, 6.9, 47.45, 7.5, 47.6, 7.7,
                47.6, 8.6).spots()),
                new Border("alps north", Follows.FOOT, 0, new Line(46.1, 6.1, 46.4, 6.9, 46.7, 7.4, 46.9, 8.1,
                47.2, 8.8, 47.4, 9.6, 47.55, 10.3, 47.7, 11.2, 47.75, 12.2, 47.9, 13, 47.95, 14, 48, 15, 48.1, 15.8,
                48.25, 16.35).spots()),
                new Border("rhine and splugen", Follows.GRADUAL, 60, new Line(47.4, 9.6, 46.8, 9.5, 46.4, 9.4,
                45.8, 9.5).spots()),
                new Border("low countries east", Follows.GRADUAL, 60, new Line(53.6, 7, 52.6, 6.9, 52, 6.4,
                51.5, 6.2, 50.9, 6.3, 50.7, 5.9).spots()));
    }
}
