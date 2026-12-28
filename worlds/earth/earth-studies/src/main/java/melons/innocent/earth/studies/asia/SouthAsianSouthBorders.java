package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the peninsula of India and Sri Lanka is divided by: drawn from general knowledge, good to some 20 to
 * 60 km.
 */
record SouthAsianSouthBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("kutch east", Follows.GRADUAL, 40, new Line(24.3, 72.6, 23.9, 71.4, 23.3, 71,
                22.75, 70.3, 22.6, 69.9).spots()),
                new Border("saurashtra east", Follows.GRADUAL, 40, new Line(23.3, 71, 22.7, 71.9,
                22.1, 72.4).spots()),
                new Border("gujarat foot", Follows.FOOT, 0, new Line(24.3, 72.6, 23.9, 73.2, 23.4, 73.6, 22.7, 73.8,
                22.1, 73.7, 21.6, 73.5, 21.1, 73.3, 20.5, 73.2, 20.1, 73, 19.9, 72.6).spots()),
                new Border("vindhya foot", Follows.FOOT, 0, new Line(22.1, 73.7, 22.4, 74.5, 22.4, 75.5, 22.6, 76.5,
                22.8, 77.5, 23.1, 78.5, 23.4, 79.5, 23.7, 80.4).spots()),
                new Border("baghelkhand west", Follows.GRADUAL, 60, new Line(23.7, 80.4, 24.3, 80.5,
                25.3, 81.2).spots()),
                new Border("satpura east", Follows.GRADUAL, 60, new Line(23.7, 80.4, 23.1, 81.2, 22.5, 81).spots()),
                new Border("ajanta", Follows.GRADUAL, 40, new Line(21.1, 73.3, 21, 73.9, 20.6, 74.6, 20.5, 75.6,
                20.6, 76.6, 21.2, 77.4, 21.5, 78.4, 21.5, 79, 21.6, 79.6, 21.8, 80.4, 22.5, 81).spots()),
                new Border("sahyadri foot", Follows.FOOT, 0, new Line(20.5, 73.2, 19.8, 73.3, 19.3, 73.4,
                18.5, 73.4, 17.5, 73.6, 16.5, 73.9, 15.6, 74.1, 14.7, 74.6, 13.8, 74.9, 13, 75.1, 12.2, 75.6,
                11.6, 75.95, 11.2, 76.3, 10.7, 76.5, 10.2, 76.6, 9.6, 76.9, 9, 77, 8.5, 77.2, 8.2, 77.4,
                8, 77.4).spots()),
                new Border("ghats east", Follows.GRADUAL, 30, new Line(21, 73.9, 20, 73.8, 19, 73.9, 18, 73.9,
                17, 74.1, 15.9, 74.5, 15, 74.9, 14, 75.2, 13, 75.6, 12.3, 76, 11.8, 76.7, 11.6, 77, 11.2, 76.95,
                10.9, 76.8, 10.5, 77.1, 10.2, 77.6, 9.6, 77.6, 9.1, 77.4, 8.6, 77.5, 8.2, 77.6, 8, 77.7).spots()),
                new Border("lavas east", Follows.GRADUAL, 60, new Line(21.5, 79, 21, 79.3, 20.5, 78.8, 19.6, 78.2,
                18.9, 77.7, 18.2, 77.4, 17.4, 76.9, 16.6, 76.1, 16.1, 75.2, 15.9, 74.5).spots()),
                new Border("mysore east", Follows.GRADUAL, 60, new Line(16.1, 75.2, 15.7, 76.5, 15, 77, 14.3, 77.3,
                13.6, 78, 13, 78.3, 12.4, 78, 11.8, 77.7, 11.6, 77).spots()),
                new Border("krishna", Follows.GRADUAL, 40, new Line(16.6, 76.1, 16.2, 77.3, 16.1, 78.3, 16.6, 79.2,
                16.5, 80.1).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("telangana north", Follows.GRADUAL, 60, new Line(19.6, 78.2, 19.3, 79.2, 18.9, 79.8,
                18.3, 80.5, 17.8, 81.1).spots()),
                new Border("coromandel foot", Follows.FOOT, 0, new Line(17.1, 81.3, 16.9, 80.6, 16.5, 80.1,
                15.9, 79.6, 15.2, 79.6, 14.5, 79.6, 13.9, 79.5, 13.5, 79.5, 12.9, 79.4, 12.3, 79.2, 11.6, 78.9,
                11, 78.7, 10.3, 78.4, 9.9, 78.4, 9.4, 77.9, 9.1, 77.4).spots()),
                new Border("kolar", Follows.GRADUAL, 60, new Line(13, 78.3, 13.2, 78.9, 13.5, 79.5).spots()),
                new Border("godavari gorge", Follows.GRADUAL, 40, new Line(17.8, 81.1, 17.4, 81.3,
                17.1, 81.3).spots()),
                new Border("eastern ghats foot", Follows.FOOT, 0, new Line(17.1, 81.3, 17.4, 82, 17.7, 82.7,
                18.1, 83.3, 18.6, 83.9, 19.2, 84.5, 19.8, 84.9, 20.3, 85.4, 20.8, 85.9, 21.3, 86.2, 21.8, 86.6,
                21.7, 86.9).spots()),
                new Border("chota nagpur south", Follows.GRADUAL, 60, new Line(22.5, 81, 22.7, 82.3, 22.4, 83.3,
                22.2, 84.2, 22.1, 85.2, 21.9, 86, 21.8, 86.6).spots()),
                new Border("maikal", Follows.GRADUAL, 40, new Line(22.5, 81, 21.5, 80.9, 20.8, 80.8,
                20.3, 80.9).spots()),
                new Border("chhattisgarh south", Follows.GRADUAL, 40, new Line(20.3, 80.9, 20.2, 81.6,
                20.3, 82.4).spots()),
                new Border("chhattisgarh east", Follows.GRADUAL, 40, new Line(20.3, 82.4, 21, 82.9, 21.6, 83.4,
                22.4, 83.3).spots()),
                new Border("bastar east", Follows.GRADUAL, 60, new Line(20.3, 82.4, 19.4, 82.4, 18.7, 82,
                18.2, 81.5, 17.8, 81.1).spots()),
                new Border("kandy foot", Follows.FOOT, 0, new Line(7.6, 80.6, 7.5, 81, 7, 81.3, 6.6, 81).spots()),
                new Border("adam foot", Follows.FOOT, 0, new Line(6.6, 81, 6.5, 80.5, 6.9, 80.3, 7.3, 80.4,
                7.6, 80.6).spots()));
    }
}
