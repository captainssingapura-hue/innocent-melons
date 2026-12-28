package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Central America is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record CentralAmericanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("darien", Follows.EDGE, 0, new Line(8.9, -77.3, 8.2, -77.3, 7.6, -77.7,
                7.1, -78.2).spots()),
                new Border("volcanic line north", Follows.FOOT, 0, new Line(16.1, -94.6, 16.3, -93.6, 15.6, -92.6,
                15, -91.6, 14.9, -90.5, 14.3, -89.6, 13.8, -88.7, 13.7, -87.7, 13.3, -86.9).spots()),
                new Border("volcanic line sea", Follows.FOOT, 0, new Line(16.1, -94.6, 16, -94.2).spots()),
                new Border("cockpit north", Follows.GRADUAL, 40, new Line(15.6, -89, 15.75, -88.5).spots()),
                new Border("mosquito west", Follows.FOOT, 0, new Line(15.8, -86, 15.3, -85.5, 14.8, -84.9,
                14.2, -84.6, 13.3, -84.6, 12.5, -84.5, 11.8, -84.6).spots()),
                new Border("nicaragua east", Follows.FOOT, 0, new Line(13.3, -86.9, 12.9, -86.3, 12.4, -85.7,
                11.8, -85, 11.8, -84.6).spots()),
                new Border("nicaragua south", Follows.GRADUAL, 40, new Line(11.8, -84.6, 11, -84.8, 10.9, -85.2,
                11.1, -85.8).spots()),
                new Border("san juan", Follows.GRADUAL, 40, new Line(11.8, -84.6, 11.3, -83.6).spots()),
                new Border("talamanca north", Follows.FOOT, 0, new Line(10.9, -85.2, 10.6, -84.6, 10.2, -83.8,
                9.8, -83.2, 9.3, -82.6, 9, -82).spots()),
                new Border("talamanca south", Follows.FOOT, 0, new Line(11.1, -85.8, 10.4, -85.2, 9.9, -84.6,
                9.4, -83.9, 8.9, -83.1, 8.6, -82.4, 8.4, -81.5, 8.8, -80.6).spots()),
                new Border("panama", Follows.GRADUAL, 40, new Line(9, -82, 8.9, -81.2, 8.8, -80.6).spots()));
    }
}
