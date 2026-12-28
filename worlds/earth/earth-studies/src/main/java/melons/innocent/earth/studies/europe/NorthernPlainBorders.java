package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the north of the plain and the Ural is divided by: drawn from general knowledge, good to some 20 to 60
 * km.
 */
record NorthernPlainBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("fenno", Follows.EDGE, 0, new Line(59.95, 29.7, 60, 31.2, 60.3, 32.6, 60.9, 33.6,
                61, 35.4, 61.7, 36.6, 62.6, 36.9, 63.4, 37.6, 63.95, 38.1, 64.2, 37.8).spots()),
                new Border("vistula", Follows.EDGE, 0, new Line(54.45, 19.6, 54.1, 20.3, 53.7, 21.9,
                53.3, 23.5).spots()),
                new Border("ural and Kazakhstan", Follows.EDGE, 0, new Line(50.7, 60, 51, 59, 50.6, 58.6,
                51.1, 57.5, 50.9, 56.5).spots()),
                new Border("siberia at the ural", Follows.EDGE, 0, new Line(53.9, 61.1, 53.3, 61.6, 52.9, 62.1,
                52.6, 61, 52.1, 60.9, 51.6, 60.4, 51.4, 61.5, 50.8, 61.5, 50.7, 60).spots()),
                new Border("ural east", Follows.EDGE, 0, new Line(68.9, 67.6, 68.2, 66.9, 67.3, 66.5, 66.2, 64.8,
                65.2, 62.3, 64.4, 60.6, 63.4, 60.1, 62.2, 60, 60.5, 60.3, 58.9, 60.9, 57.5, 61.2, 56.1, 61.4,
                55.2, 61.5, 54.4, 61.3, 53.9, 61.1).spots()),
                new Border("last ice", Follows.GRADUAL, 60, new Line(53.3, 23.5, 54, 24.5, 54.6, 26, 54.9, 28.5,
                55.4, 30.5, 56.3, 32.2, 57.6, 33.6, 58.8, 35, 60, 37.5, 61, 39.8, 62.2, 43, 64, 44.5,
                66.2, 44).spots()),
                new Border("baltic hills", Follows.GRADUAL, 60, new Line(57.9, 24.4, 57.6, 26, 57.2, 28, 56.6, 29.5,
                56.3, 32.2).spots()),
                new Border("onega west", Follows.GRADUAL, 60, new Line(60.9, 33.6, 60, 34, 58.8, 35).spots()),
                new Border("uplands south", Follows.GRADUAL, 60, new Line(53.3, 23.5, 52.9, 25.5, 53.1, 27.5,
                53.3, 29.5, 53.8, 31.5, 54, 33, 54.4, 34.5, 54.8, 36, 55.4, 37.6, 56.1, 39.3, 56.3, 40).spots()),
                new Border("upper volga", Follows.GRADUAL, 60, new Line(57.6, 33.6, 56.9, 35.5, 56.4, 37.2,
                56.5, 39, 56.3, 40).spots()),
                new Border("galich", Follows.GRADUAL, 60, new Line(60, 37.5, 59, 40, 58, 42, 57, 44,
                56.3, 44).spots()),
                new Border("uvaly", Follows.GRADUAL, 80, new Line(59, 40, 59.6, 43, 59.8, 46, 60.2, 49, 60.6, 52,
                60.8, 55, 61, 57.5).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("oka", Follows.GRADUAL, 60, new Line(54.8, 36, 54.6, 37.5, 54.8, 38.8, 54.5, 40,
                54.9, 41.6, 55.5, 43, 56.3, 44).spots()),
                new Border("timan west", Follows.GRADUAL, 60, new Line(66.2, 44, 66.1, 46, 65.2, 48.3, 64, 50.5,
                62.8, 52.5, 61.6, 55, 61, 57.5).spots()),
                new Border("timan east", Follows.GRADUAL, 60, new Line(68, 48.6, 66.9, 50, 66, 51, 65, 52.5, 64, 54,
                62.8, 56, 61.9, 58.3).spots()),
                new Border("paykhoy", Follows.GRADUAL, 40, new Line(69.2, 60, 68.6, 62.5, 68.2, 64.8,
                68.2, 66.9).spots()),
                new Border("ural west", Follows.FOOT, 0, new Line(68.2, 64.8, 67, 63, 66, 60.8, 65, 59, 64, 58.7,
                63, 58.4, 61.9, 58.3, 61, 57.5, 60, 57.8, 59, 57.6, 58, 57.5, 57, 57.5, 56.4, 57.2, 55.5, 57.5,
                54.7, 56.8, 53.8, 56.5, 52.9, 56.6, 51.8, 57, 51.1, 57.5).spots()),
                new Border("polar ural", Follows.GRADUAL, 60, new Line(64, 58.7, 64.4, 60.6).spots()),
                new Border("middle ural north", Follows.GRADUAL, 60, new Line(59, 57.6, 58.9, 60.9).spots()),
                new Border("southern ural north", Follows.GRADUAL, 60, new Line(56.4, 57.2, 56.3, 59.5,
                56.1, 61.4).spots()),
                new Border("kama", Follows.GRADUAL, 60, new Line(55.8, 48.7, 55.6, 50.5, 55.7, 52, 56, 53.8,
                56.2, 55.5, 56.4, 57.2).spots()),
                new Border("volga", Follows.RIVER, 0, new Line(56.3, 44, 56.1, 46, 56, 47.5, 55.8, 48.7).spots()));
    }
}
