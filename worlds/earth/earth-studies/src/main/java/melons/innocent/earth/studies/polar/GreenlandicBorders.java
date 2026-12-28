package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines Greenland, Svalbard and Franz Josef Land is divided by: drawn from general knowledge, good to some 20
 * to 60 km.
 */
record GreenlandicBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("ice west", Follows.GRADUAL, 30, new Line(61, -45.4, 62, -48.6, 64, -49.8, 66, -50,
                68, -50, 69.5, -50, 71, -51.3, 73, -54.4, 74.6, -56.2, 75.6, -58.5, 76.3, -63, 76.8, -66.5,
                77.5, -67, 78.2, -70.5, 79, -65.5, 80, -61, 80.7, -58, 81.2, -50, 81.8, -42, 82, -34, 81.5, -27,
                80.5, -23.5).spots()),
                new Border("ice east", Follows.GRADUAL, 30, new Line(61, -45.4, 60.9, -44, 62, -43.4, 64, -41.8,
                66, -38.5, 67.5, -34.5, 68.5, -31, 69.5, -28.5, 71, -29.5, 72.5, -29, 74, -26.5, 75.5, -24, 77, -23,
                78.5, -22, 79.5, -22.5, 80.5, -23.5).spots()),
                new Border("south tip", Follows.GRADUAL, 20, new Line(61, -45.4, 60.4, -44.4, 59.5, -43.8).spots()),
                new Border("melville", Follows.GRADUAL, 40, new Line(75.6, -58.5, 75.4, -61.5).spots()),
                new Border("humboldt", Follows.GRADUAL, 40, new Line(79, -65.5, 79.2, -68).spots()),
                new Border("crown prince", Follows.GRADUAL, 40, new Line(80.5, -23.5, 80.3, -20, 80.2, -15).spots()),
                new Border("blosseville", Follows.GRADUAL, 40, new Line(69.5, -28.5, 69.3, -25.5,
                69.2, -23).spots()));
    }
}
