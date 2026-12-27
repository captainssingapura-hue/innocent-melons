package melons.innocent.earth.studies.russia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines West Siberia and the Altai is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record WestSiberianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("ural east", Follows.EDGE, 0, new Line(68.9, 67.6, 68.2, 66.9, 67.3, 66.5, 66.2, 64.8,
                65.2, 62.3, 64.4, 60.6, 63.4, 60.1, 62.2, 60, 60.5, 60.3, 58.9, 60.9, 57.5, 61.2, 56.1, 61.4,
                55.2, 61.5, 54.4, 61.3, 53.9, 61.1).spots()),
                new Border("kazakhstan", Follows.EDGE, 0, new Line(54.3, 76.6, 53.9, 75.5, 53.5, 74.5, 53.6, 73.4,
                54.1, 72.5, 54.2, 71.3, 55.2, 70.8, 55.3, 69, 54.9, 68.2, 54.6, 66, 54.2, 64.5, 53.9, 62.5,
                53.9, 61.1).spots()),
                new Border("altai west", Follows.EDGE, 0, new Line(49.1, 86.8, 49.6, 86.6, 49.8, 85.9, 49.6, 85.3,
                50, 84.6, 50.25, 84.1, 50.8, 83.5, 51, 82.7, 50.8, 81.6, 51.3, 80.7, 50.9, 80, 52, 79, 53.2, 78,
                54, 77, 54.3, 76.6).spots()),
                new Border("altai south", Follows.EDGE, 0, new Line(49.1, 86.8, 49.1, 87.7).spots()),
                new Border("tuva", Follows.EDGE, 0, new Line(49.1, 87.7, 49.2, 88.2, 49.5, 88.9, 49.5, 89.7, 50, 90,
                50.4, 91.3, 50.7, 92.3, 50.8, 92.9, 50.6, 94.3, 50.1, 94.6, 50, 95.6, 49.95, 96.9, 49.75, 97.8,
                50.3, 98.3, 51, 98, 51.5, 98.5, 52.1, 98.9).spots()),
                new Border("sayan south", Follows.EDGE, 0, new Line(52.1, 98.9, 51.9, 99.7, 51.7, 100.5,
                51.4, 102.1).spots()),
                new Border("tunka", Follows.EDGE, 0, new Line(51.4, 102.1, 51.6, 103, 51.8, 103.8).spots()),
                new Border("sayan north", Follows.EDGE, 0, new Line(56.1, 92.8, 55.8, 94.5, 55, 96.5, 54.3, 98.8,
                53.4, 101, 52.5, 103, 51.8, 103.8).spots()),
                new Border("yenisei", Follows.EDGE, 0, new Line(72.3, 80.5, 71, 83.2, 70, 83.3, 69.4, 86.1,
                68.4, 86.6, 67.4, 86.5, 66.5, 86.8, 65.8, 87.9, 64.5, 87.6, 63.2, 87.8, 61.6, 90.2, 60.5, 90.1,
                59.5, 90.9, 58.45, 92.3, 57.6, 93.1, 56.1, 92.8).spots()),
                new Border("yamal south", Follows.GRADUAL, 80, new Line(67.3, 66.5, 67.2, 69, 67.4, 72, 67.3, 75,
                67.5, 78, 68.2, 82, 69.4, 86.1).spots()),
                new Border("ridges north", Follows.GRADUAL, 80, new Line(65.2, 62.3, 64.4, 66, 64, 70, 64, 74,
                63.9, 79, 64.3, 84, 64.5, 87.6).spots()),
                new Border("ridges south", Follows.GRADUAL, 80, new Line(63.4, 60.1, 62.8, 64, 62.6, 69, 62.7, 74,
                62.4, 79, 61.8, 84, 61.6, 90.2).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("vasyugan north", Follows.GRADUAL, 60, new Line(60.5, 60.3, 60.2, 64, 59.8, 68, 59.7, 72,
                59.5, 76, 59.3, 80, 59.5, 86, 59.5, 90.9).spots()),
                new Border("steppe north", Follows.GRADUAL, 80, new Line(57.5, 61.2, 56.7, 65, 56.5, 69, 56.3, 73,
                56.1, 77, 55.8, 80.5, 55.6, 83.8).spots()),
                new Border("mountain foot", Follows.FOOT, 0, new Line(50.8, 83.5, 51.4, 83.2, 52, 84.2, 52.3, 86,
                53.2, 85.4, 54, 84.5, 54.7, 83.7, 55.6, 83.8, 56, 86, 56.2, 88, 56.3, 90, 56.1, 91.4,
                56.1, 92.8).spots()),
                new Border("shoria south", Follows.GRADUAL, 40, new Line(52.3, 86, 52.2, 87.2, 52.3, 88.6).spots()),
                new Border("altai east", Follows.GRADUAL, 40, new Line(52.3, 88.6, 51.3, 89, 50.6, 89.2,
                50, 90).spots()),
                new Border("alatau east", Follows.FOOT, 0, new Line(56.3, 90, 55.2, 89.4, 54.3, 89.4, 53.3, 89.7,
                52.8, 89.7, 52.3, 88.6).spots()),
                new Border("west sayan north", Follows.FOOT, 0, new Line(52.8, 89.7, 52.8, 90.8, 53, 92,
                53.8, 93.3).spots()),
                new Border("east sayan west", Follows.FOOT, 0, new Line(53.8, 93.3, 54.5, 92.9, 55.3, 92,
                56.1, 91.4).spots()),
                new Border("tuva north", Follows.FOOT, 0, new Line(50.6, 89.2, 51.1, 90.3, 51.7, 91.5, 52, 93,
                52.1, 94.6, 52.4, 96.4).spots()),
                new Border("sayans", Follows.GRADUAL, 40, new Line(53.8, 93.3, 53.2, 95, 52.4, 96.4).spots()),
                new Border("todzha", Follows.GRADUAL, 40, new Line(52.4, 96.4, 51.4, 96.6, 49.95, 96.9).spots()));
    }
}
