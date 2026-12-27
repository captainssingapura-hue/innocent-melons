package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines West Antarctica and the Transantarctic Mountains is divided by: drawn from general knowledge, good to
 * some 20 to 60 km.
 */
record WestAntarcticBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("coats land", Follows.EDGE, 0, new Line(-71.6, 339, -73.3, 340, -74.5, 341, -76, 342,
                -78, 345, -81, 346, -85, 346, -88, 346, -89.7, 346).spots()),
                new Border("pole", Follows.EDGE, 0, new Line(-89.7, 156, -89.7, 180, -89.7, 220, -89.7, 260,
                -89.7, 300, -89.7, 346).spots()),
                new Border("victoria land", Follows.EDGE, 0, new Line(-89.7, 156, -86, 156, -83, 156, -81.5, 154,
                -79.5, 155, -77, 157.5, -74.5, 158, -72, 158, -71, 158.2, -69.8, 159.3, -68, 160).spots()),
                new Border("mountains inland", Follows.GRADUAL, 60, new Line(-83, 156, -84.2, 165, -85.5, 178,
                -86.5, 195, -87.2, 210, -87.5, 235, -87, 260, -86, 285, -85, 300, -83.8, 310, -82.4, 322,
                -81.4, 335, -81, 346).spots()),
                new Border("mountains front", Follows.GRADUAL, 40, new Line(-77.2, 165.5, -77.8, 165, -78, 164.8,
                -78.3, 163.6, -79.5, 161, -81, 161, -82.5, 165, -83.6, 171, -84.5, 182, -85, 195, -85.3, 210,
                -85.8, 225, -86, 245, -85.5, 265, -84.5, 285, -83.3, 298, -82.3, 310, -80.8, 327, -79.6, 342,
                -78, 345).spots()),
                new Border("coats west", Follows.GRADUAL, 40, new Line(-80.8, 327, -79, 325, -77.3, 324.5).spots()),
                new Border("siple", Follows.GRADUAL, 60, new Line(-85.3, 210, -83.5, 208, -82, 210, -80, 210,
                -78.5, 204, -76.8, 202).spots()),
                new Border("byrd", Follows.GRADUAL, 80, new Line(-78.5, 204, -78, 220, -77.8, 235, -77.3, 248,
                -76, 254, -74.6, 257).spots()),
                new Border("ellsworth west", Follows.FOOT, 0, new Line(-76.8, 274, -78, 272, -79.5, 273.5,
                -80.8, 278).spots()),
                new Border("ellsworth east", Follows.FOOT, 0, new Line(-76.8, 274, -77.6, 277, -78.8, 279,
                -80, 280.5, -80.8, 278).spots()),
                new Border("ronne west", Follows.GRADUAL, 60, new Line(-83.3, 298, -82, 288, -80.8, 284, -79, 282,
                -77.5, 282.5, -76, 284, -75.3, 290, -74.8, 295, -74.7, 299, -74.6, 301).spots()),
                new Border("peninsula base", Follows.GRADUAL, 60, new Line(-75.3, 290, -74, 286, -73, 283,
                -72, 281).spots()));
    }
}
