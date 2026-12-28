package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the southern Andes and Chile is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record ChileanAndeanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("foot argentina south", Follows.EDGE, 0, new Line(-27.4, -67.3, -28.5, -68, -29.8, -68.3,
                -31.5, -68.6, -33, -69, -34.5, -69.3, -36, -69.7, -37.5, -70.3, -39, -70.8, -41, -71.1, -43, -71.2,
                -45, -71.5, -47, -71.8, -49, -72.5, -50.5, -72.6, -51.8, -72.5, -52.6, -71.8, -53.3, -70.8,
                -54, -69, -54.5, -67.5, -54.7, -66.3, -54.8, -64.8).spots()),
                new Border("high andes west", Follows.FOOT, 0, new Line(-27.2, -69.4, -28.5, -70, -30, -70.4,
                -31.5, -70.6, -33, -70.4, -34.5, -70.6, -36, -71.1, -37.5, -71.6, -39, -72, -40.5, -72.2,
                -41.4, -72.4, -41.7, -72.7).spots()),
                new Border("cross valleys south", Follows.GRADUAL, 40, new Line(-33, -70.4, -32.95, -71,
                -32.9, -71.8).spots()),
                new Border("coast range east", Follows.FOOT, 0, new Line(-32.95, -71, -34, -71.1, -35.5, -71.7,
                -37, -72.3, -38.5, -72.6, -39.6, -72.8, -40.8, -73.2, -41.5, -73.4, -41.7, -72.7).spots()),
                new Border("high andes south", Follows.GRADUAL, 60, new Line(-34.5, -70.6, -34.5, -69.3).spots()),
                new Border("volcanoes south", Follows.GRADUAL, 60, new Line(-41.4, -72.4, -41, -71.1).spots()));
    }
}
