package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the Canadian Shield and the lands round it is divided by: drawn from general knowledge, good to some
 * 20 to 60 km.
 */
record CanadianShieldBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("interior plains", Follows.EDGE, 0, new Line(70.2, -124.5, 68, -123, 66.5, -120.5,
                64, -116.5, 62.5, -115, 61, -113.5, 59.5, -111.5, 58.5, -111, 57, -108.5, 55.5, -105.5, 54.6, -102,
                53.8, -99, 52, -97, 50.5, -96.5, 49, -95.8).spots()),
                new Border("great lakes", Follows.EDGE, 0, new Line(49, -95.8, 48.6, -93, 48, -90, 47.5, -87,
                46.5, -84.5, 45.5, -83, 43.5, -82.2, 42.3, -83.1, 41.8, -82.6, 42.6, -79.8, 43.2, -79, 43.6, -77,
                44.3, -76, 45, -74.8, 45, -73, 45, -71.5, 46.3, -70, 47.3, -69, 47.1, -67.9, 45.6, -67.6, 45, -66.9,
                43.9, -66.9).spots()),
                new Border("kazan west", Follows.GRADUAL, 80, new Line(59.5, -111.5, 60.8, -109.5, 62.5, -108.5,
                64.5, -108, 66, -107.3, 67, -107.7, 68.3, -108.3).spots()),
                new Border("kazan south", Follows.GRADUAL, 80, new Line(57, -108.5, 57.5, -104, 57.8, -100,
                58.2, -97, 58.8, -94.8, 59, -93.8).spots()),
                new Border("back river", Follows.GRADUAL, 80, new Line(66, -107.3, 66, -103, 65.6, -99, 65, -95,
                64.6, -91, 64.8, -88, 64.9, -86).spots()),
                new Border("hudson lowland west", Follows.FOOT, 0, new Line(58.8, -94.8, 57.5, -95, 56, -94.3,
                55, -92, 53.8, -89.5, 52.3, -87, 51, -84.5, 50.3, -82.5, 50.4, -80.5, 51, -78.8,
                51.6, -79.3).spots()),
                new Border("nelson", Follows.GRADUAL, 80, new Line(53.8, -99, 54.2, -96, 55, -92).spots()),
                new Border("laurentian west", Follows.GRADUAL, 80, new Line(50.4, -80.5, 49.5, -77.5, 48, -77.3,
                46.8, -78.2, 46.2, -80, 46.1, -81.7, 45.5, -83).spots()),
                new Border("shield north of the laurentians", Follows.GRADUAL, 80, new Line(49.5, -77.5, 50, -74,
                51, -70, 52, -66, 52.5, -62, 53, -59.5, 54, -57.8, 54.4, -55.5).spots()),
                new Border("shield south", Follows.FOOT, 0, new Line(45.5, -83, 44.9, -80.3, 44.7, -79, 44.5, -77.2,
                44.3, -76).spots()),
                new Border("laurentian front", Follows.FOOT, 0, new Line(44.3, -76, 45.2, -76.4, 45.6, -75.5,
                46, -74, 46.7, -72.6, 47, -71.2, 47.6, -70.3, 48.2, -69.4).spots()),
                new Border("appalachian front", Follows.FOOT, 0, new Line(45, -73, 45.7, -72.3, 46.3, -71.3,
                46.8, -70.6, 47.5, -69.9, 48.2, -69.4).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("ungava south", Follows.GRADUAL, 80, new Line(58.8, -79, 58.2, -76, 57.7, -72, 58, -69,
                59.2, -67.5).spots()),
                new Border("torngat west", Follows.FOOT, 0, new Line(61, -65, 59, -65.4, 57.5, -63.7, 56.3, -63,
                55.5, -61.8, 55.2, -59.5, 55.4, -57.5).spots()),
                new Border("bellot", Follows.GRADUAL, 10, new Line(72.02, -96.5, 72, -95, 72, -94.3,
                72.02, -93).spots()),
                new Border("isthmus", Follows.GRADUAL, 20, new Line(46.3, -63.9, 45.95, -64.2, 45.6, -64.7).spots()));
    }
}
