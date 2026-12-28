package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines East Antarctica is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record EastAntarcticBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("west", Follows.EDGE, 0, new Line(-71.6, -21, -73.3, -20, -74.5, -19, -76, -18, -78, -15,
                -81, -14, -85, -14, -88, -14, -89.7, -14).spots()),
                new Border("pole", Follows.EDGE, 0, new Line(-89.7, -14, -89.7, 20, -89.7, 60, -89.7, 100,
                -89.7, 130, -89.7, 156).spots()),
                new Border("mountains", Follows.EDGE, 0, new Line(-89.7, 156, -86, 156, -83, 156, -81.5, 154,
                -79.5, 155, -77, 157.5, -74.5, 158, -72, 158, -71, 158.2, -69.8, 159.3, -68, 160).spots()),
                new Border("high ice", Follows.GRADUAL, 150, new Line(-78, -15, -76.5, 0, -76, 20, -75, 40,
                -74.5, 55, -76, 70, -75, 85, -73, 95, -71, 110, -71.5, 125, -71.5, 140, -72, 150, -72, 158).spots()),
                new Border("maud front", Follows.GRADUAL, 40, new Line(-76, -18, -73.5, -10, -71.2, -5, -70.9, 10,
                -71, 20, -70.8, 30, -70.4, 39).spots()),
                new Border("enderby west", Follows.GRADUAL, 60, new Line(-75, 40, -72, 40, -70.4, 39,
                -68.6, 38.5).spots()),
                new Border("enderby east", Follows.GRADUAL, 60, new Line(-74.5, 55, -70.5, 60, -68.5, 61,
                -66.8, 61.5, -65.6, 61.5).spots()),
                new Border("lambert east", Follows.GRADUAL, 60, new Line(-75, 85, -71.5, 78, -70, 77, -69, 77.5,
                -68.3, 77).spots()));
    }
}
