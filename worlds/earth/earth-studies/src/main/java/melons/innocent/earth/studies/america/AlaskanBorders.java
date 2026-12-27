package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Alaska is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record AlaskanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("east of alaska", Follows.EDGE, 0, new Line(70.2, 219, 69.6, 219, 69.3, 219, 68, 219,
                66, 219, 65, 219, 62.5, 219, 60.3, 219, 59.4, 219.8).spots()),
                new Border("coastal plain south", Follows.GRADUAL, 60, new Line(69.6, 219, 69.9, 212, 69.8, 208,
                70, 204, 69.7, 200, 69.3, 196.5).spots()),
                new Border("brooks north", Follows.FOOT, 0, new Line(69.3, 219, 69.2, 215, 68.8, 211, 68.5, 207,
                68.4, 203, 68.4, 199, 68.3, 196, 68.2, 193).spots()),
                new Border("brooks south", Follows.FOOT, 0, new Line(68, 219, 67.9, 216, 67.5, 212, 67.1, 208,
                66.9, 204, 67, 201, 67.3, 198.5, 67.6, 195.5).spots()),
                new Border("flats west", Follows.GRADUAL, 60, new Line(67.5, 212, 66.5, 210.5, 65.6, 209.8).spots()),
                new Border("flats south", Follows.FOOT, 0, new Line(65.6, 209.8, 65.7, 213, 65.8, 216, 65.6, 217.5,
                65, 219).spots()),
                new Border("yukon west", Follows.GRADUAL, 60, new Line(65.6, 209.8, 65, 208.5, 64.3, 207).spots()),
                new Border("tanana north", Follows.FOOT, 0, new Line(62.5, 219, 63.6, 216, 64.5, 213.5, 64.9, 211.5,
                65, 208.5).spots()),
                new Border("alaska range north", Follows.FOOT, 0, new Line(62.5, 219, 63.2, 216.2, 63.8, 214,
                64, 211.5, 63.8, 209.5, 63.2, 207.5, 62.6, 206, 61.8, 204.7, 60.8, 204, 59.8, 204).spots()),
                new Border("kuskokwim west", Follows.GRADUAL, 60, new Line(64.3, 207, 63.4, 205.5,
                62.6, 206).spots()),
                new Border("nulato west", Follows.GRADUAL, 60, new Line(66.6, 198.5, 65.6, 198.7,
                64.6, 199.2).spots()),
                new Border("seward south", Follows.GRADUAL, 40, new Line(67, 201, 66.6, 198.5).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("delta east", Follows.FOOT, 0, new Line(64.6, 199.2, 63.8, 199.4, 62.8, 198.8,
                61.8, 199.2, 61, 199.5).spots()),
                new Border("ahklun north", Follows.FOOT, 0, new Line(61, 199.5, 60.4, 198.8, 59.9, 197.8,
                59.5, 197).spots()),
                new Border("ahklun east", Follows.FOOT, 0, new Line(61, 199.5, 60.2, 201, 59.5, 201.4, 58.6, 201.1,
                58, 201).spots()),
                new Border("kuskokwim south", Follows.GRADUAL, 60, new Line(61.8, 204.7, 61.3, 203, 61, 201,
                61, 199.5).spots()),
                new Border("alaska range south", Follows.FOOT, 0, new Line(62.5, 219, 62.9, 215.5, 63.2, 213,
                62.8, 210, 62.2, 208.4, 61.3, 208, 60.3, 207.2, 59.4, 206.2).spots()),
                new Border("iliamna", Follows.GRADUAL, 40, new Line(59.8, 204, 59.6, 205.2, 59.4, 206.2).spots()),
                new Border("aleutian range west", Follows.FOOT, 0, new Line(59.8, 204, 58.9, 204.2, 58, 203.4,
                57, 202.2, 56.1, 200.4, 55.6, 199, 55.2, 197.2, 55, 196).spots()),
                new Border("chugach north", Follows.FOOT, 0, new Line(62.5, 219, 61.7, 217, 61.4, 215, 61.6, 212.5,
                61.7, 211, 61.2, 210.4, 60.5, 209.8, 59.7, 208.6, 59.4, 206.2).spots()));
    }
}
