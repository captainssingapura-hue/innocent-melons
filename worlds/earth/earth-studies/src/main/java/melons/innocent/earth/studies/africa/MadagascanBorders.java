package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines Madagascar and the islands round it is divided by: drawn from general knowledge, good to some 20 to 60
 * km.
 */
record MadagascanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("eastern scarp", Follows.FOOT, 0, new Line(-14.6, 50.5, -15.5, 49.4, -17, 48.9,
                -18.5, 48.5, -20, 48, -21.5, 47.5, -23, 47.2, -24.6, 46.8, -25.4, 46.8).spots()),
                new Border("western scarp", Follows.FOOT, 0, new Line(-13.9, 47.9, -15, 48, -16.3, 47.5,
                -17.3, 46.7, -18.3, 45.8, -19.3, 45.4, -20.3, 45.6, -21.5, 45.8, -22.8, 45.7, -23.6, 45.7,
                -24.2, 46.2, -24.6, 46.8).spots()),
                new Border("androy north", Follows.GRADUAL, 40, new Line(-23.6, 45.7, -23.8, 44.5,
                -23.6, 43.4).spots()),
                new Border("tsaratanana", Follows.GRADUAL, 40, new Line(-15, 48, -15.2, 48.8, -15.5, 49.4).spots()));
    }
}
