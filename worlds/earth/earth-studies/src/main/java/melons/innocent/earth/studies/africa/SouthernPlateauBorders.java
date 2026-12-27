package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the lands south of the Cunene and the Limpopo is divided by: drawn from general knowledge, good to
 * some 20 to 60 km.
 */
record SouthernPlateauBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("malawi end", Follows.EDGE, 0, new Line(-17, 35.3, -17.6, 36.3, -18, 37.2).spots()),
                new Border("namib escarpment", Follows.FOOT, 0, new Line(-17.3, 13, -19, 13.5, -21, 14.6, -23, 15.9,
                -24.5, 16.1, -26.5, 16.5, -28.3, 17.1, -29.5, 17.7, -30.2, 18.2).spots()),
                new Border("otavi north", Follows.GRADUAL, 60, new Line(-17.3, 13, -18.6, 14, -19.2, 15.5,
                -19.4, 17, -19.2, 18.8, -18, 20.5).spots()),
                new Border("kalahari west", Follows.GRADUAL, 80, new Line(-19.2, 18.8, -20.8, 18.7, -22.5, 18.9,
                -24.5, 19.2, -26.5, 19.6, -28, 20, -28.6, 20.6).spots()),
                new Border("okavango south", Follows.GRADUAL, 60, new Line(-20.8, 18.7, -20.9, 21, -21.5, 24.5,
                -21.6, 27.1).spots()),
                new Border("orange mouth", Follows.GRADUAL, 40, new Line(-28.3, 17.1, -28.6, 15.9).spots()),
                new Border("orange", Follows.GRADUAL, 60, new Line(-28.6, 20.6, -28.8, 19, -28.3, 17.1).spots()),
                new Border("bushveld north", Follows.GRADUAL, 60, new Line(-23, 26.3, -23.4, 28, -23, 30, -24, 30.6,
                -25.3, 30.7).spots()),
                new Border("magaliesberg", Follows.GRADUAL, 40, new Line(-24.5, 25.7, -25.7, 26.5, -25.9, 28,
                -25.7, 29.5, -25.3, 30.7).spots()),
                new Border("lowveld south", Follows.GRADUAL, 60, new Line(-25.3, 30.7, -26.6, 31.1, -27.6, 31.5,
                -28.9, 32.2).spots()),
                new Border("escarpment of natal", Follows.FOOT, 0, new Line(-25.3, 30.7, -27, 30.2, -28, 29.5,
                -28.7, 28.7).spots()),
                new Border("lesotho west", Follows.FOOT, 0, new Line(-28.7, 28.7, -29.4, 27.9, -30.3, 27.7,
                -30.9, 27.4).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("drakensberg", Follows.FOOT, 0, new Line(-28.7, 28.7, -29, 29.4, -29.9, 29.2,
                -30.5, 28.5, -30.9, 27.4).spots()),
                new Border("highveld west", Follows.GRADUAL, 80, new Line(-26, 24.6, -27.5, 25, -29, 24.7,
                -30.2, 25, -31.5, 26).spots()),
                new Border("escarpment of the karoo", Follows.FOOT, 0, new Line(-30.9, 27.4, -31.5, 26, -32.1, 24.5,
                -32.3, 23, -32, 21.5, -31.8, 20.3, -31.2, 19.2, -30.2, 18.2).spots()),
                new Border("transkei", Follows.GRADUAL, 60, new Line(-30.9, 27.4, -32.2, 27.5, -33.6, 27.9).spots()),
                new Border("cape ranges north", Follows.FOOT, 0, new Line(-33.6, 27.9, -33.2, 26, -33.1, 24,
                -33.1, 22, -33.1, 20.7, -32.3, 19.6, -31.2, 19.2).spots()),
                new Border("olifants", Follows.GRADUAL, 40, new Line(-31.2, 19.2, -31.7, 17.8).spots()));
    }
}
