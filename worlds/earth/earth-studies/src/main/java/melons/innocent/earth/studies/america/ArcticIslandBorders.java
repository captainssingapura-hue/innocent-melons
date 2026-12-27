package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the Arctic islands of Canada is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record ArcticIslandBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("baffin mountains west", Follows.FOOT, 0, new Line(74.3, -84.5, 73, -82, 72, -78.5,
                70.8, -73.5, 69.3, -70.8, 67.8, -68, 66.6, -67.6, 65.7, -66.2).spots()),
                new Border("foxe basin east", Follows.GRADUAL, 60, new Line(69.4, -86.5, 70.3, -84, 70.5, -80.5,
                70.1, -76, 69, -73.3, 67.5, -71.8, 66, -72, 64.9, -73.5, 64.3, -75, 63.6, -76).spots()),
                new Border("borden", Follows.GRADUAL, 40, new Line(72, -78.5, 71.3, -80, 70.5, -80.5).spots()),
                new Border("bellot", Follows.GRADUAL, 10, new Line(72.02, -96.5, 72, -95, 72, -94.3,
                72.02, -93).spots()),
                new Border("innuitian south", Follows.FOOT, 0, new Line(78.6, -90, 78.4, -86, 78.9, -82,
                79.2, -76.5, 79.3, -73.5).spots()));
    }
}
