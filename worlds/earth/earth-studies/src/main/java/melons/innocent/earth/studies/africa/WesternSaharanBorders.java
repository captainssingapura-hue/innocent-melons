package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the western Sahara and the Canary Islands is divided by: drawn from general knowledge, good to some 20
 * to 60 km.
 */
record WesternSaharanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("middle of the sahara, south", Follows.EDGE, 0, new Line(33.4, 9.3, 32, 9, 30, 9.5,
                28.6, 9.8, 27.5, 9.9, 26, 10, 24, 11.2, 22.5, 13.5, 21, 14.5, 18, 14.5, 15.3, 14.5).spots()),
                new Border("sahel", Follows.EDGE, 0, new Line(16, -16.9, 16.6, -14, 16.3, -11, 16, -8, 16.5, -5,
                17, -3, 16.8, 0, 16.8, 3, 16.5, 6, 16, 9, 15.5, 12, 15.3, 14.5).spots()),
                new Border("great western erg south", Follows.GRADUAL, 60, new Line(31.4, -4.2, 30.5, -2.6,
                29.5, -1.2, 29.3, 0.5, 29.8, 2, 30, 3.5, 29.5, 5, 28.5, 6, 27.8, 7.5, 27.5, 9.9).spots()),
                new Border("mzab east", Follows.GRADUAL, 60, new Line(34.5, 4.6, 33, 4.2, 31.5, 4.2,
                30, 3.5).spots()),
                new Border("tidikelt", Follows.GRADUAL, 60, new Line(29.5, -1.2, 28, -0.5, 27, 0.3, 26.9, 2, 27, 4,
                27.2, 6, 27.8, 7.5).spots()),
                new Border("eglab north", Follows.GRADUAL, 60, new Line(27.8, -13.6, 27.4, -11, 27.3, -8.5,
                27.3, -6, 27.8, -4, 28.5, -2.3, 29.5, -1.2).spots()),
                new Border("eglab south", Follows.GRADUAL, 60, new Line(21, -17.4, 21.7, -14.5, 22, -12.5,
                22.8, -10, 23.6, -7.5, 24.5, -5, 25.6, -3.2, 27, -2.2, 28.5, -2.3).spots()),
                new Border("djouf west", Follows.GRADUAL, 60, new Line(22.8, -10, 21.3, -9.5, 19.5, -8.8, 18, -8,
                16, -8).spots()),
                new Border("mauritania coast", Follows.GRADUAL, 60, new Line(21.7, -14.5, 20, -14, 18, -13.4,
                16.6, -14).spots()),
                new Border("tanezrouft west", Follows.GRADUAL, 60, new Line(25.6, -3.2, 24, -2.5, 22, -2, 20, -1.5,
                18.5, -1, 16.8, 0).spots()),
                new Border("ahaggar west", Follows.FOOT, 0, new Line(26.9, 2, 25.5, 2.8, 24, 3.5, 22.5, 3.4,
                21.5, 2.6, 20.8, 2).spots()),
                new Border("tassili south", Follows.FOOT, 0, new Line(26.9, 2, 26.2, 3.5, 25.6, 5.5, 25, 7.5,
                24.3, 9.5, 24, 11.2).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("ahaggar south", Follows.GRADUAL, 60, new Line(20.8, 2, 20.5, 4, 20.2, 6, 20.3, 7.6,
                21, 9.5, 21.6, 11.5, 22.5, 13.5).spots()),
                new Border("ifoghas north", Follows.GRADUAL, 40, new Line(20, -1.5, 20.9, 0.5, 20.8, 2).spots()),
                new Border("azawagh west", Follows.GRADUAL, 60, new Line(20.8, 2, 19.5, 3, 18, 3, 16.8, 3).spots()),
                new Border("air west", Follows.FOOT, 0, new Line(20.3, 7.6, 19, 7.4, 17.8, 7.6, 17, 7.8,
                16, 9).spots()),
                new Border("air east", Follows.FOOT, 0, new Line(20.3, 7.6, 20, 9.4, 18.5, 9.6, 17, 9.3,
                16, 9).spots()));
    }
}
