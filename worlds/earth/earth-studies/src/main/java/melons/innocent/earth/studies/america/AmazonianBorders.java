package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the basin of the Amazon is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record AmazonianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("andes north", Follows.EDGE, 0, new Line(3, -74.3, 2, -75.1, 1.2, -76.4, 0.2, -77.1,
                -1, -77.8, -2, -78, -3, -78.1).spots()),
                new Border("andes middle", Follows.EDGE, 0, new Line(-3, -78.1, -4.3, -77.7, -5.6, -77, -7, -76.3,
                -8.5, -75.5, -10, -75.1, -11.2, -74.2, -12.4, -72.8, -13.2, -70.8, -14.3, -68.3, -15.8, -66.9,
                -16.8, -65.6, -17.4, -64.5, -17.9, -63.5).spots()),
                new Border("guianas", Follows.EDGE, 0, new Line(2, -68.5, 1.2, -67.3, 0.8, -65.5, 0.8, -63.8,
                0.2, -62.5, 0, -60.5, 0.1, -58, 0.3, -55.5, 0.3, -53.5, 1.2, -51.5, 2.2, -50.6, 2.6, -50.2).spots()),
                new Border("llanos", Follows.EDGE, 0, new Line(3, -74.3, 3.2, -72.5, 3.3, -70, 3, -68,
                2, -68.5).spots()),
                new Border("old rock of brazil", Follows.EDGE, 0, new Line(-17.9, -63.5, -16.5, -62.3, -15.3, -60.3,
                -14.3, -60, -13, -60.6, -12, -62.6, -10.8, -64.3, -9.3, -64.6, -8.5, -62.8, -7.5, -60.5,
                -6.3, -58.3, -5, -56.8, -4, -54.8, -3.3, -52.3, -3.2, -49.8, -2.2, -48.6, -1.2, -46.8,
                -0.6, -46.3).spots()),
                new Border("foothills east", Follows.GRADUAL, 60, new Line(2, -75.1, 1.2, -74.3, 0, -75.5,
                -1.5, -76, -3, -76.2, -4.3, -76.3).spots()),
                new Border("acre north", Follows.GRADUAL, 80, new Line(-4.3, -76.3, -5, -74.5, -5.5, -72.5, -6, -70,
                -7, -67.5, -8.2, -65.8, -9.3, -64.6).spots()),
                new Border("maranon", Follows.GRADUAL, 60, new Line(-3.7, -72.5, -4.2, -74.5, -4.3, -76.3,
                -4.3, -77.7).spots()),
                new Border("trombetas", Follows.GRADUAL, 60, new Line(0.1, -58, -1.9, -57).spots()),
                new Border("madeira", Follows.GRADUAL, 60, new Line(-3.6, -59.5, -5, -58.8, -6.3, -58.3).spots()),
                new Border("estuary", Follows.GRADUAL, 40, new Line(0.3, -51.3, -1.8, -51).spots()),
                new Border("acre south", Follows.GRADUAL, 60, new Line(-12.4, -72.8, -12, -71, -11.3, -69,
                -10.7, -67, -10.8, -64.3).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("flood plain north", Follows.GRADUAL, 40, new Line(-3.7, -72.5, -3, -70, -2.4, -67,
                -2.9, -64.5, -3, -62, -2.6, -59.5, -1.9, -57, -1.6, -54.5, -1, -52.5, 0.3, -51.3,
                1.2, -51.5).spots()),
                new Border("flood plain south", Follows.GRADUAL, 40, new Line(-3.7, -72.5, -4.6, -70, -3.5, -67,
                -4.1, -64.5, -4, -62, -3.6, -59.5, -2.9, -57, -2.7, -54.5, -2.2, -52.5, -1.8, -51,
                -2.2, -48.6).spots()));
    }
}
