package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the Philippines is divided by: drawn from general knowledge, good to some 20 to 40
 * km.
 */
record PhilippinesBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("cordillera east", Follows.FOOT, 0, new Line(18.7, 121.15, 18.3, 121.25, 17.9, 121.25,
                17.5, 121.35, 17.1, 121.35, 16.75, 121.35, 16.5, 121.15, 16.3, 121.1).spots()),
                new Border("cordillera west", Follows.FOOT, 0, new Line(18.75, 120.9, 18.3, 120.75, 17.9, 120.6,
                17.5, 120.6, 17, 120.55, 16.6, 120.45, 16.3, 120.5).spots()),
                new Border("cordillera south", Follows.FOOT, 0, new Line(16.3, 120.5, 16.1, 120.6, 16.1, 120.8,
                16.05, 121).spots()),
                new Border("lingayen", Follows.GRADUAL, 20, new Line(16.3, 120.5, 16.25, 120.35,
                16.2, 120.2).spots()),
                new Border("sierra west", Follows.FOOT, 0, new Line(18.6, 122, 18.3, 121.95, 18, 121.95,
                17.6, 121.95, 17.2, 122, 16.8, 121.85, 16.4, 121.65, 16.3, 121.4, 16.3, 121.1).spots()),
                new Border("caraballo", Follows.GRADUAL, 20, new Line(16.3, 121.1, 16.05, 121).spots()),
                new Border("sierra southwest", Follows.FOOT, 0, new Line(16.05, 121, 15.8, 121.15, 15.4, 121.2,
                15, 121.15, 14.75, 121.15).spots()),
                new Border("manila south", Follows.GRADUAL, 20, new Line(14.75, 121.15, 14.55, 121.1, 14.4, 121.05,
                14.4, 120.75).spots()),
                new Border("sierra south", Follows.FOOT, 0, new Line(14.75, 121.15, 14.5, 121.25, 14.4, 121.45,
                14.3, 121.65, 14.25, 121.85).spots()),
                new Border("zambales east", Follows.FOOT, 0, new Line(16.3, 120.05, 15.9, 120.15, 15.6, 120.3,
                15.3, 120.4, 15, 120.5, 14.85, 120.5, 14.7, 120.65).spots()),
                new Border("bicol", Follows.GRADUAL, 30, new Line(14.35, 122.55, 14.05, 122.5, 13.7, 122.6).spots()),
                new Border("diwata west", Follows.FOOT, 0, new Line(9.1, 125.45, 8.95, 125.7, 8.6, 126, 8.2, 126.1,
                7.8, 126.1, 7.5, 126.05, 7.2, 126, 6.95, 125.8).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("agusan west", Follows.FOOT, 0, new Line(9.05, 125.3, 8.8, 125.4, 8.5, 125.5, 8.1, 125.5,
                7.7, 125.5, 7.3, 125.4, 7, 125.4, 6.7, 125.3, 6.6, 125.55).spots()),
                new Border("cotabato north", Follows.FOOT, 0, new Line(7.5, 123.9, 7.6, 124.2, 7.5, 124.5,
                7.4, 124.75, 7.1, 124.95, 6.8, 125, 6.5, 125, 6.2, 125.2, 5.95, 125.25).spots()),
                new Border("tiruray east", Follows.FOOT, 0, new Line(7.2, 123.9, 7.05, 124.25, 6.8, 124.5,
                6.5, 124.6, 6.3, 124.85, 6.1, 125, 5.95, 125.1).spots()),
                new Border("pagadian", Follows.GRADUAL, 30, new Line(8.15, 123.85, 7.85, 123.7, 7.5, 123.6).spots()));
    }
}
