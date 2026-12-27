package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The lines Korea is divided by: drawn from general knowledge, good to some 20 to 40 km. */
record KoreaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("paektu south", Follows.LAVAS, 0, new Line(41.42, 128.2, 41.3, 128.4, 41.35, 128.6,
                41.6, 128.75, 42.05, 128.9).spots()),
                new Border("rangnim", Follows.GRADUAL, 40, new Line(41.12, 126.2, 40.95, 126.7, 40.6, 127,
                40.2, 127.1, 39.95, 127.05).spots()),
                new Border("pujon foot", Follows.FOOT, 0, new Line(39.95, 127.05, 40.1, 127.35, 40.15, 127.7,
                40.38, 128.1, 40.55, 128.5, 40.65, 128.8, 40.65, 129, 40.5, 129.12).spots()),
                new Border("hamgyong inner", Follows.GRADUAL, 40, new Line(40.38, 128.1, 40.6, 128.35, 40.9, 128.6,
                41.2, 128.85, 41.6, 128.97, 42, 129.25, 42.45, 129.6).spots()),
                new Border("hamgyong east", Follows.FOOT, 0, new Line(40.55, 129.2, 40.72, 129.12, 40.95, 129.2,
                41.2, 129.3, 41.55, 129.45, 41.8, 129.6, 42.1, 129.6, 42.45, 129.6).spots()),
                new Border("pyongan foot", Follows.FOOT, 0, new Line(40.5, 125, 40.25, 124.7, 40.02, 124.85,
                39.95, 125.15, 39.85, 125.5, 39.92, 125.85, 39.8, 126.1).spots()),
                new Border("chongchon", Follows.RIVER, 0, new Line(39.8, 126.1, 39.95, 126.2, 40.17, 126.28,
                40.4, 126.55).spots()),
                new Border("chongchon head", Follows.GRADUAL, 20, new Line(40.4, 126.55, 40.6, 127).spots()),
                new Border("western foot", Follows.FOOT, 0, new Line(39.8, 126.1, 39.6, 126.1, 39.2, 126.2,
                38.9, 126.2, 38.65, 126.15, 38.4, 126.3, 38.15, 126.55, 38.15, 126.97).spots()),
                new Border("yonghung foot", Follows.FOOT, 0, new Line(39.95, 127.05, 39.6, 126.95, 39.3, 127.05,
                39.1, 127.2, 38.98, 127.38).spots()),
                new Border("rift mouth", Follows.GRADUAL, 10, new Line(38.98, 127.38, 38.95, 127.55).spots()),
                new Border("anbyon foot", Follows.FOOT, 0, new Line(38.95, 127.55, 39.02, 127.75,
                39.25, 127.95).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("rift west", Follows.GRADUAL, 10, new Line(38.98, 127.38, 38.65, 127.2, 38.4, 127.1,
                38.15, 126.97, 38.02, 126.92, 37.85, 126.95, 37.72, 127.03).spots()),
                new Border("rift east", Follows.GRADUAL, 10, new Line(38.95, 127.55, 38.65, 127.5, 38.35, 127.42,
                38.15, 127.33, 37.95, 127.2, 37.72, 127.03).spots()),
                new Border("imjin", Follows.RIVER, 0, new Line(38.02, 126.92, 37.86, 126.77, 37.78, 126.67,
                37.8, 126.45, 37.72, 126.15).spots()),
                new Border("taebaek west", Follows.FOOT, 0, new Line(37.95, 127.2, 37.75, 127.35, 37.5, 127.55,
                37.3, 127.8, 37.15, 127.9, 37.05, 128.05).spots()),
                new Border("charyeong", Follows.GRADUAL, 40, new Line(37.15, 127.9, 37, 127.5, 36.92, 127.2,
                36.93, 126.9, 37.05, 126.6).spots()),
                new Border("taebaek south", Follows.GRADUAL, 30, new Line(37.05, 128.05, 37.1, 128.45,
                37.05, 128.85).spots()),
                new Border("sobaek west", Follows.FOOT, 0, new Line(37.05, 128.05, 36.85, 127.98, 36.55, 127.7,
                36.3, 127.65, 36.05, 127.45, 35.85, 127.3, 35.6, 127.2, 35.4, 127.05, 35.2, 127.05, 35.05, 127.1,
                34.85, 127.15).spots()),
                new Border("sobaek east", Follows.FOOT, 0, new Line(37.05, 128.85, 36.92, 128.6, 36.72, 128.3,
                36.5, 127.98, 36.15, 128, 35.75, 127.8, 35.5, 127.72, 35.35, 127.85, 35.15, 127.8,
                35.05, 127.78).spots()),
                new Border("geum", Follows.GRADUAL, 30, new Line(36.02, 126.5, 36.07, 126.85, 36.12, 127.05,
                36.05, 127.45).spots()),
                new Border("south coast", Follows.GRADUAL, 20, new Line(34.85, 126.1, 34.8, 126.55, 34.75, 126.8,
                34.85, 127.15, 34.98, 127.4, 35.05, 127.78, 35.05, 128, 35.12, 128.4, 35.18, 128.7, 35.15, 128.9,
                35.22, 129.1, 35.25, 129.35).spots()),
                new Border("taebaek east", Follows.GRADUAL, 40, new Line(37.05, 128.85, 36.95, 129, 36.7, 129.05,
                36.4, 129.15, 36.2, 129.2, 36.15, 129.55).spots()));
    }
}
