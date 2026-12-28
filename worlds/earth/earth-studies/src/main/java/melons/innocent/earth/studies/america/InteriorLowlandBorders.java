package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the inner lowlands and the Ozarks is divided by: drawn from general knowledge, good to some 20 to 60
 * km.
 */
record InteriorLowlandBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("north", Follows.EDGE, 0, new Line(49, -95.8, 49, -98.2, 49, -103.6).spots()),
                new Border("great lakes west", Follows.EDGE, 0, new Line(49, -95.8, 48.6, -93, 48, -90, 47.5, -87,
                46.5, -84.5, 45.5, -83, 43.5, -82.2, 42.3, -83.1).spots()),
                new Border("great plains", Follows.EDGE, 0, new Line(49, -103.6, 47.8, -100.8, 46, -99.3, 44, -98.9,
                42.8, -98, 41.2, -97.9, 40, -98.1, 38.7, -97.9, 37.5, -98.6, 36, -99.4, 34, -99.8, 32.5, -99.6,
                31.3, -98.6, 30.3, -97.9, 29.5, -98.5, 29.3, -100, 29.35, -101).spots()),
                new Border("superior south", Follows.GRADUAL, 60, new Line(49, -95.8, 47.5, -95, 46.5, -93.6,
                45.4, -92.6, 44.6, -90.8, 44.4, -89.2, 45.2, -88, 46, -87.2, 46.6, -86.6, 47.5, -87).spots()),
                new Border("driftless west", Follows.GRADUAL, 40, new Line(44.6, -90.8, 44.6, -92.4, 43.8, -92.4,
                42.9, -91.8, 42.2, -90.8).spots()),
                new Border("driftless east", Follows.GRADUAL, 40, new Line(44.4, -89.2, 43.6, -89.7, 42.9, -89.6,
                42.2, -90.8).spots()),
                new Border("last ice", Follows.GRADUAL, 60, new Line(42.8, -98, 43.6, -96.5, 42.6, -95.2,
                41.7, -93.6, 42.2, -90.8, 41.2, -89.6, 40.2, -89, 39.5, -88, 39.6, -86.5, 39.4, -84.5, 39.7, -83,
                40.4, -82.4, 41, -81.8, 41.5, -81.2, 42.2, -80, 42.6, -79.2, 42.7, -78, 42.8, -76.5,
                42.9, -75.3).spots()),
                new Border("till plains south", Follows.GRADUAL, 60, new Line(38.7, -97.9, 39, -96.6, 39, -95,
                38.9, -93.5, 38.8, -91.5, 38.7, -90.3).spots()),
                new Border("low plateaus north", Follows.FOOT, 0, new Line(38.7, -90.3, 37.9, -89.6, 37.7, -88.6,
                38, -87.6, 38.8, -86.7, 39.4, -86.4, 38.9, -85.3, 38.6, -84, 38.6, -83.4).spots()),
                new Border("plateau west", Follows.FOOT, 0, new Line(39.7, -83, 38.6, -83.4, 37.6, -84, 36.6, -84.9,
                35.6, -85.6, 34.8, -86.4, 34.4, -87.6).spots()),
                new Border("ozark north", Follows.FOOT, 0, new Line(38.7, -90.3, 38.6, -91.8, 38.4, -93, 37.7, -94,
                36.9, -94.9, 36.1, -95.3, 35.5, -95.2).spots()),
                new Border("ozark south", Follows.FOOT, 0, new Line(38.7, -90.3, 37.9, -89.9, 37.1, -89.6,
                36.7, -90.6, 36, -91.2, 35.4, -91.8).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("arkansas valley", Follows.GRADUAL, 40, new Line(35.5, -95.2, 35.6, -93.8,
                35.4, -91.8).spots()),
                new Border("ouachita south", Follows.FOOT, 0, new Line(35.4, -91.8, 34.8, -92.3, 34.3, -93,
                34, -94.3, 34.1, -95.6).spots()),
                new Border("ouachita west", Follows.GRADUAL, 40, new Line(35.5, -95.2, 34.8, -95.8,
                34.1, -95.6).spots()),
                new Border("embayment east", Follows.FOOT, 0, new Line(37.1, -89.6, 36.9, -88.3, 36, -88, 35, -88.1,
                34.4, -87.6).spots()),
                new Border("cross timbers", Follows.GRADUAL, 60, new Line(34.1, -95.6, 33.6, -96.6, 32.5, -97.2,
                31.3, -97.8, 30.3, -97.9).spots()));
    }
}
