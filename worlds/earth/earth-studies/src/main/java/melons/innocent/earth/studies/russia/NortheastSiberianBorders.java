package melons.innocent.earth.studies.russia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines northeastern Siberia is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record NortheastSiberianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("verkhoyansk", Follows.EDGE, 0, new Line(71.7, 129.8, 71.3, 127.8, 70, 126.5, 69, 125.3,
                68, 124.5, 67, 124.7, 66, 126, 65, 128, 64.2, 129.8, 63.2, 132, 62.6, 134.6, 61.5, 136.2,
                60.3, 136.6, 59.3, 136.2).spots()),
                new Border("okhotsk", Follows.EDGE, 0, new Line(59.3, 136.2, 60, 138.5, 60.2, 141,
                59.3, 143.2).spots()),
                new Border("verkhoyansk east", Follows.GRADUAL, 60, new Line(72.4, 133, 71.1, 132.5, 70, 130.8,
                68.8, 129, 67.5, 128.3, 66.3, 129.5, 65.3, 131.5, 64.3, 134, 63.3, 136.8, 62.5, 139).spots()),
                new Border("suntar west", Follows.GRADUAL, 40, new Line(62.6, 134.6, 62.9, 135.7,
                63.3, 136.8).spots()),
                new Border("suntar north", Follows.GRADUAL, 40, new Line(62.5, 139, 62.8, 142, 62.6, 145,
                62.6, 148).spots()),
                new Border("suntar east", Follows.GRADUAL, 40, new Line(62.6, 145, 61, 145.5, 59, 146).spots()),
                new Border("chersky west", Follows.FOOT, 0, new Line(69.8, 136, 69, 136.2, 68, 137.5, 67, 139.5,
                65.8, 141.5, 64.8, 143.5, 63.6, 145.5, 62.6, 148).spots()),
                new Border("low plains south", Follows.FOOT, 0, new Line(71.1, 132.5, 70.3, 134, 69.8, 136,
                69.7, 139, 69, 142, 68.4, 144.5, 67.3, 146, 66.5, 148.5, 65.7, 151, 64.9, 152.5).spots()),
                new Border("chersky end", Follows.GRADUAL, 40, new Line(62.6, 148, 63.6, 150.5,
                64.9, 152.5).spots()),
                new Border("kolyma east", Follows.GRADUAL, 60, new Line(64.9, 152.5, 64.5, 155, 64, 157.5,
                63.3, 159.8, 62.4, 159.9, 61.8, 159.6, 61, 159.2).spots()),
                new Border("alazeya", Follows.GRADUAL, 60, new Line(71.3, 152, 69.8, 151, 68.5, 148.8,
                67.3, 146).spots()),
                new Border("kolyma", Follows.FOOT, 0, new Line(69.8, 161.5, 68.7, 161.3, 68, 160.5, 67.2, 158.7,
                66.5, 157, 65.7, 154.5, 64.9, 152.5).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("anadyr west", Follows.GRADUAL, 60, new Line(68, 160.5, 67.3, 163, 66.3, 165.5, 65, 167,
                63.9, 166, 62.9, 164.8, 61.5, 163).spots()),
                new Border("anadyr north", Follows.GRADUAL, 60, new Line(66.3, 165.5, 66.4, 169, 66.3, 173,
                66.3, 177, 66.5, 180, 65.8, 181).spots()),
                new Border("koryak north", Follows.GRADUAL, 60, new Line(62.9, 164.8, 62.7, 167, 63, 170, 62.9, 174,
                62.6, 177.5, 62.4, 180).spots()),
                new Border("neck", Follows.GRADUAL, 40, new Line(60.6, 160, 60.3, 163, 60.2, 167).spots()),
                new Border("middle range west", Follows.FOOT, 0, new Line(60.3, 163, 58.6, 160, 57, 158.4,
                55.5, 156.9, 54, 156.6, 52.6, 156.8, 52.4, 155.5).spots()),
                new Border("middle range east", Follows.FOOT, 0, new Line(58.9, 163.5, 58.2, 161.4, 57, 160.3,
                56, 159, 54.8, 158, 53.7, 157.4, 52.6, 156.8).spots()));
    }
}
