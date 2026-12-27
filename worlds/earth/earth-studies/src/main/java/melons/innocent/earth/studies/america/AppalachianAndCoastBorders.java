package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the Appalachian lands and the coastal plains is divided by: drawn from general knowledge, good to some
 * 20 to 60 km.
 */
record AppalachianAndCoastBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("great lakes east", Follows.EDGE, 0, new Line(42.3, -83.1, 41.8, -82.6, 42.6, -79.8,
                43.2, -79, 43.6, -77, 44.3, -76, 45, -74.8, 45, -73, 45, -71.5, 46.3, -70, 47.3, -69, 47.1, -67.9,
                45.6, -67.6, 45, -66.9).spots()),
                new Border("rio grande", Follows.EDGE, 0, new Line(25.95, -96.8, 26, -98, 26.5, -99.1, 27.5, -99.6,
                28.7, -100.5, 29.35, -101).spots()),
                new Border("balcones", Follows.EDGE, 0, new Line(30.3, -97.9, 29.5, -98.5, 29.3, -100,
                29.35, -101).spots()),
                new Border("allegheny front", Follows.FOOT, 0, new Line(42.9, -75.3, 42.3, -74.1, 41.6, -74.7,
                41.2, -76.2, 41, -77.6, 40.2, -78.6, 39.2, -79.2, 38.2, -80, 37.4, -81, 36.7, -82.4, 36, -84,
                35, -85.4, 34, -86.3, 33.2, -87.2).spots()),
                new Border("plateau south", Follows.FOOT, 0, new Line(34.4, -87.6, 33.7, -87.8,
                33.2, -87.2).spots()),
                new Border("great valley east", Follows.FOOT, 0, new Line(41.4, -73.9, 40.7, -75.2, 40.3, -76.4,
                39.6, -77.6, 38.8, -78.3, 37.8, -79.2, 37, -80.3, 36.4, -81.9, 35.6, -83.3, 34.9, -84.5, 34, -85.4,
                33.2, -86, 32.7, -86.4).spots()),
                new Border("blue ridge east", Follows.FOOT, 0, new Line(40.3, -76.4, 39.8, -77.4, 38.6, -78.1,
                37.5, -79.3, 36.6, -80.5, 35.8, -81.6, 35.25, -82.1, 34.9, -83, 34.4, -84, 34.9, -84.5).spots()),
                new Border("fall line", Follows.FOOT, 0, new Line(40.7, -74, 40.2, -74.8, 39.7, -75.7, 39.1, -76.8,
                38.3, -77.4, 37.5, -77.5, 36.4, -77.8, 35.5, -78.7, 34.6, -79.9, 34, -81, 33.4, -82, 32.8, -83.7,
                32.5, -85, 32.7, -86.4, 33.2, -87.2).spots()),
                new Border("sound", Follows.GRADUAL, 20, new Line(40.7, -74, 40.85, -73.6, 41.05, -73, 41.15, -72.2,
                41.1, -71.3).spots()),
                new Border("adirondacks north", Follows.FOOT, 0, new Line(43.1, -75.2, 43.9, -75.6, 44.6, -75,
                44.85, -74, 44.5, -73.5).spots()),
                new Border("adirondacks south", Follows.FOOT, 0, new Line(43.1, -75.2, 43.05, -74.2, 43.5, -73.6,
                44.5, -73.5).spots()),
                new Border("new england west", Follows.GRADUAL, 40, new Line(41.4, -73.9, 42.3, -73.6, 43.3, -73.35,
                44.2, -73.2, 45, -73).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("erie", Follows.GRADUAL, 20, new Line(42.2, -80, 42.6, -79.8).spots()),
                new Border("thousand islands", Follows.GRADUAL, 20, new Line(43.9, -75.6, 44.3, -76).spots()),
                new Border("whitehall", Follows.GRADUAL, 20, new Line(43.5, -73.6, 43.3, -73.35).spots()),
                new Border("mohawk", Follows.GRADUAL, 40, new Line(42.9, -75.3, 43.1, -75.2).spots()),
                new Border("hudson", Follows.GRADUAL, 20, new Line(41.4, -73.9, 41, -73.95, 40.7, -74).spots()),
                new Border("bluffs", Follows.FOOT, 0, new Line(37.1, -89.6, 36.4, -89.3, 35.3, -89.8, 34.3, -90,
                33.2, -90.4, 32.3, -90.9, 31.3, -91.4, 30.6, -91.2).spots()),
                new Border("delta west", Follows.FOOT, 0, new Line(35.4, -91.8, 34.6, -91.9, 33.8, -91.7,
                32.8, -91.9, 31.8, -92, 31, -92.1, 30.4, -92).spots()),
                new Border("delta coast", Follows.GRADUAL, 40, new Line(30.6, -91.2, 30.2, -90.3,
                30.25, -89.4).spots()),
                new Border("delta west coast", Follows.GRADUAL, 40, new Line(30.4, -92, 29.9, -92,
                29.3, -92.4).spots()),
                new Border("florida", Follows.GRADUAL, 60, new Line(30.7, -81.2, 30.5, -82.6, 30.4, -84,
                29.8, -84.4).spots()),
                new Border("carolina and georgia", Follows.GRADUAL, 60, new Line(32.8, -83.7, 31.6, -83.6,
                30.4, -84).spots()));
    }
}
