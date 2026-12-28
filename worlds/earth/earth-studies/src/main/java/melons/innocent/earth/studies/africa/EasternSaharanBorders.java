package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the eastern Sahara is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record EasternSaharanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("middle of the sahara", Follows.EDGE, 0, new Line(33.95, 10.3, 33.4, 9.3, 32, 9, 30, 9.5,
                28.6, 9.8, 27.5, 9.9, 26, 10, 24, 11.2, 22.5, 13.5, 21, 14.5, 18, 14.5, 15.3, 14.5).spots()),
                new Border("sahel", Follows.EDGE, 0, new Line(15.3, 14.5, 15.5, 17, 16, 20, 16, 22, 16, 23,
                15.8, 26, 15.5, 29, 15.8, 32.5, 16.2, 34.5, 17, 36.5, 18, 38.6).spots()),
                new Border("sinai east", Follows.EDGE, 0, new Line(31.3, 34.2, 30.4, 34.5, 29.45, 34.9,
                29.2, 34.9).spots()),
                new Border("nafusa", Follows.FOOT, 0, new Line(32.8, 14.4, 32.3, 13.2, 31.95, 12, 32, 11,
                32.4, 10.3, 33.4, 9.3).spots()),
                new Border("hamra south", Follows.GRADUAL, 60, new Line(28.6, 9.8, 28.6, 11, 28.3, 12.5, 28.5, 14,
                29.2, 15, 30.3, 15.5, 31.8, 15.8).spots()),
                new Border("fezzan east", Follows.GRADUAL, 60, new Line(28.5, 14, 27.5, 15.8, 26, 16.3, 24.5, 16.2,
                23.3, 16.5).spots()),
                new Border("tibesti west", Follows.FOOT, 0, new Line(22.9, 15.2, 21.5, 15.5, 20.2, 15.6, 19.2, 16.5,
                19, 18).spots()),
                new Border("tibesti east", Follows.FOOT, 0, new Line(22.9, 15.2, 23.3, 16.5, 23.5, 18.3, 22.6, 19.7,
                21, 19.9, 19.8, 19.3, 19, 18).spots()),
                new Border("tibesti and fezzan", Follows.GRADUAL, 60, new Line(22.5, 13.5, 22.9, 15.2).spots()),
                new Border("sirte east", Follows.GRADUAL, 60, new Line(30.6, 19.5, 29, 20, 27.5, 19.8, 26, 19.3,
                25, 18, 24.5, 16.2).spots()),
                new Border("marmarica south", Follows.GRADUAL, 60, new Line(30.6, 19.5, 30.8, 21.3, 31, 22.6,
                30.6, 24.2, 30, 25.6, 30.4, 27, 30.7, 28.5, 31.3, 29.4).spots()),
                new Border("sand sea east", Follows.GRADUAL, 60, new Line(30, 25.6, 29.4, 25.1, 28.8, 25.8,
                27.5, 27.2, 26, 26.8, 25, 26.4).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("gilf north", Follows.GRADUAL, 60, new Line(22.6, 19.7, 23, 21.5, 23.7, 23.2, 24.4, 25,
                25, 26.4).spots()),
                new Border("nubian sandstone", Follows.GRADUAL, 60, new Line(25, 26.4, 24.8, 28, 24.4, 30, 24, 31.5,
                24, 32.8).spots()),
                new Border("nile west", Follows.FOOT, 0, new Line(31.3, 29.4, 30.6, 30.2, 30, 31, 29.2, 30.7,
                28, 30.4, 27.2, 30.8, 26.3, 31.5, 25.8, 32.3, 25, 32.4, 24, 32.8).spots()),
                new Border("nile east", Follows.FOOT, 0, new Line(31.5, 32.6, 30.5, 32.1, 29.9, 31.5, 29, 31.45,
                28, 31.1, 27.2, 31.5, 26.4, 32.2, 26.1, 33, 25, 33.1, 24, 32.8).spots()),
                new Border("suez", Follows.GRADUAL, 30, new Line(31.5, 32.6, 30, 32.6, 29.3, 32.7).spots()),
                new Border("red sea hills west", Follows.GRADUAL, 60, new Line(24, 32.8, 22.5, 33.5, 21, 34,
                19.5, 35, 18, 36, 17, 36.5).spots()),
                new Border("nile of nubia", Follows.RIVER, 0, new Line(24, 32.8, 22, 31.4, 20.5, 30.3, 19.5, 30.4,
                18, 30.9, 18.3, 32, 19.5, 33.3, 18, 33.9, 17, 33.7, 15.8, 32.5).spots()),
                new Border("erdi", Follows.GRADUAL, 60, new Line(21, 19.9, 21, 22, 19.5, 23.8, 17.8, 24.4,
                16, 23).spots()),
                new Border("ennedi west", Follows.FOOT, 0, new Line(21, 19.9, 19.5, 20.3, 18, 20.6, 17, 21.2,
                16, 22).spots()));
    }
}
