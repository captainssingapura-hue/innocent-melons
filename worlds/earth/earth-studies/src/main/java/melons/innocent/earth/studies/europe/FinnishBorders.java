package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Finland, Kola and Karelia is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record FinnishBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("fenno", Follows.EDGE, 0, new Line(59.95, 29.7, 60, 31.2, 60.3, 32.6, 60.9, 33.6,
                61, 35.4, 61.7, 36.6, 62.6, 36.9, 63.4, 37.6, 63.95, 38.1, 64.2, 37.8).spots()),
                new Border("lapland east south", Follows.GRADUAL, 80, new Line(67.5, 24, 67.2, 26, 66.8, 28,
                66.7, 30).spots()),
                new Border("kola west", Follows.GRADUAL, 60, new Line(69.8, 30.5, 69, 29.3, 68, 29.9, 67.3, 30.5,
                66.7, 30).spots()),
                new Border("kola south", Follows.GRADUAL, 60, new Line(66.7, 30, 66.8, 31.4, 67.1, 32.6).spots()),
                new Border("ostrobothnia east", Follows.GRADUAL, 60, new Line(66.3, 23.3, 65.9, 25.9, 65, 26.2,
                64.2, 26, 63.3, 24.6, 62.7, 23, 62.2, 22.2, 61.5, 22.2, 60.9, 22.2).spots()),
                new Border("salpausselka", Follows.GRADUAL, 40, new Line(60.6, 21.2, 60.9, 22.2, 60.95, 23.6,
                61, 25.2, 60.95, 27, 60.7, 28.7, 60.5, 28.5, 60.2, 28.3).spots()),
                new Border("karelia west", Follows.GRADUAL, 60, new Line(60.7, 28.7, 61.5, 29.8, 62.4, 30.5,
                63.5, 30, 64.6, 29.8, 65.7, 29.8, 66.7, 30).spots()),
                new Border("kainuu", Follows.GRADUAL, 60, new Line(65, 26.2, 64.6, 28, 64.6, 29.8).spots()));
    }
}
