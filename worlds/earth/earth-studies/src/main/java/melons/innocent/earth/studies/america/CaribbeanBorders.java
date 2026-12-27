package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the Caribbean islands is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record CaribbeanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("sierra maestra north", Follows.FOOT, 0, new Line(19.8, -77.8, 20.1, -77, 20.25, -76.3,
                20.3, -75.7, 20.65, -76, 20.75, -75.6, 20.85, -74.9).spots()),
                new Border("trinidad hills", Follows.GRADUAL, 40, new Line(22.6, -80.7, 22.4, -79.8, 22, -79.2,
                21.6, -79.4).spots()),
                new Border("salee", Follows.GRADUAL, 10, new Line(16.6, -61.56, 16.3, -61.55, 16.1, -61.52).spots()),
                new Border("pinar", Follows.GRADUAL, 40, new Line(23.3, -82.7, 22.8, -82.9, 22.3, -83.2).spots()),
                new Border("cibao south", Follows.FOOT, 0, new Line(19.95, -72.4, 19.6, -71.7, 19.3, -70.9,
                19, -70.2, 18.92, -69.45, 18.9, -69.3, 18.6, -68.2).spots()),
                new Border("hispaniola east", Follows.GRADUAL, 40, new Line(19, -70.2, 18.5, -70.2,
                18, -70.3).spots()),
                new Border("septentrional", Follows.FOOT, 0, new Line(19.8, -71.9, 19.6, -71, 19.4, -70.3,
                18.92, -69.45).spots()));
    }
}
