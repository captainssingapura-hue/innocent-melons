package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the south of Arabia is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record SouthArabianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("red sea foot", Follows.FOOT, 0, new Line(29.39, 35.14, 28.4, 35, 27.7, 35.7, 26.9, 36.6,
                26.1, 37.1, 25.3, 37.7, 24.4, 38.5, 23.5, 39.1, 22.7, 39.4, 21.6, 39.6, 20.8, 40.3, 20, 40.9,
                19.1, 41.6, 18.1, 42, 17.2, 42.8, 16.2, 43, 15, 43.4, 14, 43.6, 13.4, 43.8, 13.2, 44.4, 13.3, 45.2,
                13.7, 46, 13.9, 46.8, 14.2, 47.6, 14.6, 48.5, 14.8, 49.2, 14.7, 49.7).spots()),
                new Border("hejaz crest", Follows.GRADUAL, 60, new Line(27.8, 37.2, 27.4, 37.4, 26.6, 37.9,
                25.6, 38.6, 24.6, 39.2, 23.6, 40.2, 22.6, 40.7, 21.5, 41, 20.6, 41.8, 19.6, 42.6, 18.6, 43.2,
                17.4, 43.9, 16.87, 44.3, 16.6, 44.5, 16.16, 44.72, 15.6, 45, 14.7, 45.7, 14.2, 46.4,
                13.9, 46.8).spots()),
                new Border("shield east", Follows.GRADUAL, 60, new Line(25.8, 43.3, 24.8, 44.2, 23.8, 44.8,
                22.8, 45.1, 21.6, 45.2, 20.4, 44.9, 19.4, 44.7, 18.4, 45, 17.5, 44.9, 16.87, 44.3).spots()),
                new Border("tuwayq east", Follows.GRADUAL, 60, new Line(27.7, 42.9, 27.4, 44.2, 26.8, 45.2,
                26.2, 46.1, 25.3, 47, 24.4, 47.8, 23.4, 47.9, 22.2, 47.4, 21, 46.6, 20, 46.2, 19, 45.9,
                18.4, 45).spots()),
                new Border("dahna east", Follows.GRADUAL, 60, new Line(29.6, 47.9, 28.9, 47.4, 28, 47.4, 27, 48,
                26, 48.8, 25, 49.3, 24, 49.5, 23.4, 49.4, 23.4, 47.9).spots()),
                new Border("rub north", Follows.GRADUAL, 60, new Line(23.4, 49.4, 23, 50.6, 22.9, 52, 23, 53.2,
                23.4, 54.4, 23.6, 55.4, 23.6, 56).spots()),
                new Border("oman west", Follows.FOOT, 0, new Line(26.2, 56, 25.4, 55.95, 24.6, 55.9, 24.2, 55.85,
                23.6, 56, 23, 56.5, 22.7, 57.4, 22.6, 58.4, 22.1, 59.2, 21.9, 59.8).spots()),
                new Border("rub east", Follows.GRADUAL, 60, new Line(23.6, 55.4, 22.8, 55.6, 21.8, 55.8, 20.8, 55.6,
                19.6, 54.6, 18.8, 53.6, 18.2, 52.5).spots()),
                new Border("hadramawt north", Follows.FOOT, 0, new Line(18.2, 52.5, 17.6, 51, 17, 49.6, 16.5, 48.4,
                16.2, 47.4, 16.1, 46.5, 16.1, 45.6, 16.16, 44.72).spots()),
                new Border("dhofar", Follows.FOOT, 0, new Line(18.2, 52.5, 18.2, 53.6, 18, 54.6, 17.8, 55.4,
                17.9, 55.8).spots()),
                new Border("batina", Follows.GRADUAL, 20, new Line(24.9, 56.4, 24.3, 56.4, 23.7, 57.2, 23.4, 58,
                23.6, 58.4).spots()));
    }
}
