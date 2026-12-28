package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the south of the plain is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record SouthernPlainBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("vistula south", Follows.EDGE, 0, new Line(53.3, 23.5, 52.7, 23.6, 52, 23.5, 51.3, 23.2,
                50.7, 23, 50.1, 23.1, 49.5, 22.6).spots()),
                new Border("carpathians", Follows.EDGE, 0, new Line(49.5, 22.6, 49.1, 23.5, 48.6, 24.4, 48.1, 25.1,
                47.5, 25.9, 46.9, 26.4, 46.2, 26.9, 45.7, 27).spots()),
                new Border("danube delta", Follows.EDGE, 0, new Line(45.7, 27, 45.4, 28.1, 45.25, 28.9,
                45.4, 29.9).spots()),
                new Border("manych", Follows.EDGE, 0, new Line(47.25, 39.2, 47.1, 40, 46.9, 41, 46.5, 42, 46.1, 43,
                45.8, 44.2, 45.5, 45.2, 45, 46.4, 44.8, 47.2).spots()),
                new Border("kazakhstan", Follows.EDGE, 0, new Line(50.9, 56.5, 51.1, 55.6, 50.6, 54.6, 51.2, 53.5,
                51.4, 52.5, 51.6, 51, 51.7, 50.7, 51.3, 49.5, 50.8, 48.7, 50, 48.7, 49.9, 47.5, 50.4, 47.3,
                50.1, 46.8, 49.2, 47, 48.4, 46.5, 48.2, 47.1, 47.7, 48, 46.6, 48.5, 46.2, 49.1, 45.2, 49.8).spots()),
                new Border("polesye south", Follows.GRADUAL, 60, new Line(51.3, 23.2, 50.8, 25, 50.6, 27,
                50.4, 28.8, 50.5, 30.3, 51.3, 31.5, 52, 33, 52.9, 33.8, 54, 33).spots()),
                new Border("steppe west", Follows.GRADUAL, 60, new Line(45.7, 27, 46.4, 28.4, 47, 29.3, 47.6, 30.5,
                47.9, 31.6).spots()),
                new Border("bug", Follows.GRADUAL, 60, new Line(50.4, 28.8, 49.4, 29.2, 48.5, 30.3,
                47.9, 31.6).spots()),
                new Border("dnieper", Follows.RIVER, 0, new Line(50.5, 30.3, 49.8, 31.4, 49.4, 32.1, 49, 33.3,
                48.5, 34.7, 48.5, 35.1, 47.85, 35.1).spots()),
                new Border("steppe north", Follows.GRADUAL, 60, new Line(47.9, 31.6, 47.6, 33.3,
                47.85, 35.1).spots()),
                new Border("central west", Follows.GRADUAL, 60, new Line(52.9, 33.8, 51.8, 34, 50.8, 34.3, 50, 35,
                49.2, 36, 48.7, 36.8).spots()),
                new Border("samara", Follows.GRADUAL, 40, new Line(48.5, 35.1, 48.6, 36, 48.7, 36.8).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("azov upland", Follows.GRADUAL, 40, new Line(47.85, 35.1, 47.2, 36.4, 46.7, 37).spots()),
                new Border("donets", Follows.GRADUAL, 40, new Line(48.7, 36.8, 48.9, 38, 48.6, 39.6, 48.1, 40.8,
                47.6, 40.2, 47.25, 39.2).spots()),
                new Border("crimea", Follows.FOOT, 0, new Line(45.1, 35.5, 45.15, 35, 45.05, 34.4, 44.8, 33.8,
                44.65, 33.4).spots()),
                new Border("oka-don west", Follows.GRADUAL, 60, new Line(54.5, 40, 53.3, 39, 52.3, 39.1, 51.3, 39.2,
                50.2, 40, 49.6, 41.5).spots()),
                new Border("don bend", Follows.GRADUAL, 60, new Line(49.6, 41.5, 49, 41, 48.5, 40.9,
                48.1, 40.8).spots()),
                new Border("volga upland west", Follows.GRADUAL, 60, new Line(54.9, 41.6, 53.8, 42.6, 52.5, 43,
                51.2, 43.2, 50.2, 42.6, 49.6, 41.5).spots()),
                new Border("don and volga", Follows.GRADUAL, 40, new Line(49.6, 41.5, 49.3, 43, 48.7, 44,
                48.5, 44.7).spots()),
                new Border("lower volga", Follows.RIVER, 0, new Line(55.8, 48.7, 55.1, 48.9, 54.3, 48.4, 53.5, 49,
                53.1, 48.5, 52.2, 47.8, 51.5, 46, 50.8, 45.7, 50, 45.4, 49.2, 44.9, 48.5, 44.7).spots()),
                new Border("yergeni", Follows.FOOT, 0, new Line(48.5, 44.7, 47.5, 44.4, 46.5, 44.3,
                45.8, 44.2).spots()),
                new Border("caspian north", Follows.GRADUAL, 60, new Line(50, 45.4, 50, 46.3, 50.1, 46.8).spots()),
                new Border("high volga side", Follows.GRADUAL, 80, new Line(55.6, 50.5, 54.5, 51, 53.5, 51,
                52.5, 50.8, 51.6, 51).spots()));
    }
}
