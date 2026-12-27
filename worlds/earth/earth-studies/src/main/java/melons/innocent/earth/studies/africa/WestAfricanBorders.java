package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines West Africa is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record WestAfricanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("sahel", Follows.EDGE, 0, new Line(16, -16.9, 16.6, -14, 16.3, -11, 16, -8, 16.5, -5,
                17, -3, 16.8, 0, 16.8, 3, 16.5, 6, 16, 9, 15.5, 12, 15.3, 14.5).spots()),
                new Border("cameroon", Follows.EDGE, 0, new Line(4.4, 8.5, 5.5, 8.8, 6.5, 9.6, 7, 11, 8, 12.3,
                9.2, 13, 10.5, 13.5, 11.5, 14.3, 12.8, 14.5, 15.3, 14.5).spots()),
                new Border("senegambia east", Follows.GRADUAL, 60, new Line(16.3, -11, 14.5, -12, 13.3, -12.6,
                12.5, -13.8, 11.8, -14.8, 11, -15.6).spots()),
                new Border("fouta west", Follows.FOOT, 0, new Line(12.5, -13.8, 11.3, -13.8, 10.5, -13.3,
                9.9, -12.6, 9.3, -12, 8.7, -11.5).spots()),
                new Border("fouta east", Follows.FOOT, 0, new Line(12.5, -13.8, 12.7, -12.5, 12.6, -11.3,
                11.5, -10.9, 10.5, -10.8, 9.5, -11, 8.7, -11.5).spots()),
                new Border("guinea highlands west", Follows.FOOT, 0, new Line(8.7, -11.5, 8, -10.8, 7.2, -9.8,
                6.3, -8.8, 5.8, -7.6, 5, -6.8, 4.3, -6.6).spots()),
                new Border("guinea highlands north", Follows.GRADUAL, 60, new Line(9.5, -11, 9.2, -9.6, 8.6, -8.3,
                8, -7.3, 7, -7, 5.8, -7.6).spots()),
                new Border("manding east", Follows.GRADUAL, 60, new Line(16, -8, 14.5, -7.2, 13.3, -5.8, 12, -5.3,
                10.8, -6, 9.7, -6.5, 8, -7.3).spots()),
                new Border("bandiagara", Follows.FOOT, 0, new Line(17, -3, 16, -3.2, 15.2, -3, 14.5, -3.5, 13.8, -4,
                13.3, -5.8).spots()),
                new Border("mossi north", Follows.GRADUAL, 60, new Line(13.3, -5.8, 13.4, -4.2, 14, -2.5,
                14.2, -0.5, 13.8, 0.8, 13.5, 2.1).spots()),
                new Border("niger", Follows.RIVER, 0, new Line(16.8, 0, 15.5, 0.7, 14.3, 1.2, 13.5, 2.1, 12.6, 2.6,
                11.9, 3.4).spots()),
                new Border("sokoto south", Follows.GRADUAL, 60, new Line(11.9, 3.4, 12, 5, 12.6, 6.5, 13.2, 7.8,
                13.3, 9.2).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("damagaram", Follows.GRADUAL, 60, new Line(16, 9, 14.8, 9.4, 13.3, 9.2).spots()),
                new Border("chad south", Follows.GRADUAL, 60, new Line(13.3, 9.2, 12, 10.3, 11.3, 11.6, 11, 13,
                10.5, 13.5).spots()),
                new Border("benue north", Follows.FOOT, 0, new Line(9.2, 13, 9.8, 11.8, 9.6, 10.8, 9, 9.9, 8.7, 9,
                8.8, 7.8, 9.2, 6.5, 9.8, 5.2, 10.6, 4.4, 11.9, 3.4).spots()),
                new Border("jos west", Follows.FOOT, 0, new Line(10.6, 9, 9.9, 8.5, 9.2, 8.6, 9, 9.9).spots()),
                new Border("jos east", Follows.FOOT, 0, new Line(10.6, 9, 10.2, 9.5, 9.6, 9.6, 9, 9.9).spots()),
                new Border("yoruba east", Follows.GRADUAL, 60, new Line(9.8, 5.2, 8.5, 5.9, 7.5, 6.4,
                6, 6.2).spots()),
                new Border("niger delta north", Follows.GRADUAL, 40, new Line(6.2, 4.4, 6, 5.4, 6, 6.2, 5.4, 7.4,
                5, 8.1, 4.4, 8.5).spots()),
                new Border("lagoons north", Follows.GRADUAL, 40, new Line(5.6, 0.3, 6.6, 1, 6.9, 2, 6.8, 3.3,
                6.5, 4, 6.2, 4.4).spots()),
                new Border("atakora east", Follows.FOOT, 0, new Line(11.9, 3.4, 11.3, 2.7, 10.6, 2, 9.5, 1.7,
                8.3, 1.4, 7.4, 1.1, 6.6, 1).spots()),
                new Border("atakora west", Follows.FOOT, 0, new Line(11.9, 3.4, 11.7, 2.4, 11.3, 1.7, 10.5, 1,
                9.5, 0.6, 8.5, 0.4, 7.5, 0.2, 6.6, 0.1, 5.4, -0.3).spots()),
                new Border("volta rim", Follows.GRADUAL, 60, new Line(11.3, 1.7, 11, 0, 10.5, -1, 9.8, -1.6,
                8.7, -2, 7.9, -1.9, 7.2, -1, 6.6, 0.1).spots()),
                new Border("forest north", Follows.GRADUAL, 60, new Line(7.9, -1.9, 7.7, -3.5, 7.8, -5.3,
                8, -7.3).spots()));
    }
}
