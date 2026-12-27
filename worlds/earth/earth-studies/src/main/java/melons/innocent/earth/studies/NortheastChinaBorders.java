package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The lines Northeast China is divided by: drawn from general knowledge, good to some 20 to 40 km. */
record NortheastChinaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("amur", Follows.RIVER, 0, new Line(53.33, 121.48, 53.48, 122.35,
                53.55, 123.5, 53.2, 124.9, 53.05, 125.6, 52.75, 126, 51.73, 126.65,
                51.35, 126.9, 50.75, 127.3, 50.25, 127.5, 49.8, 127.6, 49.55, 128.5,
                49.35, 129.5, 48.9, 130.4, 48.2, 130.7, 47.75, 130.9, 47.7, 132, 47.75, 132.5,
                48.1, 133.2, 48.37, 134.3, 48.45, 135.05).spots()),
                new Border("ussuri", Follows.RIVER, 0, new Line(48.45, 135.05, 47.9, 134.7,
                47.3, 134.2, 46.75, 134, 46.3, 133.85, 45.9, 133.5, 45.5, 133.1, 45.1, 132.95,
                45.2, 132, 44.95, 131.5, 44.4, 131.15, 43.6, 131.25, 43.2, 131.2, 42.85, 130.85,
                42.6, 130.6, 42.3, 130.7).spots()),
                new Border("tumen", Follows.RIVER, 0, new Line(42.3, 130.7, 42.75, 130.3,
                42.97, 129.85, 42.45, 129.6, 42.05, 128.9, 42, 128.1).spots()),
                new Border("yalu", Follows.RIVER, 0, new Line(42, 128.1, 41.42, 128.2,
                41.8, 126.9, 41.12, 126.2, 40.5, 125, 40.12, 124.4, 39.8, 124.1).spots()),
                new Border("argun", Follows.RIVER, 0, new Line(53.33, 121.48, 52.4, 120.7,
                51.35, 119.9, 50.3, 119.2, 49.8, 118, 49.6, 117.4, 49.6, 116, 49.6, 115.6).spots()),
                new Border("west", Follows.EDGE, 0, new Line(49.6, 115.6, 43.3, 115.6,
                42.9, 117, 42, 117.3, 41, 118.3, 40, 119.8, 39.9, 119.95).spots()),
                new Border("khingan west", Follows.FOOT, 0, new Line(51.35, 119.9, 50.25, 120.2,
                49.28, 120.45, 48.3, 119.95, 47.2, 119.6, 46.5, 119.3, 45.5, 118.4, 44.5, 117.6,
                43.6, 117, 42.9, 117).spots()),
                new Border("khingan east", Follows.FOOT, 0, new Line(49.4, 125.4, 48.8, 124.5,
                48.3, 123.6, 48, 122.75, 47, 122.3, 46.1, 122, 45.4, 121.5, 44.55, 120.9,
                43.9, 119.9).spots()),
                new Border("khingan south", Follows.RIVER, 0, new Line(43.9, 119.9, 43.3, 118.8,
                42.9, 117).spots()),
                new Border("nen head", Follows.RIVER, 0, new Line(49.4, 125.4, 50.2, 125.3,
                50.9, 125.6, 51.35, 126.9).spots()),
                new Border("lesser south", Follows.FOOT, 0, new Line(49.4, 125.4, 48.6, 126.2,
                48.2, 126.7, 47.5, 127, 47, 128, 46.6, 128.8, 46.3, 129.6).spots()),
                new Border("lesser east", Follows.FOOT, 0, new Line(48.9, 130.4, 47.9, 130.6,
                47.35, 130.3, 46.8, 129.9, 46.3, 129.6).spots()),
                new Border("khingan north middle", Follows.GRADUAL, 80, new Line(50.25, 120.2,
                49.9, 122.5, 50.2, 125.3).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("khingan middle south", Follows.GRADUAL, 80, new Line(46.5, 119.3,
                46.4, 120.6, 46.1, 122).spots()),
                new Border("wanda south", Follows.FOOT, 0, new Line(46.3, 129.6, 45.75, 130.4,
                45.2, 130.9, 45.2, 131.9, 45.2, 132).spots()),
                new Border("sanjiang south", Follows.FOOT, 0, new Line(46.3, 129.6, 46.6, 130.4,
                46.6, 131.2, 46.4, 132.2, 46.7, 133, 46.75, 134).spots()),
                new Border("eastern foot", Follows.FOOT, 0, new Line(46.3, 129.6, 45.8, 128.8,
                45.3, 127.6, 44.85, 127.2, 43.95, 126.2, 43.35, 125.3, 43, 124.6, 42.3, 124,
                41.85, 123.8, 41.4, 123.5, 41.15, 123.2, 40.8, 122.8, 40.55, 122.45,
                40.35, 122.2).spots()),
                new Border("dry southwest", Follows.GRADUAL, 100, new Line(46.1, 122, 45, 123.2,
                44.1, 123.7, 43.4, 123.5, 42.5, 122.8, 42, 121.75).spots()),
                new Border("lower liao north", Follows.GRADUAL, 80, new Line(43, 124.6,
                43.3, 124, 43.4, 123.5).spots()),
                new Border("liao west", Follows.FOOT, 0, new Line(43.9, 119.9, 43.1, 120.4,
                42.65, 121.5, 42, 121.75, 41.55, 121.7, 41.15, 121.2, 40.8, 121.25).spots()),
                new Border("liaodong north", Follows.GRADUAL, 60, new Line(41.85, 123.8,
                41.2, 124.6, 40.5, 125).spots()),
                new Border("volcanic", Follows.LAVAS, 0, new Line(42.7, 127.3, 42.75, 128.3,
                42.4, 128.9, 42.05, 128.9).spots()),
                new Border("volcanic west", Follows.LAVAS, 0, new Line(42.7, 127.3, 42.3, 126.9,
                41.78, 127.05).spots()));
    }
}
