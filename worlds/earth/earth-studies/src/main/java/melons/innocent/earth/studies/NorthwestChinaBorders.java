package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The lines Northwest China is divided by: drawn from general knowledge, good to some 20 to 40 km. */
record NorthwestChinaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("gobi", Follows.EDGE, 0, new Line(42.4, 107.3, 42, 106, 41.65, 104.9, 41.9, 103.7,
                42.2, 102.3, 42.6, 101.3, 42.7, 100.2, 42.65, 98.5, 42.75, 97.2, 42.75, 96.4, 43.1, 95.9, 44, 95.4,
                44.9, 94.6, 45, 93.3, 45.05, 91.6, 45.3, 90.9, 45.8, 90.95).spots()),
                new Border("altay crest", Follows.EDGE, 0, new Line(45.8, 90.95, 46.6, 91, 47.1, 90.3, 47.9, 89,
                48.5, 88, 49.1, 87.7, 49.1, 86.8, 48.6, 86, 48.3, 85.6).spots()),
                new Border("kazakh", Follows.EDGE, 0, new Line(48.3, 85.6, 47.7, 85.5, 47.3, 85.4, 47.05, 84.9,
                47.2, 83.6, 47.05, 82.9, 46.5, 82.5, 45.9, 82.3, 45.35, 82.5, 45.2, 82.4, 45.35, 81.9, 45.1, 80.9,
                44.8, 80.2, 44.3, 80.4, 43.5, 80.6).spots()),
                new Border("tianshan crest", Follows.EDGE, 0, new Line(43.5, 80.6, 43.1, 80.4, 42.7, 80.2,
                42.2, 80.2, 41.9, 79.2, 41.1, 78.2, 40.7, 76.9, 40.4, 76.2, 40.5, 75.4, 40.3, 74.6, 39.9, 73.9,
                39.7, 73.9).spots()),
                new Border("kizilsu", Follows.GRADUAL, 40, new Line(39.7, 73.9, 39.7, 74.5, 39.55, 75.1).spots()),
                new Border("altay south", Follows.FOOT, 0, new Line(48.3, 85.6, 48.2, 86.4, 48, 87.3, 47.8, 88,
                47.4, 88.8, 46.95, 89.4, 46.5, 90.1, 46.1, 90.6, 45.8, 90.95).spots()),
                new Border("junggar west", Follows.FOOT, 0, new Line(47.3, 85.4, 47.25, 86, 47.1, 86.8, 46.7, 86.6,
                46.3, 85.9, 45.9, 85.2, 45.65, 84.8, 45.3, 84.2, 45.2, 83.5, 45.3, 82.8, 45.35, 82.5).spots()),
                new Border("tianshan north", Follows.FOOT, 0, new Line(45.2, 82.4, 44.85, 82.4, 44.5, 82.7,
                44.35, 83.6, 44.3, 84.6, 44.1, 85.5, 43.95, 86.3, 43.85, 87.2, 43.9, 87.8, 43.95, 88.5, 43.95, 89.3,
                43.7, 90.3, 43.8, 91.3, 43.9, 92.3, 43.95, 93.2, 43.8, 94.2, 44, 95.4).spots()),
                new Border("ili north", Follows.FOOT, 0, new Line(44.3, 80.4, 44.25, 81, 44.05, 81.9, 43.85, 82.6,
                43.6, 83.5, 43.4, 84.1).spots()),
                new Border("ili south", Follows.FOOT, 0, new Line(43.4, 84.1, 43.2, 83.3, 43.25, 82.6, 43.35, 81.9,
                43.5, 81.3, 43.55, 80.9, 43.5, 80.6).spots()),
                new Border("turpan north", Follows.FOOT, 0, new Line(42.7, 88, 43.1, 88.6, 43.2, 89.3, 43.2, 90.2,
                43.2, 91.2, 43.15, 92.2, 43.1, 93.2, 42.95, 94, 42.9, 94.8, 43, 95.5, 43.1, 95.9).spots()),
                new Border("hami south", Follows.GRADUAL, 60, new Line(42.7, 88, 42.4, 88.6, 42.2, 89.6, 42.2, 91,
                42, 92.5, 42, 94, 42.4, 95.4, 42.75, 96.4).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("kuruktag west", Follows.GRADUAL, 40, new Line(42.7, 88, 42.1, 87.8, 41.85, 87.2,
                41.75, 86.6, 41.8, 86.2).spots()),
                new Border("tarim north", Follows.FOOT, 0, new Line(39.55, 75.1, 39.85, 75.9, 40, 76.8, 40.1, 77.9,
                40.3, 78.6, 40.7, 79.4, 41.2, 79.9, 41.5, 80.3, 41.75, 81.2, 41.75, 82.2, 41.9, 83, 42, 84,
                41.95, 85.2, 41.8, 86.2).spots()),
                new Border("kuruktag south", Follows.FOOT, 0, new Line(41.8, 86.2, 41.35, 87, 41.1, 88, 40.9, 89,
                40.75, 90, 40.75, 91, 40.75, 92.6).spots()),
                new Border("tarim east", Follows.GRADUAL, 60, new Line(40.75, 92.6, 40.2, 92.7,
                39.15, 92.8).spots()),
                new Border("kunlun foot", Follows.FOOT, 0, new Line(39.55, 75.1, 39.1, 75.7, 38.5, 76.1, 38, 76.6,
                37.4, 77.4, 37.2, 78.2, 36.95, 78.9, 36.7, 79.9, 36.5, 80.8, 36.4, 81.7, 36.45, 82.5, 36.9, 83.3,
                37.1, 84.3, 37.6, 85.5, 38.05, 86.3, 38.3, 87, 38.85, 88.3, 38.9, 89, 38.95, 90, 38.95, 91, 39, 92,
                39.15, 92.8).spots()),
                new Border("qilian foot", Follows.FOOT, 0, new Line(39.15, 92.8, 39.3, 93.6, 39.45, 94.4, 39.6, 95,
                39.9, 95.8, 39.9, 96.6, 39.85, 97.2, 39.65, 98, 39.5, 98.6, 39.1, 99.5, 38.6, 100.2, 38.35, 101.2,
                38.1, 101.9, 37.75, 102.6, 37.4, 103.1).spots()),
                new Border("beishan foot", Follows.FOOT, 0, new Line(40.75, 92.6, 40.85, 93.8, 40.85, 94.8,
                40.85, 95.8, 40.7, 96.7, 40.5, 97.6, 40.3, 98.4, 40.25, 99.2).spots()),
                new Border("hei west", Follows.GRADUAL, 40, new Line(40.25, 99.2, 40.9, 99.6, 41.6, 99.9, 42.3, 100,
                42.7, 100.2).spots()),
                new Border("longshou", Follows.FOOT, 0, new Line(40.25, 99.2, 39.65, 99.6, 39.45, 100.1,
                39.2, 100.6, 38.95, 101, 38.7, 101.6, 38.55, 102.2).spots()),
                new Border("tengger west", Follows.GRADUAL, 30, new Line(38.55, 102.2, 38.9, 103.3, 38.5, 103.5,
                37.9, 103.3, 37.4, 103.1).spots()));
    }
}
