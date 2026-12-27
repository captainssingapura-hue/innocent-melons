package melons.innocent.earth.studies.russia;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines Baikal, the Amur and the islands is divided by: drawn from general knowledge, good to some 20 to 60
 * km.
 */
record FarEasternBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("tunka", Follows.EDGE, 0, new Line(51.4, 102.1, 51.6, 103, 51.8, 103.8).spots()),
                new Border("baikal west", Follows.EDGE, 0, new Line(51.8, 103.8, 51.9, 104.9, 52.5, 105.6,
                53.2, 106.3, 54, 107.3, 55, 108.2, 56, 108.6, 56.7, 108.4, 57.5, 109).spots()),
                new Border("patom and aldan", Follows.EDGE, 0, new Line(57.5, 109, 58.5, 111, 59.5, 113,
                60.3, 115.5, 60.3, 118, 60, 120, 59.2, 121.5, 58.8, 124, 58.6, 126, 58.5, 130, 58.7, 133,
                59.3, 136.2).spots()),
                new Border("okhotsk", Follows.EDGE, 0, new Line(59.3, 136.2, 60, 138.5, 60.2, 141,
                59.3, 143.2).spots()),
                new Border("mongolia", Follows.EDGE, 0, new Line(51.4, 102.1, 50.6, 102.3, 50.3, 102.6, 50.1, 103.8,
                50.3, 104.7, 50.4, 105.3, 50.35, 106.5, 50, 107.2, 49.5, 108, 49.35, 109, 49.2, 110.5, 49.35, 111.3,
                49.5, 112.7, 50, 114.3, 50.25, 115, 49.9, 115.5, 49.6, 115.6).spots()),
                new Border("argun", Follows.EDGE, 0, new Line(53.33, 121.48, 52.4, 120.7, 51.35, 119.9, 50.3, 119.2,
                49.8, 118, 49.6, 117.4, 49.6, 116, 49.6, 115.6).spots()),
                new Border("amur", Follows.EDGE, 0, new Line(53.33, 121.48, 53.48, 122.35, 53.55, 123.5,
                53.2, 124.9, 53.05, 125.6, 52.75, 126, 51.73, 126.65, 51.35, 126.9, 50.75, 127.3, 50.25, 127.5,
                49.8, 127.6, 49.55, 128.5, 49.35, 129.5, 48.9, 130.4, 48.2, 130.7, 47.75, 130.9, 47.7, 132,
                47.75, 132.5, 48.1, 133.2, 48.37, 134.3, 48.45, 135.05).spots()),
                new Border("ussuri", Follows.EDGE, 0, new Line(48.45, 135.05, 47.9, 134.7, 47.3, 134.2, 46.75, 134,
                46.3, 133.85, 45.9, 133.5, 45.5, 133.1, 45.1, 132.95, 45.2, 132, 44.95, 131.5, 44.4, 131.15,
                43.6, 131.25, 43.2, 131.2, 42.85, 130.85, 42.6, 130.6, 42.3, 130.7).spots()),
                new Border("khamar-daban south", Follows.GRADUAL, 60, new Line(50.3, 102.6, 50.8, 104.5, 51.3, 106,
                51.9, 107.2, 52.5, 108, 53.5, 109.5, 54.5, 111, 55.3, 112.5).spots()),
                new Border("rift north", Follows.GRADUAL, 40, new Line(56.7, 108.4, 56, 110.5, 55.3, 112.5).spots()),
                new Border("patom south", Follows.GRADUAL, 60, new Line(56.7, 108.4, 56.8, 111, 57.3, 114,
                57.4, 117, 57.3, 120.5).spots()),
                new Border("vitim north", Follows.GRADUAL, 60, new Line(55.3, 112.5, 55.9, 115, 56, 118,
                55.6, 120.5).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("olyokma", Follows.GRADUAL, 60, new Line(59.2, 121.5, 57.3, 120.5, 55.6, 120.5,
                54.5, 121, 53.33, 121.48).spots()),
                new Border("yablonovy", Follows.GRADUAL, 60, new Line(49.35, 109, 50, 110.3, 51, 112, 52, 113,
                53, 115, 53.8, 118, 54.5, 121).spots()),
                new Border("vitim south", Follows.GRADUAL, 60, new Line(52.5, 108, 52.8, 110, 52.4, 112,
                52, 113).spots()),
                new Border("stanovoy north", Follows.GRADUAL, 60, new Line(55.6, 120.5, 56, 123.5, 55.9, 127,
                56, 130.5, 56.8, 133.5, 58, 135.5, 59.3, 136.2).spots()),
                new Border("stanovoy south", Follows.FOOT, 0, new Line(54.5, 121, 54.9, 124, 54.8, 127, 54.6, 130,
                54.3, 132.5, 54.5, 135.3).spots()),
                new Border("bureya west", Follows.FOOT, 0, new Line(54.6, 130, 53.3, 130.4, 52, 130, 50.8, 129.8,
                49.35, 129.5).spots()),
                new Border("bureya east", Follows.FOOT, 0, new Line(54.5, 135.3, 53.5, 135, 52, 134.6, 50.8, 134,
                49.3, 132.8, 48.7, 131.2, 48.2, 130.7).spots()),
                new Border("sikhote-alin west", Follows.FOOT, 0, new Line(45.9, 133.5, 46.5, 134.7, 47.5, 135.4,
                48.3, 136, 49.3, 137.3, 50.5, 138, 51.8, 139.6, 52.8, 140.3, 53.2, 141.2).spots()),
                new Border("khanka east", Follows.FOOT, 0, new Line(45.9, 133.5, 45.3, 133.9, 44.5, 133.1,
                43.9, 132.5, 43.4, 132.1, 43, 131.8).spots()),
                new Border("sakhalin", Follows.GRADUAL, 60, new Line(51.7, 141, 51.4, 142.2, 51.2, 144.2).spots()));
    }
}
