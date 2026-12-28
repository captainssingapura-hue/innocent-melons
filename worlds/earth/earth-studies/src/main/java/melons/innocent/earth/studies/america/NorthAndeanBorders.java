package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the northern Andes and the Guianas is divided by: drawn from general knowledge, good to some 20 to 60
 * km.
 */
record NorthAndeanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("darien", Follows.EDGE, 0, new Line(8.9, -77.3, 8.2, -77.3, 7.6, -77.7,
                7.1, -78.2).spots()),
                new Border("amazon foot", Follows.EDGE, 0, new Line(3, -74.3, 2, -75.1, 1.2, -76.4, 0.2, -77.1,
                -1, -77.8, -2, -78, -3, -78.1).spots()),
                new Border("llanos foot", Follows.FOOT, 0, new Line(10.3, -64.8, 9.8, -65.8, 9.6, -67.3, 9.4, -68.6,
                8.7, -70, 7.8, -71.8, 7, -71.6, 6, -72.3, 5, -73, 4, -73.7, 3, -74.3).spots()),
                new Border("south of the andes", Follows.EDGE, 0, new Line(-3, -78.1, -3.3, -79, -3.5, -79.8,
                -3.3, -80.6).spots()),
                new Border("western foot", Follows.FOOT, 0, new Line(8.2, -77, 7.5, -76.6, 6.5, -76.6, 5.3, -76.4,
                4, -76.8, 3, -77.1, 2, -77.9, 1.2, -78.4, 0, -79, -1.3, -79.2, -2.3, -79, -3.5, -79.8).spots()),
                new Border("north foot", Follows.FOOT, 0, new Line(8.2, -77, 8, -76, 7.6, -75.2,
                8.2, -74.6).spots()),
                new Border("magdalena west", Follows.FOOT, 0, new Line(8.2, -74.6, 7, -74.7, 6, -74.8, 5, -74.9,
                4, -75.1, 3, -75.6, 2, -76).spots()),
                new Border("magdalena east", Follows.FOOT, 0, new Line(8.2, -74.6, 8.4, -73.7, 7.6, -73.6,
                6.6, -73.8, 5.6, -74.3, 4.6, -74.7, 3.5, -74.9, 2.6, -75.3, 2, -76).spots()),
                new Border("knot of pasto", Follows.GRADUAL, 40, new Line(2, -76, 1.7, -77, 2, -77.9).spots()),
                new Border("esmeraldas", Follows.GRADUAL, 40, new Line(1.2, -78.4, 1.4, -79.2, 1.5, -80).spots()),
                new Border("guajira", Follows.GRADUAL, 20, new Line(11.2, -72.6, 11.55, -72, 11.7, -71.3).spots()),
                new Border("tachira", Follows.GRADUAL, 40, new Line(8.3, -72.3, 7.8, -71.8).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("eastern range south", Follows.FOOT, 0, new Line(10.3, -64.8, 9.9, -64.3, 9.9, -63.4,
                10.3, -62.9, 10.3, -62.2).spots()),
                new Border("delta west", Follows.GRADUAL, 40, new Line(10.3, -62.9, 9, -62.7, 7.8, -63.5).spots()),
                new Border("macizo", Follows.GRADUAL, 40, new Line(2, -76, 2, -75.1).spots()),
                new Border("perija west", Follows.FOOT, 0, new Line(8.4, -73.7, 9.4, -73.4, 10.3, -73,
                11.2, -72.6).spots()),
                new Border("perija east", Follows.FOOT, 0, new Line(8.8, -72.8, 8.3, -72.3, 8.6, -71.5, 9.4, -70.8,
                10, -70.6, 10.6, -71.3, 11.2, -71.5).spots()),
                new Border("perija south", Follows.GRADUAL, 40, new Line(8.4, -73.7, 8.8, -72.8).spots()),
                new Border("santa marta west", Follows.FOOT, 0, new Line(11.4, -74.4, 10.9, -74.2,
                10.3, -73.8).spots()),
                new Border("santa marta east", Follows.FOOT, 0, new Line(10.3, -73.8, 10.6, -73.2, 11.1, -73.2,
                11.4, -73.3).spots()),
                new Border("coast range west", Follows.GRADUAL, 40, new Line(10, -70.6, 9.6, -69.8,
                9.4, -68.6).spots()),
                new Border("falcon", Follows.GRADUAL, 40, new Line(10, -70.6, 10.3, -69, 10.6, -68.2).spots()),
                new Border("guiana foot", Follows.FOOT, 0, new Line(9.2, -60, 8.6, -60.2, 7.9, -61.8, 7.8, -63.5,
                7.5, -65.3, 6.6, -67, 5.5, -67.6, 4, -67.8, 3, -68, 2, -68.5).spots()),
                new Border("amazon plain", Follows.EDGE, 0, new Line(2, -68.5, 1.2, -67.3, 0.8, -65.5, 0.8, -63.8,
                0.2, -62.5, 0, -60.5, 0.1, -58, 0.3, -55.5, 0.3, -53.5, 1.2, -51.5, 2.2, -50.6, 2.6, -50.2).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("llanos south", Follows.GRADUAL, 60, new Line(3, -74.3, 3.2, -72.5, 3.3, -70,
                3, -68).spots()),
                new Border("guiana coast", Follows.GRADUAL, 40, new Line(9.2, -60, 7.9, -59.4, 6.8, -58.6,
                6.1, -57.5, 5.5, -56, 5.3, -54.8, 4.9, -53.4, 4.4, -52.2, 3.4, -51.5, 2.2, -50.6).spots()),
                new Border("gran sabana west", Follows.FOOT, 0, new Line(7.4, -62.6, 6.4, -63.4, 5.2, -63.6,
                4.2, -63, 4, -61.8).spots()),
                new Border("gran sabana east", Follows.FOOT, 0, new Line(7.4, -62.6, 6.8, -61.3, 6, -60.4, 5, -59.9,
                4, -61.8).spots()));
    }
}
