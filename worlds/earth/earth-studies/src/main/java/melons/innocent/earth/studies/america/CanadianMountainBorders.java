package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the mountains of western Canada is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record CanadianMountainBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("alaska", Follows.EDGE, 0, new Line(70.2, -141, 68, -141, 66, -141, 65, -141, 62.5, -141,
                60.3, -141, 59.4, -140.2).spots()),
                new Border("parallel of forty-nine", Follows.EDGE, 0, new Line(49, -113.6, 49, -115.2, 49, -119,
                49, -121.3, 49, -123.6).spots()),
                new Border("mountain front", Follows.FOOT, 0, new Line(69.4, -137.2, 68, -135.7, 66.5, -134,
                65.5, -131, 64.8, -128, 63.5, -125.5, 62, -123.8, 60.5, -123.5, 59, -124.2, 57.5, -123, 56, -122,
                54.5, -119.8, 53.3, -118, 52, -116, 51, -115, 49.9, -114.2, 49, -113.6).spots()),
                new Border("coast mountains east", Follows.FOOT, 0, new Line(62.5, -141, 61.4, -138.8, 60.6, -137,
                60, -135, 59, -133.3, 57.5, -131.6, 56, -129.8, 54.8, -128.3, 53.5, -126.9, 52.3, -125.3,
                51.2, -123, 50.4, -122, 49.7, -121.4, 49, -121.3).spots()),
                new Border("rocky trench", Follows.FOOT, 0, new Line(49, -115.2, 50.5, -116, 51.6, -117.6,
                52.8, -119.2, 54, -121.3, 55.5, -123.4, 57, -125, 58.5, -126.7, 59.8, -128.5, 60.5, -129.5).spots()),
                new Border("liard", Follows.GRADUAL, 60, new Line(60.5, -129.5, 59.8, -126.8, 60.5, -123.5).spots()),
                new Border("columbia west", Follows.FOOT, 0, new Line(49, -119, 50.3, -119, 51.5, -119.9,
                52.5, -121, 54, -121.3).spots()),
                new Border("skeena", Follows.GRADUAL, 60, new Line(55.5, -123.4, 55.6, -126, 54.8, -128.3).spots()),
                new Border("yukon plateau south", Follows.GRADUAL, 60, new Line(60.5, -129.5, 60, -131.5,
                59, -133.3).spots()),
                new Border("ogilvie south", Follows.FOOT, 0, new Line(65, -141, 64.8, -139, 64, -137, 63.3, -134,
                62.5, -131.5, 61.8, -129.8, 60.5, -129.5).spots()),
                new Border("ogilvie north", Follows.FOOT, 0, new Line(66, -141, 65.7, -139, 65.8, -136.5,
                66.5, -134).spots()));
    }
}
