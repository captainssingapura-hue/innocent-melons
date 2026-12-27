package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the mainland of Southeast Asia is divided by: drawn from general knowledge, good to some 20 to 40
 * km.
 */
record MainlandSoutheastAsiaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("hills west", Follows.FOOT, 0, new Line(22.72, 91.4, 22.95, 91.6, 23.4, 91.35,
                23.9, 91.4, 24.25, 91.75, 24.3, 92.1, 24.5, 92.4, 24.7, 92.9, 25, 93.05, 25.4, 93.2, 25.75, 93.6,
                26.1, 94, 26.5, 94.4, 26.85, 94.85, 27.15, 95.4, 27.3, 95.9, 27.55, 96.2, 27.9, 96.4).spots()),
                new Border("patkai", Follows.GRADUAL, 40, new Line(27.55, 96.2, 27.2, 96.4, 26.85, 96.5).spots()),
                new Border("arakan coast", Follows.FOOT, 0, new Line(20.75, 92.3, 21, 92.35, 21.2, 92.6, 20.9, 93,
                20.6, 93.4, 20.2, 93.8, 19.7, 94.1, 19.2, 94.2, 18.8, 94.4, 18.4, 94.5, 18, 94.6, 17.6, 94.65,
                17.3, 94.4).spots()),
                new Border("arakan foot", Follows.FOOT, 0, new Line(26.85, 96.5, 26.6, 96, 26.2, 95.7, 25.7, 95.4,
                25.2, 95.1, 24.7, 94.75, 24.2, 94.3, 23.6, 94.05, 23.2, 93.95, 22.7, 94, 22.2, 94.05, 21.6, 94.2,
                21, 94.25, 20.4, 94.35, 19.9, 94.5, 19.4, 94.7, 18.9, 94.95, 18.4, 95.05, 17.9, 95, 17.4, 94.9,
                16.9, 94.65, 16.5, 94.55, 16.1, 94.4, 15.9, 94.2).spots()),
                new Border("kachin foot", Follows.FOOT, 0, new Line(26.85, 96.5, 26.6, 96.9, 26.2, 97, 25.75, 97.1,
                25.6, 97.4, 25.45, 97.6, 25, 97.55, 24.6, 97.5, 24.3, 97.5, 24, 97.7).spots()),
                new Border("shan west", Follows.FOOT, 0, new Line(24, 97.7, 23.9, 97.3, 23.6, 96.7, 23.1, 96.4,
                22.7, 96.25, 22.3, 96.3, 21.9, 96.35, 21.5, 96.35, 21.1, 96.3, 20.6, 96.25, 20.1, 96.3, 19.6, 96.5,
                19.1, 96.65, 18.6, 96.75, 18.2, 96.8, 17.8, 96.95, 17.3, 97.15).spots()),
                new Border("dawna foot", Follows.FOOT, 0, new Line(17.3, 97.15, 17.3, 97.6, 16.9, 97.95, 16.5, 98.2,
                16, 98.15, 15.5, 98.1, 15.2, 97.95, 15, 97.7).spots()),
                new Border("dry zone north", Follows.GRADUAL, 100, new Line(22.7, 94, 22.85, 95, 22.75, 95.6,
                22.7, 96.25).spots()),
                new Border("dry zone south", Follows.GRADUAL, 100, new Line(19.4, 94.7, 19.35, 95.4, 19.6, 95.9,
                19.6, 96.5).spots()),
                new Border("delta of the irrawaddy", Follows.GRADUAL, 80, new Line(17.9, 95, 17.9, 95.7, 17.6, 96.1,
                17.7, 96.5, 17.8, 96.95).spots()),
                new Border("shan south", Follows.GRADUAL, 60, new Line(19.1, 96.65, 19.2, 97.3, 19.7, 97.8,
                19.8, 98.4, 19.7, 98.8).spots()),
                new Border("shan southeast", Follows.GRADUAL, 60, new Line(19.7, 98.8, 20.1, 99.2, 20.35, 99.8,
                20.35, 100.1).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("mekong upper", Follows.RIVER, 0, new Line(21.6, 101.1, 21.25, 100.85, 20.85, 100.55,
                20.55, 100.5, 20.35, 100.1).spots()),
                new Border("thongchai", Follows.FOOT, 0, new Line(19.7, 98.8, 19.2, 98.75, 18.8, 98.85, 18.4, 98.65,
                18, 98.6, 17.6, 98.8, 17.2, 99, 17, 99.1).spots()),
                new Border("central plain west", Follows.FOOT, 0, new Line(17, 99.1, 16.6, 99.25, 16.2, 99.4,
                15.7, 99.6, 15.2, 99.6, 14.7, 99.6, 14.3, 99.45, 13.9, 99.4, 13.5, 99.6, 13.1, 99.8, 12.9, 99.9,
                12.75, 100.05).spots()),
                new Border("central plain north", Follows.FOOT, 0, new Line(17, 99.1, 17.2, 99.4, 17.4, 99.6,
                17.55, 99.9, 17.6, 100.1, 17.4, 100.4, 17.2, 100.55).spots()),
                new Border("phetchabun west", Follows.FOOT, 0, new Line(17.2, 100.55, 16.8, 100.6, 16.3, 100.7,
                15.8, 100.7, 15.4, 100.6, 15, 100.7, 14.7, 100.9, 14.5, 101).spots()),
                new Border("luang prabang range", Follows.GRADUAL, 40, new Line(20.35, 100.1, 20.1, 100.6,
                19.6, 101.1, 19.2, 101.2, 18.6, 101.2, 18.1, 101.1, 17.8, 101.05).spots()),
                new Border("loei", Follows.GRADUAL, 30, new Line(17.2, 100.55, 17.5, 100.8, 17.8, 101.05).spots()),
                new Border("loei north", Follows.GRADUAL, 30, new Line(17.8, 101.05, 17.95, 101.6,
                18.05, 102.1).spots()),
                new Border("khorat west", Follows.FOOT, 0, new Line(18.05, 102.1, 17.5, 102.15, 17, 102,
                16.5, 101.95, 16.1, 101.8, 15.7, 101.75, 15.3, 101.55, 14.9, 101.4, 14.6, 101.2, 14.5, 101).spots()),
                new Border("khorat south", Follows.FOOT, 0, new Line(14.5, 101, 14.3, 101.2, 14.15, 101.6,
                14.1, 102, 14.15, 102.5, 14.2, 102.9, 14.3, 103.4, 14.35, 104, 14.3, 104.5, 14.25, 105, 14.2, 105.4,
                14.1, 105.8, 14.3, 106.2, 14.3, 106.6).spots()),
                new Border("bang pakong", Follows.GRADUAL, 40, new Line(13.35, 100.9, 13.5, 101.1, 13.7, 101.4,
                13.8, 101.8, 14.1, 102).spots()),
                new Border("sa kaeo", Follows.GRADUAL, 40, new Line(14.15, 102.5, 13.7, 102.4, 13.3, 102.35,
                13.1, 102.3).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("banthat", Follows.GRADUAL, 20, new Line(13.1, 102.3, 12.8, 102.45, 12.4, 102.75,
                12, 102.8, 11.6, 102.8).spots()),
                new Border("cardamom foot", Follows.FOOT, 0, new Line(13.1, 102.3, 13, 102.6, 12.75, 102.95,
                12.5, 103.5, 12.35, 103.9, 12.2, 104.3, 11.9, 104.4, 11.55, 104.3, 11.2, 104.3, 10.85, 104.2,
                10.65, 104.05, 10.45, 103.95).spots()),
                new Border("delta of the mekong", Follows.GRADUAL, 60, new Line(10.3, 104.3, 10.6, 104.7,
                10.95, 105, 11, 105.5, 11.15, 106).spots()),
                new Border("delta east", Follows.GRADUAL, 40, new Line(11.15, 106, 10.9, 106.35, 10.75, 106.6,
                10.55, 106.85, 10.3, 106.95).spots()),
                new Border("terraces north", Follows.GRADUAL, 60, new Line(11.15, 106, 11.6, 106.2, 11.9, 106.5,
                12, 106.8).spots()),
                new Border("highlands west", Follows.GRADUAL, 60, new Line(12, 106.8, 12.4, 106.8, 13, 106.9,
                13.5, 106.8, 14, 106.7, 14.3, 106.6).spots()),
                new Border("highlands south", Follows.FOOT, 0, new Line(12, 106.8, 11.7, 107.2, 11.5, 107.6,
                11.25, 107.75, 11.2, 108.1, 11.35, 108.4, 11.5, 108.6).spots()),
                new Border("phan rang", Follows.GRADUAL, 30, new Line(11.5, 108.6, 11.3, 108.75,
                11.1, 108.95).spots()),
                new Border("coast foot south", Follows.FOOT, 0, new Line(11.5, 108.6, 11.8, 108.85, 12.2, 108.9,
                12.6, 108.95, 13, 108.95, 13.3, 108.85, 13.8, 108.75, 14.2, 108.7, 14.7, 108.7,
                15.1, 108.5).spots()),
                new Border("coast foot", Follows.FOOT, 0, new Line(15.1, 108.5, 15.5, 108.2, 15.8, 107.95,
                16, 107.9, 16.3, 107.5, 16.7, 107.05, 17.1, 106.75, 17.5, 106.45, 17.9, 106.1, 18.3, 105.7,
                18.6, 105.3, 18.9, 105.2, 19.3, 105.3, 19.7, 105.35, 20, 105.55).spots()),
                new Border("kontum north", Follows.GRADUAL, 60, new Line(15.1, 108.5, 15.1, 107.9, 14.9, 107.4,
                14.6, 106.95, 14.3, 106.6).spots()),
                new Border("annamite foot", Follows.FOOT, 0, new Line(14.3, 106.6, 14.6, 106.3, 14.85, 106.05,
                15.1, 105.95, 15.5, 106.1, 15.8, 106.4, 16.1, 106.4, 16.6, 106.1, 17, 105.6, 17.4, 105.1,
                17.8, 104.7, 18.1, 104.3, 18.3, 103.9, 18.5, 103.4, 18.6, 102.9, 18.5, 102.4, 18.2, 102.1,
                18.05, 102.1).spots()));
    }

    private List<Border> fourth() {
        return List.of(
                new Border("xiangkhoang south", Follows.GRADUAL, 60, new Line(18.3, 103.9, 18.7, 104, 19.1, 104.3,
                19.3, 104.8, 19.3, 105.3).spots()),
                new Border("laos northeast", Follows.GRADUAL, 60, new Line(22.5, 101.9, 22.1, 102.4, 21.6, 102.75,
                21.2, 102.85, 20.9, 103.2, 20.8, 103.8, 20.5, 104.4, 20.2, 104.9, 19.7, 105.35).spots()),
                new Border("red delta", Follows.FOOT, 0, new Line(20, 105.55, 20.3, 105.65, 20.6, 105.6,
                20.85, 105.4, 21.1, 105.35, 21.3, 105.5).spots()),
                new Border("ma delta", Follows.GRADUAL, 30, new Line(20, 105.55, 20.05, 105.8,
                19.95, 106.1).spots()),
                new Border("three pagodas", Follows.GRADUAL, 60, new Line(15.5, 98.1, 15.3, 98.5, 15.2, 99,
                15.2, 99.6).spots()),
                new Border("kra", Follows.GRADUAL, 40, new Line(9.85, 98.45, 10.3, 98.75, 10.6, 98.95, 10.75, 99.2,
                10.8, 99.55).spots()),
                new Border("kedah", Follows.GRADUAL, 60, new Line(6.45, 99.95, 6.65, 100.25, 6.45, 100.75).spots()),
                new Border("kelantan", Follows.GRADUAL, 60, new Line(6.45, 100.75, 5.95, 101, 5.8, 101.3,
                5.9, 101.8).spots()),
                new Border("kelantan coast", Follows.GRADUAL, 40, new Line(5.9, 101.8, 6.2, 102.05,
                6.4, 102.2).spots()),
                new Border("titiwangsa west", Follows.FOOT, 0, new Line(6.45, 100.75, 6, 100.7, 5.6, 100.8,
                5.2, 100.85, 4.8, 100.85, 4.6, 101.2, 4.2, 101.35, 3.8, 101.5, 3.4, 101.7, 3.1, 101.8, 2.8, 102,
                2.5, 102.25).spots()),
                new Border("titiwangsa east", Follows.FOOT, 0, new Line(2.5, 102.25, 2.85, 102.3, 3.3, 102.05,
                3.8, 102, 3.85, 102.4, 4, 102.8, 4, 103.1, 4.5, 103.15, 5, 102.95, 5.4, 102.6, 5.6, 102.3,
                5.5, 102.1, 5.7, 101.9, 5.9, 101.8).spots()),
                new Border("malacca", Follows.GRADUAL, 60, new Line(2.5, 102.25, 2.25, 102.6, 2, 102.8,
                1.75, 102.7).spots()));
    }
}
