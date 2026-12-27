package melons.innocent.earth.studies.russia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Central Siberia is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record CentralSiberianBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("yenisei", Follows.EDGE, 0, new Line(72.3, 80.5, 71, 83.2, 70, 83.3, 69.4, 86.1,
                68.4, 86.6, 67.4, 86.5, 66.5, 86.8, 65.8, 87.9, 64.5, 87.6, 63.2, 87.8, 61.6, 90.2, 60.5, 90.1,
                59.5, 90.9, 58.45, 92.3, 57.6, 93.1, 56.1, 92.8).spots()),
                new Border("sayan north", Follows.EDGE, 0, new Line(56.1, 92.8, 55.8, 94.5, 55, 96.5, 54.3, 98.8,
                53.4, 101, 52.5, 103, 51.8, 103.8).spots()),
                new Border("baikal", Follows.EDGE, 0, new Line(51.8, 103.8, 51.9, 104.9, 52.5, 105.6, 53.2, 106.3,
                54, 107.3, 55, 108.2, 56, 108.6, 56.7, 108.4, 57.5, 109).spots()),
                new Border("patom and aldan", Follows.EDGE, 0, new Line(57.5, 109, 58.5, 111, 59.5, 113,
                60.3, 115.5, 60.3, 118, 60, 120, 59.2, 121.5, 58.8, 124, 58.6, 126, 58.5, 130, 58.7, 133,
                59.3, 136.2).spots()),
                new Border("verkhoyansk", Follows.EDGE, 0, new Line(71.7, 129.8, 71.3, 127.8, 70, 126.5, 69, 125.3,
                68, 124.5, 67, 124.7, 66, 126, 65, 128, 64.2, 129.8, 63.2, 132, 62.6, 134.6, 61.5, 136.2,
                60.3, 136.6, 59.3, 136.2).spots()),
                new Border("byrranga south", Follows.GRADUAL, 40, new Line(74.9, 83, 74.4, 86, 74, 89, 74, 94,
                73.8, 99, 73.8, 102.5, 74.6, 106, 75.5, 109, 76, 113, 76.4, 115).spots()),
                new Border("plateaus north", Follows.FOOT, 0, new Line(69.4, 86.1, 69.6, 89.5, 70.2, 93, 70.7, 97,
                71.1, 101, 71.6, 105, 72.2, 109, 72.4, 113, 72, 117, 71.5, 122, 71.3, 127.8).spots()),
                new Border("kotuy", Follows.GRADUAL, 60, new Line(71.1, 101, 69.8, 101.5, 68.6, 102,
                67.6, 102.5).spots()),
                new Border("putorana south", Follows.GRADUAL, 60, new Line(67.4, 86.5, 67, 90, 66.6, 95, 66.9, 99,
                67.6, 102.5).spots()),
                new Border("anabar south", Follows.GRADUAL, 60, new Line(67.6, 102.5, 67.6, 106, 68, 110, 69, 113.5,
                70.5, 114.5, 72.4, 113).spots()),
                new Border("vilyuy north", Follows.GRADUAL, 60, new Line(67.6, 106, 66.8, 109, 66.7, 113, 66.9, 117,
                67.2, 121, 67, 124.7).spots()),
                new Border("yakut west", Follows.GRADUAL, 80, new Line(67.2, 121, 65.8, 120, 64.6, 118.5, 63.2, 118,
                62, 120.5, 61.2, 124, 60.7, 128, 60.4, 132, 60.3, 136.6).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("tunguska east", Follows.GRADUAL, 80, new Line(67.6, 106, 66, 106.5, 64.5, 107.5,
                63, 108.5, 61.8, 109.2).spots()),
                new Border("vilyuy south", Follows.GRADUAL, 80, new Line(61.8, 109.2, 62.2, 112, 62.3, 115,
                63.2, 118).spots()),
                new Border("lena west", Follows.GRADUAL, 80, new Line(61.8, 109.2, 60.5, 108, 59.3, 107.5).spots()),
                new Border("lena head", Follows.GRADUAL, 60, new Line(59.3, 107.5, 58.4, 108.7, 57.5, 109).spots()),
                new Border("angara and lena", Follows.GRADUAL, 80, new Line(59.3, 107.5, 57.8, 105.5, 56.3, 104.5,
                54.8, 104.3, 53.2, 106.3).spots()),
                new Border("yenisei ridge", Follows.FOOT, 0, new Line(61.6, 90.2, 61.3, 92.5, 60, 94.3, 58.8, 94.8,
                57.5, 94.8, 56.6, 94.3, 56.1, 92.8).spots()),
                new Border("angara north", Follows.GRADUAL, 80, new Line(60, 94.3, 60.2, 98, 60.3, 102, 59.9, 105,
                59.3, 107.5).spots()),
                new Border("kansk north", Follows.GRADUAL, 60, new Line(56.6, 94.3, 56.8, 96.5, 56.3, 98.5,
                55.6, 100.5, 54.9, 102.3, 54.8, 104.3).spots()));
    }
}
