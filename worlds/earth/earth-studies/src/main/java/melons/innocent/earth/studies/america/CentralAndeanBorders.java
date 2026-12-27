package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the central Andes and the desert coast is divided by: drawn from general knowledge, good to some 20 to
 * 60 km.
 */
record CentralAndeanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("north", Follows.EDGE, 0, new Line(-3, -78.1, -3.3, -79, -3.5, -79.8,
                -3.3, -80.6).spots()),
                new Border("foot north", Follows.EDGE, 0, new Line(-3, -78.1, -4.3, -77.7, -5.6, -77, -7, -76.3,
                -8.5, -75.5, -10, -75.1, -11.2, -74.2, -12.4, -72.8, -13.2, -70.8, -14.3, -68.3, -15.8, -66.9,
                -16.8, -65.6, -17.4, -64.5, -17.9, -63.5).spots()),
                new Border("foot south", Follows.EDGE, 0, new Line(-17.9, -63.5, -19.3, -63.4, -21, -63.3,
                -22.5, -63.6, -23.8, -64, -25, -64.6, -26.2, -65.1, -27.2, -65.3).spots()),
                new Border("foot argentina", Follows.EDGE, 0, new Line(-27.2, -65.3, -26.9, -66.3,
                -27.4, -67.3).spots()),
                new Border("desert east", Follows.FOOT, 0, new Line(-3.5, -79.8, -4.8, -79.9, -6, -79.4, -7.2, -79,
                -8.3, -78.4, -9.6, -77.9, -11, -77, -12.2, -76.3, -13.5, -75.6, -14.7, -74.8, -15.8, -73.4,
                -16.5, -71.8, -17.5, -70.2, -18.5, -69.7, -20, -69.2, -21.5, -68.7, -23, -68.2, -24.5, -68.6,
                -26, -69, -27.2, -69.4).spots()),
                new Border("desert south", Follows.GRADUAL, 60, new Line(-27.2, -69.4, -27.3, -70.2,
                -27.4, -71.2).spots()),
                new Border("arica", Follows.GRADUAL, 40, new Line(-18.5, -69.7, -18.4, -70.6).spots()),
                new Border("altiplano west", Follows.FOOT, 0, new Line(-14.7, -70.9, -15.8, -70.4, -16.8, -69.5,
                -18, -68.9, -19.3, -68.4, -20.5, -68, -21.5, -67.7, -22.3, -67.3).spots()),
                new Border("altiplano east", Follows.FOOT, 0, new Line(-14.7, -70.9, -14.9, -69.6, -15.9, -68.6,
                -16.8, -67.8, -17.9, -66.9, -19, -66.4, -20.2, -66, -21.3, -66, -22.2, -66.2).spots()),
                new Border("chains of peru", Follows.GRADUAL, 40, new Line(-3.3, -79, -5, -78.9, -6.5, -78.2,
                -8, -77.4, -9.3, -76.8, -10.6, -76.1, -12, -75.2, -13.3, -73.8, -14, -72.3, -14.7, -70.9).spots()),
                new Border("volcanoes north", Follows.GRADUAL, 60, new Line(-14.7, -74.8, -14.5, -73,
                -14, -72.3).spots()),
                new Border("carabaya", Follows.GRADUAL, 60, new Line(-14.9, -69.6, -14.3, -68.3).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("puna north", Follows.GRADUAL, 40, new Line(-22.3, -67.3, -22.2, -66.2).spots()),
                new Border("puna east", Follows.FOOT, 0, new Line(-22.2, -66.2, -23.3, -65.9, -24.5, -66.2,
                -25.5, -66.5, -26.6, -66.8, -27.4, -67.3).spots()),
                new Border("puna west", Follows.GRADUAL, 40, new Line(-22.3, -67.3, -23.5, -67.2, -24.8, -68,
                -26, -68.3, -27.2, -69.4).spots()),
                new Border("puna south", Follows.GRADUAL, 60, new Line(-27.2, -69.4, -27.4, -68.3,
                -27.4, -67.3).spots()),
                new Border("subandean west", Follows.FOOT, 0, new Line(-16.8, -65.6, -17.5, -65.2, -18.5, -64.5,
                -20, -64.5, -21.5, -64.7, -22.8, -65, -24, -65.3, -25, -65.5, -26.2, -65.1).spots()));
    }
}
