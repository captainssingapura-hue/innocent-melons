package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the plains of Central Asia is divided by: drawn from general knowledge, good to some 20 to 40
 * km.
 */
record TuranPlainBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("altai north", Follows.EDGE, 0, new Line(49.1, 86.8, 49.6, 86.6, 49.8, 85.9, 49.6, 85.3,
                50, 84.6, 50.25, 84.1, 50.8, 83.5, 51, 82.7, 50.8, 81.6, 51.3, 80.7, 50.9, 80, 52, 79, 53.2, 78,
                54, 77, 54.3, 76.6).spots()),
                new Border("siberia", Follows.EDGE, 0, new Line(54.3, 76.6, 53.9, 75.5, 53.5, 74.5, 53.6, 73.4,
                54.1, 72.5, 54.2, 71.3, 55.2, 70.8, 55.3, 69, 54.9, 68.2, 54.6, 66, 54.2, 64.5, 53.9, 62.5,
                53.9, 61.1, 53.3, 61.6, 52.9, 62.1, 52.6, 61, 52.1, 60.9, 51.6, 60.4, 51.4, 61.5, 50.8, 61.5,
                50.7, 60).spots()),
                new Border("ural", Follows.EDGE, 0, new Line(50.7, 60, 51, 59, 50.6, 58.6, 51.1, 57.5, 50.9, 56.5,
                51.1, 55.6, 50.6, 54.6, 51.2, 53.5, 51.4, 52.5, 51.6, 51, 51.7, 50.7, 51.3, 49.5, 50.8, 48.7,
                50, 48.7, 49.9, 47.5, 50.4, 47.3, 50.1, 46.8, 49.2, 47, 48.4, 46.5, 48.2, 47.1, 47.7, 48,
                46.6, 48.5, 46.2, 49.1, 45.2, 49.8).spots()),
                new Border("khorasan", Follows.EDGE, 0, new Line(37.3, 53.3, 37.35, 53.9, 37.5, 54.7, 37.5, 55.4,
                38.05, 56, 38.15, 57.1, 37.9, 57.5, 37.65, 58.2, 37.6, 58.6, 37.4, 59.3, 37, 59.7, 36.6, 60.4,
                36.6, 61.1, 35.9, 61.2, 35.25, 61.3).spots()),
                new Border("paropamisus", Follows.EDGE, 0, new Line(35.25, 61.3, 35.2, 62.3, 35.4, 63, 35.9, 64,
                36.5, 64.7, 37.1, 65.5, 37.35, 66, 37.35, 66.6, 37.1, 67.3, 37.1, 68.4, 37.3, 69.2, 37.6, 69.9,
                37.8, 70.2).spots()),
                new Border("steppe north", Follows.GRADUAL, 100, new Line(53.5, 61.2, 52.9, 62.6, 52.9, 63.7,
                52.9, 65).spots()),
                new Border("upland north", Follows.GRADUAL, 80, new Line(52.9, 65, 53.3, 66.5, 53.6, 68.5, 53.4, 70,
                52.7, 71.5, 52.3, 73, 52.1, 74.5, 51.6, 76, 51, 77.5, 50.7, 79, 50.3, 80).spots()),
                new Border("turgay east", Follows.GRADUAL, 60, new Line(52.9, 65, 52.2, 65.8, 51.3, 66.3, 50.3, 66,
                49.4, 65.6, 48.6, 65.3).spots()),
                new Border("turgay west", Follows.GRADUAL, 60, new Line(51.1, 61.2, 50.4, 60.7, 49.5, 60.3,
                48.7, 60.2, 48, 60).spots()),
                new Border("turgay south", Follows.GRADUAL, 60, new Line(48, 60, 48.3, 61.5, 48.6, 63, 48.6, 64.3,
                48.6, 65.3).spots()),
                new Border("emba west", Follows.GRADUAL, 60, new Line(51.7, 50.9, 51.1, 51.6, 50.5, 52.5, 50, 53.6,
                49.3, 54.5, 48.5, 54.6, 47.8, 55.2, 47.3, 56.2).spots()),
                new Border("ustyurt north", Follows.FOOT, 0, new Line(47.3, 56.2, 47.2, 57.2, 47.2, 58,
                46.9, 58.8).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("mugodzhar south", Follows.GRADUAL, 40, new Line(46.9, 58.8, 47.5, 59, 47.95, 59.3,
                48, 60).spots()),
                new Border("ustyurt northwest", Follows.FOOT, 0, new Line(47.3, 56.2, 46.7, 55.2, 46.1, 54.6,
                45.5, 54.2).spots()),
                new Border("dead kultuk", Follows.GRADUAL, 20, new Line(45.5, 54.2, 45.5, 53.2).spots()),
                new Border("ustyurt west", Follows.FOOT, 0, new Line(45.5, 54.2, 45, 54.1, 44.4, 54.1, 43.9, 54.5,
                43.3, 54.4, 42.6, 54.5, 42, 54).spots()),
                new Border("kara-bogaz north", Follows.GRADUAL, 20, new Line(41.9, 52, 42, 52.8,
                41.9, 53.4).spots()),
                new Border("ustyurt south", Follows.GRADUAL, 40, new Line(41.2, 54.4, 41.2, 55.2, 41.3, 56.2,
                41.2, 57.3).spots()),
                new Border("sarykamysh", Follows.GRADUAL, 40, new Line(41.2, 57.3, 41.8, 57.3).spots()),
                new Border("ustyurt east", Follows.FOOT, 0, new Line(41.8, 57.3, 42.4, 57.9, 42.8, 58.2, 43.5, 58.2,
                44.1, 58.35, 44.8, 58.3, 45.5, 58.5, 46.2, 58.8, 46.9, 58.8).spots()),
                new Border("aral shore", Follows.GRADUAL, 40, new Line(44.1, 58.35, 44, 59.5, 43.9, 60.4,
                43.9, 61).spots()),
                new Border("khorezm south", Follows.GRADUAL, 40, new Line(41.8, 57.3, 41.8, 58.2, 41.4, 59,
                41.2, 60, 41.05, 60.9, 40.9, 61.8).spots()),
                new Border("khorezm east", Follows.GRADUAL, 40, new Line(40.9, 61.8, 41.4, 61.4, 42, 61, 42.6, 60.9,
                43.2, 61.1, 43.9, 61).spots()),
                new Border("kyzylkum northwest", Follows.GRADUAL, 40, new Line(43.9, 61, 44.6, 61.2,
                45.4, 61.7).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("syr south", Follows.GRADUAL, 40, new Line(45.4, 61.7, 45, 62.8, 44.5, 64.2, 44.2, 65.3,
                43.5, 66.3, 42.9, 67.2, 42.2, 67.7, 41.5, 67.8, 41.1, 67.7).spots()),
                new Border("syr north", Follows.GRADUAL, 40, new Line(45.4, 61.7, 46.1, 61.5, 46.2, 62.5,
                45.95, 63.6, 45.7, 64.5, 45.4, 65.4, 45.1, 66.3).spots()),
                new Border("aral sands east", Follows.GRADUAL, 80, new Line(48.6, 65.3, 47.8, 65.8, 47, 66,
                46.3, 66.1, 45.7, 66.2, 45.1, 66.3).spots()),
                new Border("hungry steppe north", Follows.GRADUAL, 80, new Line(47, 66, 46.6, 67.5, 46.2, 69,
                46.1, 70.5, 46.2, 72, 46.4, 73.2, 46.7, 74).spots()),
                new Border("chu", Follows.GRADUAL, 40, new Line(45.1, 66.3, 45.2, 67.3, 45, 68.5, 44.9, 69.5,
                44.6, 70.6, 44.3, 71.6, 44.2, 72.5, 43.8, 73.6, 43.4, 74.3, 43.2, 75, 42.95, 75.5).spots()),
                new Border("syr and chu", Follows.GRADUAL, 20, new Line(45.1, 66.3, 44.9, 66.7, 44.7, 67).spots()),
                new Border("chu-ili east", Follows.GRADUAL, 40, new Line(46.7, 74, 46.1, 73.7, 45.4, 73.7,
                44.8, 74.1, 44.3, 74.8, 43.8, 75.5, 43.08, 76).spots()),
                new Border("balkhash north", Follows.GRADUAL, 40, new Line(46.7, 74, 46.75, 75, 46.85, 76, 47, 77.2,
                47.1, 78.5, 47.2, 79.6, 47.3, 80.4).spots()),
                new Border("amu", Follows.RIVER, 0, new Line(37.35, 66, 37.83, 65.2, 38.45, 64.2, 39.08, 63.57,
                39.9, 62.6, 40.9, 61.8).spots()),
                new Border("kyzylkum south", Follows.GRADUAL, 60, new Line(39.9, 62.6, 40.2, 63.3, 40.4, 64.2,
                40.6, 65.2, 40.8, 66.2, 41, 67, 41.1, 67.7).spots()),
                new Border("tashkent north", Follows.GRADUAL, 40, new Line(41.1, 67.7, 41.5, 68.2, 42.1, 68.9,
                42.45, 69.75).spots()),
                new Border("unguz", Follows.GRADUAL, 60, new Line(40.3, 57.2, 40, 58.3, 39.7, 59.5, 39.5, 60.5,
                39.4, 61.6, 39.3, 62.5, 39.08, 63.57).spots()));
    }

    private List<Border> fourth() {
        return List.of(
                new Border("zaunguz west", Follows.GRADUAL, 60, new Line(41.2, 57.3, 40.6, 57.2,
                40.3, 57.2).spots()),
                new Border("caspian karakum east", Follows.GRADUAL, 60, new Line(40.3, 57.2, 39.7, 56.9, 39.2, 56.5,
                39, 56.1).spots()),
                new Border("badkhyz north", Follows.GRADUAL, 60, new Line(36.6, 61.1, 36.5, 61.7, 36.4, 62.5,
                36.5, 63.3, 36.8, 64, 37.05, 64.8, 37.1, 65.5).spots()),
                new Border("zaisan west", Follows.GRADUAL, 40, new Line(48.3, 81.5, 47.7, 80.9).spots()));
    }
}
