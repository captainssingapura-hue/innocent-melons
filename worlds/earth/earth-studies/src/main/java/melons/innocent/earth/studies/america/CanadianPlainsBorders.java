package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines the interior plains of Canada is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record CanadianPlainsBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("mountain front of the plains", Follows.FOOT, 0, new Line(69.4, -137.2, 68, -135.7,
                66.5, -134, 65.5, -131, 64.8, -128, 63.5, -125.5, 62, -123.8, 60.5, -123.5, 59, -124.2, 57.5, -123,
                56, -122, 54.5, -119.8, 53.3, -118, 52, -116, 51, -115, 49.9, -114.2, 49, -113.6).spots()),
                new Border("shield", Follows.EDGE, 0, new Line(70.2, -124.5, 68, -123, 66.5, -120.5, 64, -116.5,
                62.5, -115, 61, -113.5, 59.5, -111.5, 58.5, -111, 57, -108.5, 55.5, -105.5, 54.6, -102, 53.8, -99,
                52, -97, 50.5, -96.5, 49, -95.8).spots()),
                new Border("parallel of forty-nine at the plains", Follows.EDGE, 0, new Line(49, -95.8, 49, -98.2,
                49, -103.6, 49, -113.6).spots()),
                new Border("mackenzie south", Follows.GRADUAL, 80, new Line(60.5, -123.5, 60.8, -120, 60.3, -116,
                59.5, -111.5).spots()),
                new Border("parkland", Follows.GRADUAL, 80, new Line(54.5, -119.8, 54.9, -117, 54.6, -113.5,
                54.3, -110.5, 54.2, -107, 53.8, -104, 53.5, -102).spots()),
                new Border("manitoba scarp", Follows.FOOT, 0, new Line(54.6, -102, 53.5, -102, 52.9, -101.6,
                51.7, -100.3, 50.5, -99.2, 49.5, -98.3, 49, -98.2).spots()),
                new Border("missouri coteau", Follows.FOOT, 0, new Line(54.3, -110.5, 52.6, -109, 51.5, -107.5,
                50.5, -105.8, 49.6, -104.3, 49, -103.6).spots()));
    }
}
