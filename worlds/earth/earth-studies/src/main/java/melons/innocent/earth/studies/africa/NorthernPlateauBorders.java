package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the plateaus from Angola to the Zambezi is divided by: drawn from general knowledge, good to some 20
 * to 60 km.
 */
record NorthernPlateauBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("congo south", Follows.EDGE, 0, new Line(-6.1, 12.2, -5.9, 13.5, -5.1, 14.9, -5.3, 16.2,
                -6.3, 17.5, -7, 19, -7.4, 21, -7.6, 23, -7.6, 25, -8, 27, -8.2, 29).spots()),
                new Border("malawi", Follows.EDGE, 0, new Line(-8.2, 29, -8.8, 31.1, -9.3, 32.7, -10.5, 33.2,
                -12, 33, -13.6, 32.9, -15, 34.2, -17, 35.3, -17.6, 36.3, -18, 37.2).spots()),
                new Border("escarpment of angola", Follows.FOOT, 0, new Line(-5.9, 13.5, -7.3, 13.8, -9, 14.3,
                -10.5, 14.5, -12, 14.1, -13.5, 13.4, -15, 12.9, -16.3, 12.7, -17.3, 13).spots()),
                new Border("namib north", Follows.GRADUAL, 40, new Line(-16.3, 12.7, -16.2, 11.5).spots()),
                new Border("bie east", Follows.GRADUAL, 80, new Line(-6.3, 17.5, -8.5, 18.2, -11, 18.4, -13.5, 18.2,
                -15.5, 17, -17, 15.3, -17.3, 13).spots()),
                new Border("sands east", Follows.GRADUAL, 80, new Line(-7.6, 23, -9.5, 23.4, -11.5, 23.5, -13, 24.4,
                -14.8, 25, -16.3, 25.3, -17.8, 25.5).spots()),
                new Border("sands south", Follows.GRADUAL, 80, new Line(-17, 15.3, -17.8, 18, -18, 20.5, -17.9, 23,
                -17.8, 25.5).spots()),
                new Border("zambezi north", Follows.FOOT, 0, new Line(-17.8, 25.5, -17, 26.5, -16.6, 27.5,
                -15.8, 28.6, -15, 29.7, -14.2, 30.5, -12.8, 31.7, -11.3, 32.7, -10.5, 33.2).spots()),
                new Border("zambezi south", Follows.FOOT, 0, new Line(-17.8, 25.5, -17.7, 27.3, -17.3, 28.8,
                -16.6, 30, -16.5, 31.5, -16.8, 33).spots()),
                new Border("tete", Follows.GRADUAL, 60, new Line(-16.8, 33, -16.9, 34.4, -17, 35.3).spots()),
                new Border("eastern highlands", Follows.FOOT, 0, new Line(-16.8, 33, -18, 33.1, -19.3, 33.1,
                -20.6, 32.7, -21.3, 31.5).spots()),
                new Border("zimbabwe south", Follows.GRADUAL, 60, new Line(-21.3, 31.5, -21.3, 30, -21.4, 28.5,
                -21.6, 27.1).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("kalahari east", Follows.GRADUAL, 80, new Line(-17.8, 25.5, -19, 26.4, -20.3, 27.2,
                -21.6, 27.1, -23, 26.3, -24.5, 25.7, -26, 24.6, -27.3, 23.8, -28.2, 22.5, -28.6, 20.6).spots()),
                new Border("lebombo", Follows.FOOT, 0, new Line(-21.3, 31.5, -22.4, 31.4, -24, 31.9, -26, 32,
                -27.5, 32.1, -28.9, 32.2).spots()));
    }
}
