package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The lines South China is divided by: drawn from general knowledge, good to some 20 to 40 km. */
record SouthChinaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("north", Follows.EDGE, 0, new Line(34.4, 104.3, 34.5, 105.9,
                34.25, 107.1, 34, 108.9, 34.45, 110.1, 34.4, 110.9, 34.2, 112.3, 33.6, 113.3,
                32.5, 113.4, 32.4, 114.1, 32.5, 115, 32.55, 116.2, 32.7, 117, 33, 117.5,
                33.2, 118.4, 33.7, 119.5, 34.1, 120.3, 34.4, 121).spots()),
                new Border("qinling west", Follows.GRADUAL, 60, new Line(34.4, 104.3,
                33.4, 104.5, 32.7, 104.9, 32.45, 105.8).spots()),
                new Border("basin north", Follows.FOOT, 0, new Line(32.45, 105.8, 32.1, 106.9,
                31.6, 107.8, 31.35, 108.5, 31.1, 109.4).spots()),
                new Border("gorges", Follows.RIVER, 0, new Line(31.1, 109.4, 31.05, 110.3,
                30.85, 111.2).spots()),
                new Border("daba east", Follows.FOOT, 0, new Line(30.85, 111.2, 31.9, 111.7,
                32.6, 111.6, 33.1, 112, 33.4, 113, 33.6, 113.3).spots()),
                new Border("dabie north", Follows.FOOT, 0, new Line(32.5, 113.4, 32.05, 114.1,
                31.85, 115, 31.9, 116, 31.6, 116.8, 31.2, 117.3).spots()),
                new Border("dabie south", Follows.FOOT, 0, new Line(32.5, 113.4, 31.9, 112.8,
                31.4, 112.9, 31.15, 114.2, 30.65, 115, 30.1, 115.7, 30.4, 116.4, 30.75, 117,
                31.2, 117.3).spots()),
                new Border("anqing", Follows.GRADUAL, 40, new Line(30.75, 117, 30.55, 117.5).spots()),
                new Border("lower south", Follows.FOOT, 0, new Line(30.55, 117.5, 30.75, 118,
                30.8, 118.8, 30.8, 119.3, 30.7, 119.8, 30.2, 120, 29.95, 120.6, 29.9, 121.3,
                29.7, 121.6, 29.7, 122, 29.7, 122.4).spots()),
                new Border("poyang east", Follows.FOOT, 0, new Line(30.55, 117.5, 30, 116.9,
                29.3, 117, 28.9, 117).spots()),
                new Border("wuyi west", Follows.FOOT, 0, new Line(28.9, 117, 28.4, 117.4,
                27.9, 117, 27.4, 116.7, 26.6, 116.3, 25.9, 115.95, 25, 115.9).spots()),
                new Border("fujian south", Follows.GRADUAL, 80, new Line(25, 115.9, 24.7, 116.7,
                25.2, 117.4, 25.8, 118.6, 26.25, 119.4, 26.35, 120, 26.35, 120.5).spots()),
                new Border("plain west", Follows.FOOT, 0, new Line(30.85, 111.2, 30.2, 111.5,
                29.6, 111.4, 29, 111.4, 28.5, 112).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("plain south", Follows.FOOT, 0, new Line(28.5, 112, 28.4, 113,
                28.8, 113.2, 29.4, 113.4, 29.8, 114.2, 29.8, 115.1, 29.6, 115.6, 29.2, 115.7,
                28.5, 115.6, 28.1, 116.1, 28.4, 116.8, 28.9, 117).spots()),
                new Border("xuefeng east", Follows.FOOT, 0, new Line(28.5, 112, 28.2, 111.5,
                27.7, 111.6, 27.1, 111, 26.6, 110.7, 26.2, 110.7).spots()),
                new Border("nanling north", Follows.FOOT, 0, new Line(26.2, 110.7, 26.1, 111.6,
                26, 112.9, 25.9, 114.2, 25.5, 114.9, 25, 115.9).spots()),
                new Border("nanling south", Follows.FOOT, 0, new Line(25, 115.9, 24.4, 115,
                24.3, 113.4, 24.4, 112.3, 24.6, 111.6, 24.9, 111).spots()),
                new Border("nanling west", Follows.FOOT, 0, new Line(24.9, 111, 25.4, 110.95,
                25.6, 110.7, 26.2, 110.7).spots()),
                new Border("guangxi north", Follows.FOOT, 0, new Line(25.6, 110.7, 25.3, 110,
                25.1, 109.4, 24.9, 108.9, 24.7, 108.6, 24.6, 108.2).spots()),
                new Border("guangxi west", Follows.GRADUAL, 40, new Line(24.6, 108.2,
                23.9, 108.2, 23.6, 108.3, 23.2, 108, 23.1, 107.7, 22.6, 107, 22.1, 106.7).spots()),
                new Border("guangxi south", Follows.FOOT, 0, new Line(22.1, 106.7, 22.2, 107.8,
                22.55, 108.4, 22.7, 109.2, 22.95, 109.6, 23.3, 109.95, 23.65, 109.75,
                24.2, 109.9, 24.3, 110.3, 24.5, 110.75, 24.9, 111).spots()),
                new Border("shiwan", Follows.FOOT, 0, new Line(22.1, 106.7, 21.7, 107.4,
                21.5, 108, 21.2, 108.1).spots()),
                new Border("slope south", Follows.GRADUAL, 60, new Line(22.9, 104.8,
                22.6, 105.3, 22.3, 106, 22.1, 106.7).spots()),
                new Border("vietnam", Follows.EDGE, 0, new Line(22.9, 104.8, 22, 104.9,
                21.3, 105.5, 20.95, 106, 20.7, 106.6, 20.4, 107).spots()),
                new Border("slope north", Follows.GRADUAL, 60, new Line(24.9, 108.9,
                25.4, 108.7, 25.65, 107.9, 25.6, 106.7, 25.75, 106.1, 25.5, 105.2, 25, 104.6).spots()),
                new Border("slope west", Follows.GRADUAL, 60, new Line(25, 104.6, 24.1, 104.2,
                23.3, 104.3, 22.9, 104.8).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("guizhou east", Follows.GRADUAL, 80, new Line(29.4, 107.5, 28, 108.2,
                27.1, 108.1, 26.6, 108, 25.9, 108.6, 25.4, 108.7).spots()),
                new Border("guizhou west", Follows.GRADUAL, 60, new Line(28.55, 104.3,
                27.8, 104.2, 26.9, 103.9, 26.2, 104.2, 25.7, 104.6, 25, 104.6).spots()),
                new Border("basin east", Follows.FOOT, 0, new Line(31.1, 109.4, 30.7, 108.7,
                30.1, 107.9, 29.4, 107.5).spots()),
                new Border("basin south", Follows.FOOT, 0, new Line(29.4, 107.5, 29, 106.9,
                28.7, 106.2, 28.15, 105.4, 28.55, 104.3).spots()),
                new Border("basin west south", Follows.FOOT, 0, new Line(28.55, 104.3,
                29, 103.7, 29.5, 103.35, 30, 103).spots()),
                new Border("longmen", Follows.FOOT, 0, new Line(30, 103, 31, 103.6,
                31.85, 104.7, 32.45, 105.8).spots()),
                new Border("yunnan east", Follows.GRADUAL, 60, new Line(26.9, 103.9,
                26.2, 103.1, 25.3, 103, 24.9, 103, 24.5, 102.95, 23.6, 102.6, 23.2, 102.8).spots()),
                new Border("red lower", Follows.RIVER, 0, new Line(23.2, 102.8, 22.8, 103.4,
                22.5, 104, 22.9, 104.8).spots()),
                new Border("red upper", Follows.RIVER, 0, new Line(25.7, 99.95, 25.1, 100.2,
                24.9, 100.6, 24.5, 101.2, 24, 101.9, 23.6, 102.1, 23.2, 102.8).spots()),
                new Border("hengduan east", Follows.FOOT, 0, new Line(30, 103, 29.2, 102.3,
                28.5, 101.9, 27.6, 101.2, 27.1, 100.3, 26.5, 99.9, 25.7, 99.95).spots()),
                new Border("hengduan south", Follows.GRADUAL, 60, new Line(25.7, 99.95,
                26.1, 99.3, 26, 98.8, 26, 98.5).spots()),
                new Border("hengduan west", Follows.EDGE, 0, new Line(26, 98.5, 27.6, 98.7,
                28.2, 98, 29.5, 97.8, 31.5, 98.5, 32.8, 100, 33.8, 102, 34.4, 104.3).spots()),
                new Border("yunnan west", Follows.EDGE, 0, new Line(26, 98.5, 25.2, 98,
                24, 97.7, 23.9, 98.8, 23.1, 99.2, 22.3, 99.3).spots()));
    }

    private List<Border> fourth() {
        return List.of(
                new Border("valleys north", Follows.GRADUAL, 60, new Line(22.3, 99.3,
                22.5, 100.2, 22.6, 101, 22.5, 101.9).spots()),
                new Border("valleys south", Follows.EDGE, 0, new Line(22.3, 99.3, 21.9, 99.9,
                21.5, 100.3, 21.6, 101.1, 21.2, 101.3, 21.2, 101.8, 22.1, 101.7, 22.5, 101.9).spots()),
                new Border("yunnan south", Follows.EDGE, 0, new Line(22.5, 101.9, 22.7, 102.5,
                22.5, 103, 22.7, 103.6, 22.5, 104).spots()),
                new Border("leizhou", Follows.LAVAS, 0, new Line(21.2, 109.4, 21.5, 109.9,
                21.45, 110.5, 21.1, 111).spots()),
                new Border("hainan", Follows.LAVAS, 0, new Line(19.6, 108.6, 19.5, 109.4,
                19.35, 110.1, 19.2, 110.5, 19.05, 111).spots()));
    }
}
