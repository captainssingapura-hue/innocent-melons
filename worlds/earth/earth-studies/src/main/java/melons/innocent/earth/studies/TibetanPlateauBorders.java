package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The lines the Tibetan plateau is divided by: drawn from general knowledge, good to some 20 to 40 km. */
record TibetanPlateauBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("pamir", Follows.EDGE, 0, new Line(39.7, 73.9, 39.3, 73.7, 38.5, 73.9, 38.3, 74.8,
                37.4, 74.9, 37, 74.6, 36.8, 75.5, 36.2, 76, 35.6, 76.6, 35.3, 77.4, 35.2, 78.1).spots()),
                new Border("ngari west", Follows.EDGE, 0, new Line(35.2, 78.1, 34.3, 78.8, 33.4, 78.9, 32.6, 78.7,
                32.3, 78.5, 31.3, 78.7, 31, 79.4, 30.6, 80.2, 30.2, 80.9, 30.1, 81.4).spots()),
                new Border("himalaya south", Follows.EDGE, 0, new Line(30.1, 81.4, 29.6, 82.3, 29.2, 83.4,
                28.8, 84.2, 28.4, 84.9, 28.2, 85.2, 27.9, 85.9, 27.75, 86.7, 27.7, 87.4, 27.7, 88.1, 27.3, 88.7,
                27.4, 89.1, 27.9, 89.7, 28, 90.5, 27.85, 91.3, 27.75, 91.7).spots()),
                new Border("yarkand", Follows.GRADUAL, 40, new Line(38.5, 76.1, 37.6, 75.9, 37, 76.4, 36.4, 77.2,
                36, 78.2, 35.5, 79.1, 34.6, 80).spots()),
                new Border("karakoram south", Follows.GRADUAL, 40, new Line(35.2, 78.1, 34.9, 79, 34.6, 80).spots()),
                new Border("kunlun south", Follows.GRADUAL, 60, new Line(34.6, 80, 35.2, 81, 35.5, 82.5, 35.6, 84,
                35.7, 86, 35.7, 88, 35.6, 90, 35.5, 91.5, 35.5, 93, 35.4, 94.5, 35.3, 96, 35.2, 97.5, 35.1, 98.8,
                35.2, 99.8).spots()),
                new Border("altun south", Follows.GRADUAL, 40, new Line(38.05, 86.3, 37.9, 87.5, 38.1, 89,
                38.25, 90.1).spots()),
                new Border("qaidam north", Follows.FOOT, 0, new Line(38.25, 90.1, 38.75, 91.2, 38.8, 92.4,
                38.9, 93.4, 38.75, 94.3, 38.4, 95.2, 38, 95.9, 37.7, 96.6, 37.45, 97.2, 37.3, 98, 37, 98.5,
                36.8, 98.8).spots()),
                new Border("qaidam south", Follows.FOOT, 0, new Line(38.25, 90.1, 37.9, 90.4, 37.6, 91.3,
                37.1, 92.3, 36.6, 93.3, 36.2, 94.5, 36.05, 95.5, 36, 96.5, 35.95, 97.5, 36.15, 98.2, 36.5, 98.7,
                36.8, 98.8).spots()),
                new Border("qilian south", Follows.FOOT, 0, new Line(36.8, 98.8, 37.2, 99.3, 37.4, 100, 37.4, 100.9,
                37.1, 101.6, 36.95, 102.1, 37, 102.5, 37.1, 102.9).spots()),
                new Border("qinghai west", Follows.GRADUAL, 40, new Line(36.8, 98.8, 36.1, 98.9, 35.6, 99.3,
                35.2, 99.8).spots()),
                new Border("qinghai south", Follows.GRADUAL, 60, new Line(35.2, 99.8, 35.3, 100.6, 35.2, 101.4,
                35, 102.2, 34.8, 102.9, 34.9, 103.3).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("ngari east", Follows.GRADUAL, 80, new Line(31.1, 82.5, 31.9, 82.2, 32.6, 81.8, 33.4, 81,
                34.1, 80.3, 34.6, 80).spots()),
                new Border("mayum", Follows.GRADUAL, 40, new Line(31.1, 82.5, 30.6, 82.5, 30, 82.2).spots()),
                new Border("himalaya north", Follows.FOOT, 0, new Line(30.1, 81.4, 30, 82.2, 29.5, 83.3,
                29.05, 84.3, 28.85, 85.2, 28.7, 85.7, 28.45, 86.3, 28.35, 87.2, 28.4, 88, 28.2, 88.9, 28.3, 89.9,
                28.4, 90.6, 28.3, 91.4, 28.45, 92.3, 28.7, 93.9).spots()),
                new Border("gangdise", Follows.GRADUAL, 40, new Line(31.1, 82.5, 30.9, 83.2, 30.6, 84.2, 30.4, 85.5,
                30.1, 87, 30.1, 88.3, 30.2, 89.6, 30.5, 90.6, 30.75, 91.3, 30.8, 92.2, 30.7, 93).spots()),
                new Border("gongbo", Follows.GRADUAL, 40, new Line(30.7, 93, 30.2, 93.1, 29.6, 93.3, 29, 93.4,
                28.7, 93.9).spots()),
                new Border("qiangtang east", Follows.GRADUAL, 100, new Line(35.6, 90, 34.6, 90, 33.6, 90.3,
                32.8, 90.8, 32.3, 91, 31.5, 91.1, 30.75, 91.3).spots()),
                new Border("golog north", Follows.GRADUAL, 100, new Line(32.8, 90.8, 32.9, 92, 33.1, 93.5, 33.7, 95,
                34.1, 96.5, 34.4, 98.2, 34.7, 99.2, 35.2, 99.8).spots()),
                new Border("gorges north", Follows.GRADUAL, 80, new Line(30.7, 93, 31.3, 94, 31.9, 94.9, 32.3, 96,
                32.7, 96.9, 32.6, 98, 32.7, 99.3, 32.6, 100.5, 32.4, 101.6, 32.3, 102.6, 32.9, 103.2, 33.6, 103.6,
                34, 103.9, 34.4, 104.3).spots()),
                new Border("himalaya crest", Follows.GRADUAL, 30, new Line(27.75, 91.7, 27.9, 92.4, 28.3, 93.1,
                28.7, 93.9, 29.2, 94.5, 29.65, 95, 29.9, 95.2, 29.65, 95.7, 29.3, 96.2, 29, 96.6, 28.6, 96.9,
                28.2, 97.5).spots()),
                new Border("assam foot", Follows.FOOT, 0, new Line(26.9, 91.9, 26.95, 92.8, 27.2, 93.8, 27.6, 94.5,
                28.1, 95.2, 28.1, 95.9, 27.9, 96.4).spots()),
                new Border("slopes west", Follows.EDGE, 0, new Line(27.75, 91.7, 27.3, 91.7, 26.9, 91.9).spots()),
                new Border("slopes east", Follows.EDGE, 0, new Line(27.9, 96.4, 28, 97.2, 28.2, 97.5).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("gaoligong", Follows.EDGE, 0, new Line(28.2, 97.5, 27.7, 98.3, 27, 98.6,
                26, 98.5).spots()));
    }
}
