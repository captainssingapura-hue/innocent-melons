package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines Mongolia is divided by: drawn from general knowledge, good to some 20 to 40
 * km.
 */
record MongoliaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("tuva", Follows.EDGE, 0, new Line(49.1, 87.7, 49.2, 88.2, 49.5, 88.9, 49.5, 89.7, 50, 90,
                50.4, 91.3, 50.7, 92.3, 50.8, 92.9, 50.6, 94.3, 50.1, 94.6, 50, 95.6, 49.95, 96.9, 49.75, 97.8,
                50.3, 98.3, 51, 98, 51.5, 98.5, 52.1, 98.9).spots()),
                new Border("sayan", Follows.EDGE, 0, new Line(52.1, 98.9, 51.9, 99.7, 51.7, 100.5, 51.4, 102.1,
                50.6, 102.3, 50.3, 102.6, 50.1, 103.8, 50.3, 104.7, 50.4, 105.3, 50.35, 106.5, 50, 107.2, 49.5, 108,
                49.35, 109, 49.2, 110.5, 49.35, 111.3, 49.5, 112.7, 50, 114.3, 50.25, 115, 49.9, 115.5,
                49.6, 115.6).spots()),
                new Border("altay", Follows.EDGE, 0, new Line(49.1, 87.7, 48.5, 88, 47.9, 89, 47.1, 90.3, 46.6, 91,
                45.8, 90.95).spots()),
                new Border("gobi south", Follows.EDGE, 0, new Line(45.8, 90.95, 45.3, 90.9, 45.05, 91.6, 45, 93.3,
                44.9, 94.6, 44, 95.4, 43.1, 95.9, 42.75, 96.4, 42.75, 97.2, 42.65, 98.5, 42.7, 100.2, 42.6, 101.3,
                42.2, 102.3, 41.9, 103.7, 41.65, 104.9, 42, 106, 42.4, 107.3).spots()),
                new Border("inner mongolia", Follows.EDGE, 0, new Line(42.4, 107.3, 42.45, 108.5, 42.6, 110,
                43.4, 111, 43.7, 111.9, 44.4, 111.5, 45, 112, 44.8, 113.6, 45.1, 114.6, 45.4, 115.6,
                49.6, 115.6).spots()),
                new Border("khovd river", Follows.GRADUAL, 20, new Line(49.6, 88.7, 49.1, 89.5, 49.05, 90,
                49.2, 90.5, 48.95, 91, 48.7, 91.35).spots()),
                new Border("kharkhiraa", Follows.FOOT, 0, new Line(50.85, 91.5, 50.05, 91.75, 49.7, 91.9,
                49.3, 91.9, 49, 91.6, 48.7, 91.35).spots()),
                new Border("altay northeast", Follows.FOOT, 0, new Line(48.7, 91.35, 48.3, 91.45, 47.95, 91.5,
                47.6, 91.9, 47.3, 92.5, 46.9, 93.2, 46.6, 94, 46.2, 94.7, 45.95, 95.5, 45.8, 96.6).spots()),
                new Border("altay south foot", Follows.FOOT, 0, new Line(45.8, 90.95, 46.15, 91.3, 46.1, 92.2,
                45.75, 93.1, 45.6, 94.1, 45.35, 95.2, 45.25, 95.9, 45.1, 96.4).spots()),
                new Border("altay and gobi-altay", Follows.GRADUAL, 40, new Line(45.8, 96.6, 45.5, 96.6,
                45.1, 96.4).spots()),
                new Border("lakes and valley", Follows.GRADUAL, 40, new Line(45.8, 96.6, 46.3, 96.7,
                46.6, 96.9).spots()),
                new Border("khangay west", Follows.FOOT, 0, new Line(46.6, 96.9, 47.1, 96.3, 47.6, 95.6, 48, 95.2,
                48.5, 95.2, 48.9, 95.6, 49.5, 96.3).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("tes", Follows.GRADUAL, 40, new Line(49.5, 96.3, 50.05, 96.2).spots()),
                new Border("ider", Follows.GRADUAL, 40, new Line(49.5, 96.3, 49.4, 97.2, 49.4, 98.2, 49.4, 99.2,
                49.3, 100.3, 49.2, 101.2, 49.2, 102).spots()),
                new Border("khubsugul east", Follows.GRADUAL, 40, new Line(49.2, 102, 49.7, 102.3,
                50.5, 102.5).spots()),
                new Border("khangay east", Follows.GRADUAL, 60, new Line(49.2, 102, 48.7, 102.3, 48.2, 102.7,
                47.6, 102.7, 47.2, 102.7, 46.8, 103).spots()),
                new Border("khangay south", Follows.FOOT, 0, new Line(46.6, 96.9, 46.5, 97.9, 46.45, 98.9,
                46.35, 99.9, 46.25, 100.7, 46.1, 101.6, 46.3, 102.3, 46.8, 103).spots()),
                new Border("gobi-altay north", Follows.FOOT, 0, new Line(45.8, 96.6, 45.6, 97.4, 45.4, 98.4,
                45.25, 99.4, 45.05, 100.2, 44.98, 100.9, 44.95, 101.7, 44.65, 102.5, 44.3, 103.2, 44, 103.8,
                43.85, 104.2).spots()),
                new Border("gobi-altay south", Follows.FOOT, 0, new Line(45.1, 96.4, 44.9, 97.4, 44.8, 98.4,
                44.6, 99.4, 44.4, 100.4, 44, 101.3, 43.6, 101.9, 43.3, 102.6, 43.1, 103.6).spots()),
                new Border("gobi-altay east", Follows.FOOT, 0, new Line(43.1, 103.6, 43.25, 104.1, 43.55, 104.2,
                43.85, 104.2).spots()),
                new Border("valley east", Follows.GRADUAL, 60, new Line(46.3, 102.3, 45.9, 102.9, 45.4, 103.4,
                45, 103.9).spots()),
                new Border("valley end", Follows.GRADUAL, 60, new Line(45, 103.9, 44.4, 104.3,
                43.85, 104.2).spots()),
                new Border("aj bogd", Follows.GRADUAL, 40, new Line(45.35, 95.2, 45.15, 94.9, 44.9, 94.6).spots()),
                new Border("alashan north", Follows.GRADUAL, 60, new Line(43.1, 103.6, 42.9, 102.6,
                42.6, 101.3).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("galba", Follows.GRADUAL, 80, new Line(43.1, 103.6, 43.1, 104.4, 42.9, 105.2,
                42.8, 106.2, 42.4, 107.3).spots()),
                new Border("east gobi north", Follows.GRADUAL, 100, new Line(45, 103.9, 45.2, 105, 45.3, 106.5,
                45.3, 108, 45.4, 109.5, 45.5, 110.5, 45.5, 111.2).spots()),
                new Border("gobi and steppe", Follows.GRADUAL, 100, new Line(45.5, 111.2, 45, 112).spots()),
                new Border("khalkha east", Follows.GRADUAL, 80, new Line(45.5, 111.2, 46.3, 110.8, 47, 110.2,
                47.6, 110, 47.9, 109.8).spots()),
                new Border("khentey west", Follows.FOOT, 0, new Line(50.05, 107.2, 49.6, 107, 49.2, 106.9,
                48.7, 106.8, 48.3, 106.6, 47.9, 106.4).spots()),
                new Border("khentey south", Follows.FOOT, 0, new Line(47.9, 106.4, 47.65, 106.8, 47.6, 107.8,
                47.7, 108.8, 47.9, 109.8).spots()),
                new Border("khentey east", Follows.FOOT, 0, new Line(47.9, 109.8, 48.4, 110.3, 48.8, 110.9,
                49.35, 111).spots()),
                new Border("khalkha north", Follows.GRADUAL, 60, new Line(46.8, 103, 47.2, 103.6, 47.4, 104.6,
                47.5, 105.6, 47.9, 106.4).spots()),
                new Border("dauria south", Follows.GRADUAL, 60, new Line(48.4, 110.3, 48.4, 111.5, 48.6, 112.8,
                48.9, 114, 49.1, 115, 49.1, 115.75).spots()),
                new Border("dariganga", Follows.LAVAS, 0, new Line(45.1, 114.6, 45.6, 114.7, 45.95, 114.2,
                45.9, 113.3, 45.5, 112.8, 44.8, 112.8).spots()));
    }
}
