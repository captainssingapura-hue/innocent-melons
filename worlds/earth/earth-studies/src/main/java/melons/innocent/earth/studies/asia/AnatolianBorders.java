package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Anatolia is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record AnatolianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("iran", Follows.EDGE, 0, new Line(40.05, 43.65, 39.5, 44.4, 38.9, 44.3, 38.3, 44.4,
                38.02, 44.49, 37.7, 44.6, 37.1, 44.8, 36.6, 45.1).spots()),
                new Border("caspian", Follows.EDGE, 0, new Line(38.4, 48.9, 38.45, 48.4, 38.9, 48.05, 39.35, 48.1,
                39.65, 48, 39.3, 47.2, 38.9, 46.5, 38.85, 46.1, 39.6, 45.2, 39.8, 44.6, 40.05, 43.65).spots()),
                new Border("taurus foot", Follows.FOOT, 0, new Line(37.1, 44.8, 37.15, 43.9, 37.15, 43, 37.35, 42.2,
                37.4, 41.2, 37.7, 40.6, 37.9, 40, 37.7, 39.2, 37.4, 38.4, 37.29, 37.95, 37.2, 37.6, 36.95, 36.9,
                36.6, 36.5, 36.2, 36.1, 36, 35.9).spots()),
                new Border("zakho", Follows.EDGE, 0, new Line(36.6, 45.1, 36.9, 44.9, 37.1, 44.8).spots()),
                new Border("bulgaria", Follows.EDGE, 0, new Line(40.7, 26, 41.3, 26.35, 41.7, 26.4, 42, 27,
                42.1, 28.1).spots()),
                new Border("pontic north", Follows.FOOT, 0, new Line(41.6, 41.5, 41.2, 41, 40.95, 40.2, 40.9, 39.4,
                40.85, 38.4, 40.95, 37.7, 41.1, 36.8, 41.4, 36, 41.75, 35, 42.1, 34.6).spots()),
                new Border("pontic south", Follows.FOOT, 0, new Line(41, 44, 40.7, 43, 40.5, 42.2, 40.3, 41.2,
                40.1, 40.2, 40.1, 39, 40.2, 37.9, 40.1, 36.8, 40.4, 35.7, 40.6, 34.6, 40.6, 33.5, 40.5, 32.4,
                40.4, 31.4, 40.3, 30.4, 40.05, 29.6, 39.95, 28.7).spots()),
                new Border("marmara south", Follows.GRADUAL, 40, new Line(39.95, 28.7, 39.95, 27.8, 39.9, 26.9,
                39.7, 26).spots()),
                new Border("bolu", Follows.GRADUAL, 40, new Line(40.4, 31.4, 40.8, 31, 41.3, 31.2).spots()),
                new Border("taurus north", Follows.FOOT, 0, new Line(38.9, 39.3, 38.6, 38.2, 38.4, 37.2, 38, 36.2,
                37.6, 35.2, 37.4, 34.4, 37.2, 33.4, 37.2, 32.4, 37.7, 31.7, 38.2, 31, 38, 30.2, 37.6, 29.6).spots()),
                new Border("cilician foot", Follows.FOOT, 0, new Line(36.95, 36.9, 37, 36.4, 37.4, 36, 37.45, 35.5,
                37.1, 34.9, 36.75, 34.3, 36.35, 33.9, 36.2, 34).spots()),
                new Border("lycia", Follows.GRADUAL, 40, new Line(37.6, 29.6, 37, 28.9, 36.6, 28.3).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("malatya", Follows.GRADUAL, 40, new Line(38.4, 37.2, 37.9, 37.5, 37.29, 37.95).spots()),
                new Border("aegean inland", Follows.GRADUAL, 60, new Line(40.05, 29.6, 39.7, 29.5, 39.1, 29.7,
                38.6, 29.8, 38, 30.2).spots()),
                new Border("sivas", Follows.GRADUAL, 60, new Line(40.1, 39, 39.6, 38.8, 38.9, 39.3).spots()),
                new Border("upper euphrates", Follows.GRADUAL, 60, new Line(38.9, 39.3, 38.8, 40.4, 38.6, 41.5,
                38.4, 42.4, 38.2, 43.2, 38.02, 44.49).spots()));
    }
}
