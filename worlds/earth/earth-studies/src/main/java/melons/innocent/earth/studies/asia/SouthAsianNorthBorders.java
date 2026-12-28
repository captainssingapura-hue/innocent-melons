package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the north of South Asia is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record SouthAsianNorthBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("west", Follows.EDGE, 0, new Line(24.8, 61.5, 25.3, 61.6, 26.2, 62, 27.04, 62.84,
                27.2, 63, 28, 62.7, 28.7, 62, 29.8, 60.9, 29.4, 62.4, 29.45, 64.2, 29.9, 66.3, 30.9, 66.5,
                31.3, 67.8, 31.9, 69.3, 33, 69.6, 33.6, 70.1, 34.1, 70.2, 34.9, 71.1, 35.5, 71.6, 36.1, 71.3,
                36.7, 71.8).spots()),
                new Border("north", Follows.EDGE, 0, new Line(36.7, 71.8, 36.7, 72.6, 37, 73.1, 37.4, 73.7,
                37.25, 74.4, 37.4, 74.9, 37.4, 74.9, 37, 74.6, 36.8, 75.5, 36.2, 76, 35.6, 76.6, 35.3, 77.4,
                35.2, 78.1).spots()),
                new Border("ngari", Follows.EDGE, 0, new Line(35.2, 78.1, 34.3, 78.8, 33.4, 78.9, 32.6, 78.7,
                32.3, 78.5, 31.3, 78.7, 31, 79.4, 30.6, 80.2, 30.2, 80.9, 30.1, 81.4).spots()),
                new Border("himalaya crest", Follows.EDGE, 0, new Line(30.1, 81.4, 29.6, 82.3, 29.2, 83.4,
                28.8, 84.2, 28.4, 84.9, 28.2, 85.2, 27.9, 85.9, 27.75, 86.7, 27.7, 87.4, 27.7, 88.1, 27.3, 88.7,
                27.4, 89.1, 27.9, 89.7, 28, 90.5, 27.85, 91.3, 27.75, 91.7).spots()),
                new Border("bhutan east", Follows.EDGE, 0, new Line(27.75, 91.7, 27.3, 91.7, 26.9, 91.9).spots()),
                new Border("assam foot", Follows.FOOT, 0, new Line(26.9, 91.9, 26.95, 92.8, 27.2, 93.8, 27.6, 94.5,
                28.1, 95.2, 28.1, 95.9, 27.9, 96.4).spots()),
                new Border("eastern hills", Follows.FOOT, 0, new Line(22.72, 91.4, 22.95, 91.6, 23.4, 91.35,
                23.9, 91.4, 24.25, 91.75, 24.3, 92.1, 24.5, 92.4, 24.7, 92.9, 25, 93.05, 25.4, 93.2, 25.75, 93.6,
                26.1, 94, 26.5, 94.4, 26.85, 94.85, 27.15, 95.4, 27.3, 95.9, 27.55, 96.2, 27.9, 96.4).spots()),
                new Border("himalaya foot", Follows.FOOT, 0, new Line(33.2, 73.7, 33, 74.3, 32.6, 75.2, 32, 75.9,
                31.4, 76.3, 30.8, 76.9, 30.3, 77.7, 29.9, 78.2, 29.4, 79.2, 29, 80, 28.8, 80.6, 28.3, 81.8,
                27.9, 82.6, 27.6, 83.5, 27.5, 84.2, 27.2, 85, 26.95, 86, 26.85, 87, 26.75, 88.2, 26.85, 89.2,
                26.8, 90.3, 26.85, 91.3, 26.9, 91.9).spots()),
                new Border("murree foot", Follows.FOOT, 0, new Line(33.2, 73.7, 33.6, 73.3, 33.75, 72.9,
                33.85, 72.2).spots()),
                new Border("great himalaya", Follows.GRADUAL, 40, new Line(35.2, 74.4, 34.3, 75.4, 33.6, 76.3,
                32.9, 77.2, 32.3, 78, 31.3, 78.7).spots()),
                new Border("indus kohistan", Follows.GRADUAL, 40, new Line(36.7, 72.6, 36.1, 73.4, 35.5, 73.6,
                35.2, 74.4).spots()),
                new Border("middle indus", Follows.RIVER, 0, new Line(35.2, 74.4, 35.4, 74.1, 35.25, 73.3,
                34.9, 72.9, 34.1, 72.75, 33.85, 72.2).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("sutlej", Follows.GRADUAL, 40, new Line(31.3, 78.7, 31.45, 77.6, 31.2, 76.7,
                31.4, 76.3).spots()),
                new Border("tista", Follows.GRADUAL, 40, new Line(27.7, 88.1, 27, 88, 26.75, 88.2).spots()),
                new Border("peshawar", Follows.FOOT, 0, new Line(33.85, 72.2, 34.2, 72.4, 34.45, 72, 34.5, 71.6,
                34.2, 71.2, 34.1, 70.2).spots()),
                new Border("attock", Follows.RIVER, 0, new Line(33.85, 72.2, 33.4, 71.9, 32.95, 71.5).spots()),
                new Border("salt range", Follows.FOOT, 0, new Line(33.2, 73.7, 32.95, 73.5, 32.7, 73, 32.6, 72.3,
                32.5, 71.8, 32.95, 71.5).spots()),
                new Border("bannu", Follows.FOOT, 0, new Line(32.95, 71.5, 32.4, 71.2, 32.2, 70.7,
                32.1, 70.3).spots()),
                new Border("gomal", Follows.GRADUAL, 40, new Line(31.9, 69.3, 32, 69.8, 32.1, 70.3).spots()),
                new Border("sulaiman and kirthar", Follows.FOOT, 0, new Line(32.1, 70.3, 31.5, 70.2, 30.8, 70.3,
                30.1, 70.2, 29.4, 69.9, 28.9, 69.4, 28.8, 68.6, 29.3, 68, 29.5, 67.6, 28.9, 67.4, 28, 67.2,
                27.2, 67.2, 26.4, 67.5, 25.7, 67.7, 25.2, 67.4, 24.9, 66.9, 24.7, 66.6).spots()),
                new Border("kalat", Follows.GRADUAL, 60, new Line(31.3, 67.8, 30.9, 67.4, 30.2, 67.2, 29.2, 66.5,
                28.2, 66.3, 26.9, 66.2, 26, 66.1, 25.4, 66.3, 25.1, 66.4).spots()),
                new Border("makran", Follows.GRADUAL, 60, new Line(27.04, 62.84, 27, 64, 26.9, 65,
                26.9, 66.2).spots()),
                new Border("sindh north", Follows.GRADUAL, 60, new Line(28.9, 69.4, 28.5, 70).spots()),
                new Border("thar north", Follows.GRADUAL, 60, new Line(28.5, 70, 28.9, 71.2, 29.5, 72.5, 29.5, 73.7,
                29.2, 74.8, 28.7, 75.7, 28.5, 76.9).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("thar west", Follows.GRADUAL, 40, new Line(28.5, 70, 27.6, 69.3, 26.8, 68.9, 25.9, 69,
                25, 69.4, 24.4, 69.7).spots()),
                new Border("rann north", Follows.GRADUAL, 20, new Line(23.7, 68, 24.2, 68.8, 24.4, 69.7, 24.6, 71.1,
                24.6, 71.8, 24.3, 72.6).spots()),
                new Border("yamuna west", Follows.GRADUAL, 60, new Line(28.5, 76.9, 29.3, 76.9, 30.2, 77.3,
                30.3, 77.7).spots()),
                new Border("aravalli west", Follows.FOOT, 0, new Line(28.5, 76.9, 28.2, 76, 27.3, 75, 26.5, 74.4,
                25.7, 73.7, 24.9, 73, 24.3, 72.6).spots()),
                new Border("aravalli east", Follows.GRADUAL, 40, new Line(28.5, 76.9, 27.4, 76.9, 26.6, 75.9,
                26, 75.1, 25.3, 74.6, 24.6, 74.4, 24, 74.1, 23.4, 73.6).spots()),
                new Border("plain south", Follows.GRADUAL, 60, new Line(28.5, 76.9, 27.5, 77.4, 26.9, 78.2,
                26.5, 79.2, 25.9, 80.2, 25.3, 81.2, 25.1, 82.2, 25, 83.3, 24.9, 84.3, 24.9, 85.3, 25.1, 86.4,
                25.2, 87.4, 25.2, 87.8).spots()),
                new Border("bengal north", Follows.GRADUAL, 60, new Line(25.2, 87.8, 26, 88.1, 26.75, 88.2).spots()),
                new Border("bengal west", Follows.GRADUAL, 40, new Line(25.2, 87.8, 24.6, 87.7, 23.8, 87.4,
                22.9, 87.2, 22.3, 87.1, 21.7, 86.9, 21.4, 87.2).spots()),
                new Border("brahmaputra bend", Follows.GRADUAL, 40, new Line(25.6, 89.9, 26.1, 89.6,
                26.85, 89.2).spots()),
                new Border("meghalaya north", Follows.FOOT, 0, new Line(25.6, 89.9, 26, 90.8, 26.1, 91.7,
                26.2, 92.6, 26.2, 93.2, 26, 93.6, 25.75, 93.6).spots()),
                new Border("meghalaya south", Follows.FOOT, 0, new Line(25.6, 89.9, 25.2, 90.2, 25.15, 91.2,
                25.1, 92.1, 25, 93.05).spots()));
    }
}
