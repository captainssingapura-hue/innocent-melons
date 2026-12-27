package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Afghanistan is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record AfghanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("north rim", Follows.EDGE, 0, new Line(35.25, 61.3, 35.2, 62.3, 35.4, 63, 35.9, 64,
                36.5, 64.7, 37.1, 65.5, 37.35, 66, 37.35, 66.6, 37.1, 67.3, 37.1, 68.4, 37.3, 69.2, 37.6, 69.9,
                37.8, 70.2).spots()),
                new Border("panj", Follows.EDGE, 0, new Line(37.8, 70.2, 38.3, 70.7, 38.45, 71, 38.3, 71.2,
                37.9, 71.45, 37.4, 71.35, 36.9, 71.5, 36.7, 71.8).spots()),
                new Border("pakistan north", Follows.EDGE, 0, new Line(29.8, 60.9, 29.4, 62.4, 29.45, 64.2,
                29.9, 66.3, 30.9, 66.5, 31.3, 67.8, 31.9, 69.3, 33, 69.6, 33.6, 70.1, 34.1, 70.2, 34.9, 71.1,
                35.5, 71.6, 36.1, 71.3, 36.7, 71.8).spots()),
                new Border("turkestan foot", Follows.FOOT, 0, new Line(35.25, 61.3, 35.1, 62, 35.2, 63, 35.8, 64.2,
                36, 65.4, 36.2, 66.6, 36.5, 67.5, 36.6, 68.3, 36.7, 69.4, 37, 70, 37.8, 70.2).spots()),
                new Border("hari rud", Follows.GRADUAL, 40, new Line(34.4, 60.8, 34.45, 62, 34.4, 63, 34.5, 64.2,
                34.6, 65.3, 34.4, 66.6, 34.5, 67.8).spots()),
                new Border("helmand foot", Follows.FOOT, 0, new Line(34.4, 60.8, 33.9, 61.8, 33.3, 62.4, 32.7, 63.2,
                32.2, 64.2, 31.9, 65.2, 31.9, 66, 32.2, 66.9).spots()),
                new Border("ghazni", Follows.GRADUAL, 60, new Line(34.5, 67.8, 34, 67.8, 33.2, 67.4, 32.2, 66.9,
                31.3, 66.9, 30.9, 66.5).spots()),
                new Border("kabul", Follows.GRADUAL, 40, new Line(34.5, 67.8, 35, 68.6, 35.2, 69.4, 34.9, 70.2,
                34.9, 71.1).spots()),
                new Border("sistan east", Follows.GRADUAL, 40, new Line(29.4, 62.4, 30.3, 62.3, 31.2, 62.2,
                32, 61.9, 32.6, 61.3, 32.8, 60.56).spots()));
    }
}
