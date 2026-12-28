package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the plains east of the Andes is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record ChacoToPatagoniaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("east", Follows.EDGE, 0, new Line(-17.9, -63.5, -18.7, -61.3, -19.3, -59.3, -20.3, -58.2,
                -22.2, -57.8, -23.8, -57.2, -25.3, -57.3, -26.9, -58.2, -28.5, -59, -30.5, -59.7, -32, -60.7,
                -33.5, -59.5, -34.3, -58.4, -35.5, -56, -36.5, -54.5).spots()),
                new Border("andes north", Follows.EDGE, 0, new Line(-17.9, -63.5, -19.3, -63.4, -21, -63.3,
                -22.5, -63.6, -23.8, -64, -25, -64.6, -26.2, -65.1, -27.2, -65.3).spots()),
                new Border("andes south", Follows.EDGE, 0, new Line(-27.2, -65.3, -26.9, -66.3, -27.4, -67.3,
                -28.5, -68, -29.8, -68.3, -31.5, -68.6, -33, -69, -34.5, -69.3, -36, -69.7, -37.5, -70.3,
                -39, -70.8, -41, -71.1, -43, -71.2, -45, -71.5, -47, -71.8, -49, -72.5, -50.5, -72.6, -51.8, -72.5,
                -52.6, -71.8, -53.3, -70.8, -54, -69, -54.5, -67.5, -54.7, -66.3, -54.8, -64.8).spots()),
                new Border("wet chaco", Follows.GRADUAL, 80, new Line(-20.3, -58.2, -22.5, -59, -25, -60,
                -27.5, -60.5, -29.5, -60.9, -31, -61, -32, -60.7).spots()),
                new Border("pampean ranges east", Follows.FOOT, 0, new Line(-27.2, -65.3, -28.2, -65, -29.5, -64.3,
                -31, -64.2, -32.5, -64.6, -33.5, -65.3, -33.6, -66.5, -33.1, -68, -33, -69).spots()),
                new Border("chaco south", Follows.GRADUAL, 80, new Line(-29.5, -64.3, -30, -62.8, -31, -61).spots()),
                new Border("pampa west", Follows.GRADUAL, 80, new Line(-33.5, -65.3, -35, -65.5, -36.5, -65.3,
                -38.1, -64.3, -39, -62.6, -39.3, -61.7).spots()),
                new Border("southern ranges north", Follows.FOOT, 0, new Line(-38.1, -62.8, -37.6, -62, -37, -60.5,
                -36.9, -59.2, -37.3, -58.4, -37.9, -57.8, -38, -57.3).spots()),
                new Border("southern ranges south", Follows.FOOT, 0, new Line(-38.1, -62.8, -38.5, -61.5,
                -38.3, -60, -38.1, -58.6, -38.5, -57.8).spots()),
                new Border("colorado river", Follows.GRADUAL, 60, new Line(-36, -69.7, -37, -68.5, -38, -67.5,
                -39, -66, -39.6, -64.8, -40.2, -63, -40.8, -61.9).spots()),
                new Border("massif north", Follows.FOOT, 0, new Line(-41, -71.1, -40.3, -70, -39.8, -68.6, -40, -67,
                -40.6, -66, -40.8, -65.2, -41.1, -64.7).spots()),
                new Border("massif south", Follows.FOOT, 0, new Line(-43, -71.2, -42.8, -69.5, -42.8, -68,
                -42.6, -66.5, -42.2, -65.4, -41.9, -64.8).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("deseado north", Follows.FOOT, 0, new Line(-47, -71.8, -46.9, -70.5, -46.8, -69,
                -47, -67.5, -47.1, -66.6, -47.3, -65.5).spots()),
                new Border("deseado south", Follows.FOOT, 0, new Line(-47, -71.8, -47.9, -70.8, -48.6, -69.5,
                -49, -68.3, -49.4, -67.3).spots()));
    }
}
