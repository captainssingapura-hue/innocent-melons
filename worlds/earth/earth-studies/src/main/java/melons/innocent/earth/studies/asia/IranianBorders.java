package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Iran is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record IranianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("caspian", Follows.EDGE, 0, new Line(38.4, 48.9, 38.45, 48.4, 38.9, 48.05, 39.35, 48.1,
                39.65, 48, 39.3, 47.2, 38.9, 46.5, 38.85, 46.1, 39.6, 45.2, 39.8, 44.6, 40.05, 43.65).spots()),
                new Border("iran west", Follows.EDGE, 0, new Line(40.05, 43.65, 39.5, 44.4, 38.9, 44.3, 38.3, 44.4,
                37.7, 44.6, 37.1, 44.8, 36.6, 45.1, 35.9, 45.4, 35.5, 46, 35, 46.1).spots()),
                new Border("zagros foot", Follows.FOOT, 0, new Line(35, 46.1, 34.4, 45.6, 33.7, 45.9, 33.2, 46.2,
                32.7, 47.2, 32.3, 48.1, 31.8, 48.9, 31.3, 49.6, 30.8, 50, 30.2, 50.3, 29.8, 50.3,
                29.4, 50.2).spots()),
                new Border("alborz west", Follows.GRADUAL, 40, new Line(38.85, 46.1, 38.1, 46.5, 37.7, 47.3,
                37.3, 48.2, 36.9, 48.9, 36.6, 49.6).spots()),
                new Border("gilan foot", Follows.FOOT, 0, new Line(38.4, 48.9, 38, 48.7, 37.5, 48.95, 37, 49.3,
                36.8, 49.9, 36.65, 50.4, 36.55, 51.2, 36.5, 51.9, 36.4, 52.6, 36.5, 53.3, 36.75, 54.1, 36.95, 54.8,
                37.3, 55.5, 38.05, 56).spots()),
                new Border("north", Follows.EDGE, 0, new Line(37.3, 53.3, 37.35, 53.9, 37.5, 54.7, 37.5, 55.4,
                38.05, 56, 38.15, 57.1, 37.9, 57.5, 37.65, 58.2, 37.6, 58.6, 37.4, 59.3, 37, 59.7, 36.6, 60.4,
                36.6, 61.1, 35.9, 61.2, 35.25, 61.3).spots()),
                new Border("alborz south", Follows.FOOT, 0, new Line(36.6, 49.6, 36.3, 49.9, 36, 50.6, 35.85, 51.3,
                35.65, 52, 35.5, 52.8, 35.75, 53.6, 36.2, 54.5, 36.5, 55.3, 36.7, 56).spots()),
                new Border("khorasan", Follows.GRADUAL, 60, new Line(37.3, 55.5, 37, 55.9, 36.7, 56).spots()),
                new Border("binalud", Follows.FOOT, 0, new Line(36.7, 56, 36.4, 57.2, 36.34, 57.51, 36.2, 58.2,
                35.9, 59.1, 35.5, 60, 35.25, 61.3).spots()),
                new Border("azerbaijan south", Follows.GRADUAL, 60, new Line(36.6, 49.6, 36.6, 48.6, 36.6, 47.5,
                36.4, 46.4, 36.6, 45.1).spots()),
                new Border("sanandaj", Follows.GRADUAL, 60, new Line(36.6, 49.6, 35.8, 49.6, 35, 49.8, 34.2, 50,
                33.4, 51, 32.7, 51.9, 31.8, 52.9, 30.8, 54, 30, 55, 29.2, 56.2, 28.4, 57.2, 27.8, 56.8).spots()),
                new Border("zagros thrust", Follows.FOOT, 0, new Line(35, 46.1, 34.6, 46.9, 34.1, 47.7, 33.5, 48.8,
                32.8, 49.7, 32, 50.6, 31.2, 51.3, 30.4, 52, 29.6, 53.1, 28.9, 54.4, 28.3, 55.6, 27.8, 56.8).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("minab", Follows.GRADUAL, 30, new Line(27.8, 56.8, 27.3, 56.9, 26.9, 56.7).spots()),
                new Border("kavir south", Follows.GRADUAL, 80, new Line(34.2, 50, 33.8, 50.8, 33.7, 51.6, 33.8, 53,
                33.9, 54.5, 33.8, 56, 34.2, 57.2, 34.6, 58.2).spots()),
                new Border("kavir east", Follows.GRADUAL, 60, new Line(34.6, 58.2, 35.3, 58, 35.9, 57.6,
                36.34, 57.51).spots()),
                new Border("lut west", Follows.FOOT, 0, new Line(33.8, 56, 32.9, 56.2, 32, 56.7, 31.2, 57.3,
                30.4, 57.5, 29.6, 58.2, 29, 58.9, 28.5, 59.6).spots()),
                new Border("lut east", Follows.GRADUAL, 40, new Line(34.6, 58.2, 33.5, 58.4, 32.4, 58.9, 31.5, 59.2,
                30.6, 59.6, 29.7, 59.8, 28.9, 60.1, 28.5, 59.6).spots()),
                new Border("jaz murian", Follows.FOOT, 0, new Line(28.4, 57.2, 27.9, 57.6, 28, 58.6, 28.3, 59.3,
                28.5, 59.6).spots()),
                new Border("taftan south", Follows.GRADUAL, 40, new Line(28.5, 59.6, 28.2, 60.4, 27.9, 61.5,
                28, 62.7).spots()),
                new Border("makran north", Follows.FOOT, 0, new Line(27.3, 56.9, 27.2, 57.5, 26.9, 58.4, 26.8, 59.4,
                26.9, 60.4, 27.1, 61.4, 27.2, 63).spots()),
                new Border("sistan west", Follows.GRADUAL, 40, new Line(35.25, 61.3, 34.4, 60.8, 33.4, 60.5,
                32.8, 60.56, 32.4, 60.6, 31.4, 60.8, 30.5, 60.8, 29.8, 60.9).spots()),
                new Border("pakistan south", Follows.EDGE, 0, new Line(24.8, 61.5, 25.3, 61.6, 26.2, 62, 27.2, 63,
                28, 62.7, 28.7, 62, 29.8, 60.9).spots()));
    }
}
