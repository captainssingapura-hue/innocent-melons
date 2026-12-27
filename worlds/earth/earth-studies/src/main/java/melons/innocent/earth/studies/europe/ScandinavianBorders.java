package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines Scandinavia, Denmark and Iceland is divided by: drawn from general knowledge, good to some 20 to 60
 * km.
 */
record ScandinavianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("jutland", Follows.EDGE, 0, new Line(54.3, 8.6, 54.3, 9.7, 54.4, 10.3,
                54.65, 10.6).spots()),
                new Border("iceland west", Follows.GRADUAL, 40, new Line(64, -22.9, 64.4, -21.4, 65, -19.8,
                65.5, -17.8, 66.3, -17.5).spots()),
                new Border("iceland east", Follows.GRADUAL, 40, new Line(66.4, -15, 65.5, -15.6, 64.7, -15.9,
                64.2, -15.8).spots()),
                new Border("fjords inner", Follows.GRADUAL, 40, new Line(58, 7.3, 58.22, 7.18, 58.9, 6.8, 59.8, 6.9,
                60.6, 7.2, 61.1, 7.7, 61.6, 7.4, 62, 7.7, 62.5, 8.7, 62.9, 9.1, 63.2, 8.6).spots()),
                new Border("fells east", Follows.GRADUAL, 40, new Line(58.22, 7.18, 59, 8.3, 59.9, 8.7, 60.7, 9,
                61.3, 9.8, 62, 10.2, 62.6, 10.6).spots()),
                new Border("dovre", Follows.GRADUAL, 40, new Line(62.5, 8.7, 62.7, 9.6, 62.6, 10.6).spots()),
                new Border("tronder", Follows.GRADUAL, 40, new Line(62.6, 10.6, 63.2, 11.9, 64, 12.6, 64.6, 12.6,
                64.7, 11.3).spots()),
                new Border("dala west", Follows.GRADUAL, 60, new Line(61.5, 12.2, 60.5, 12.6, 59.6, 12.2,
                58.9, 11.2).spots()),
                new Border("roros", Follows.GRADUAL, 40, new Line(62.6, 10.6, 62.1, 11.6, 61.5, 12.2).spots()),
                new Border("scandes foot", Follows.FOOT, 0, new Line(61.5, 12.2, 62.3, 13.2, 63.2, 13.7, 64, 14.7,
                64.9, 15.8, 65.6, 17, 66.5, 18.2, 67.3, 19.6, 68, 20.7, 68.5, 21).spots()),
                new Border("nordland inner", Follows.GRADUAL, 40, new Line(64.6, 12.6, 65.5, 13.4, 66.3, 14.3,
                67, 15.4, 67.8, 16.6, 68.3, 18, 68.9, 19.5, 69.4, 20.8, 69.8, 23, 70.2, 25.5, 70.4, 27.5, 70.1, 29,
                69.8, 30.5).spots()),
                new Border("lapland south", Follows.GRADUAL, 80, new Line(68.9, 19.5, 68.5, 21, 68, 22.8,
                67.5, 24).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("torne", Follows.GRADUAL, 40, new Line(66.3, 23.3, 67.2, 23.6, 67.5, 24).spots()),
                new Border("tornio", Follows.GRADUAL, 20, new Line(66.3, 23.3, 65.6, 24.1).spots()),
                new Border("norrland coast", Follows.GRADUAL, 60, new Line(60.6, 16.5, 61.5, 16.6, 62.4, 16.7,
                63.3, 18.1, 64.2, 19.7, 65, 20.7, 65.8, 21.8, 66.3, 23.3).spots()),
                new Border("dalarna south", Follows.GRADUAL, 60, new Line(60.6, 16.5, 60.5, 15, 60.5, 12.6).spots()),
                new Border("uppland", Follows.GRADUAL, 40, new Line(60.6, 16.5, 60.7, 17.4).spots()),
                new Border("smaland north", Follows.GRADUAL, 40, new Line(57.8, 11.6, 58, 12.6, 58.2, 13.6,
                58, 14.4, 58.3, 15.5, 58.2, 16.9).spots()),
                new Border("skane north", Follows.GRADUAL, 40, new Line(56.6, 12.8, 56.4, 13.6, 56.25, 14.5,
                56, 14.8).spots()),
                new Border("jutland ice", Follows.GRADUAL, 20, new Line(57.1, 8.4, 56.6, 8.9, 56.4, 9.4, 55.5, 9.3,
                54.9, 9.4, 54.3, 9.7).spots()));
    }
}
