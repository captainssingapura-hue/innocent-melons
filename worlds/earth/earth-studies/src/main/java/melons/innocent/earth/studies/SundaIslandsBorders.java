package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the Sunda islands and the Moluccas is divided by: drawn from general knowledge, good to some 20 to 40
 * km.
 */
record SundaIslandsBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("barisan east", Follows.FOOT, 0, new Line(5.75, 95.65, 5.3, 96, 5.05, 96.7, 4.95, 97.2,
                4.6, 97.7, 4.1, 97.95, 3.6, 98.1, 3.3, 98.35, 3.05, 98.9, 2.9, 99.2, 2.5, 99.6, 2, 99.9, 1.5, 100.1,
                1, 100.35, 0.5, 100.6, 0.1, 100.8, -0.4, 101, -0.9, 101.3, -1.4, 101.7, -1.9, 102, -2.4, 102.3,
                -2.9, 102.8, -3.5, 103.1, -4, 103.7, -4.5, 104.2, -4.9, 104.7, -5.3, 105, -5.55, 105.2,
                -5.75, 105.35).spots()),
                new Border("toba west", Follows.LAVAS, 0, new Line(3.3, 98.35, 3.1, 98.2, 2.6, 98.3, 2.2, 98.6,
                1.95, 98.95, 2, 99.3, 2.5, 99.6).spots()),
                new Border("sumatra swamps", Follows.GRADUAL, 60, new Line(3.15, 99.8, 2.6, 100, 2.1, 100.4,
                1.6, 100.9, 1.2, 101.3, 0.8, 101.7, 0.3, 102.1, -0.3, 102.4, -0.9, 102.9, -1.3, 103.4, -1.7, 103.7,
                -2.3, 104.2, -2.8, 104.5, -3.1, 104.8, -3.4, 105.1, -4, 105.3, -4.6, 105.5, -5, 105.6,
                -5.1, 106).spots()),
                new Border("java plain west", Follows.FOOT, 0, new Line(-6.2, 105.75, -6.2, 106, -6.3, 106.3,
                -6.45, 106.6, -6.5, 106.9, -6.5, 107.3, -6.6, 107.7, -6.7, 108.1, -6.85, 108.4, -7, 108.7).spots()),
                new Border("java plain east", Follows.FOOT, 0, new Line(-7, 108.7, -7.05, 109.1, -7, 109.6, -7, 110,
                -7.05, 110.35, -7.05, 110.6).spots()),
                new Border("rembang west", Follows.GRADUAL, 30, new Line(-7.05, 110.6, -6.9, 110.95, -6.65, 111.12,
                -6.5, 111.2).spots()),
                new Border("kendeng", Follows.FOOT, 0, new Line(-7.05, 110.6, -7.25, 110.9, -7.35, 111.4,
                -7.4, 111.9, -7.45, 112.4, -7.35, 112.7, -7.35, 112.95).spots()),
                new Border("priangan east", Follows.GRADUAL, 60, new Line(-7, 108.7, -7.3, 108.6,
                -7.6, 108.7).spots()),
                new Border("pangandaran", Follows.GRADUAL, 30, new Line(-7.6, 108.7, -7.85, 108.85).spots()),
                new Border("jampang", Follows.GRADUAL, 30, new Line(-6.98, 106.35, -7.05, 106.7, -7.2, 107.1,
                -7.35, 107.5, -7.45, 107.9, -7.55, 108.2, -7.6, 108.7).spots()),
                new Border("sewu", Follows.FOOT, 0, new Line(-8.1, 110.2, -7.9, 110.45, -7.82, 110.7, -7.88, 111,
                -8.05, 111.3, -8.12, 111.7, -8.15, 112, -8.2, 112.3, -8.25, 112.7, -8.3, 113, -8.5, 113.25).spots()),
                new Border("bali strait", Follows.EDGE, 0, new Line(-7.9, 114.55, -8.15, 114.42,
                -8.5, 114.5).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("sarawak watershed", Follows.GRADUAL, 30, new Line(2.15, 109.6, 1.5, 109.9, 1, 110.4,
                0.95, 111, 1.05, 111.6, 1.3, 112).spots()),
                new Border("sarawak foot", Follows.FOOT, 0, new Line(1.3, 112, 1.9, 112.6, 2.4, 113.1, 2.9, 113.6,
                3.3, 114, 3.9, 114.4, 4.3, 114.7, 4.6, 115.2, 4.9, 115.4).spots()),
                new Border("crocker foot", Follows.FOOT, 0, new Line(4.9, 115.4, 5.2, 115.55, 5.5, 115.8, 5.8, 116,
                5.95, 115.95).spots()),
                new Border("padas", Follows.GRADUAL, 40, new Line(4.9, 115.4, 4.7, 115.8, 4.4, 116.2,
                4.3, 116.6).spots()),
                new Border("crocker east", Follows.GRADUAL, 60, new Line(4.3, 116.6, 4.9, 116.6, 5.4, 116.6,
                5.9, 116.95, 6.3, 117, 6.6, 117.1, 7.1, 117.2).spots()),
                new Border("sebuku", Follows.GRADUAL, 30, new Line(4.3, 116.6, 4.2, 117.1, 4.05, 117.5,
                3.95, 117.95).spots()),
                new Border("kapuas foot", Follows.FOOT, 0, new Line(1.3, 112, 1.25, 112.6, 1, 113.2, 0.6, 113.3,
                0.3, 113.1, -0.1, 112.9, -0.5, 112.6).spots()),
                new Border("schwaner", Follows.GRADUAL, 60, new Line(-0.5, 112.6, -0.8, 112.2, -1.1, 111.6,
                -1.5, 111.2, -2.1, 110.9, -2.7, 110.6, -3.2, 110.2).spots()),
                new Border("barito foot", Follows.FOOT, 0, new Line(-0.5, 112.6, -0.4, 113.1, -0.3, 113.7, 0, 114.2,
                0.1, 114.7).spots()),
                new Border("barito east", Follows.GRADUAL, 40, new Line(0.1, 114.7, -0.3, 115.2, -0.8, 115.5,
                -1.4, 115.75, -1.7, 115.9).spots()),
                new Border("mahakam foot", Follows.FOOT, 0, new Line(0.1, 114.7, 0.35, 115.2, 0.55, 115.7,
                0.9, 116.2).spots()),
                new Border("kayan foot", Follows.FOOT, 0, new Line(0.9, 116.2, 1.5, 116.5, 2.1, 116.7, 2.7, 116.8,
                3.2, 116.8, 3.5, 116.45, 3.8, 116.6, 4.3, 116.6).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("sangkulirang", Follows.GRADUAL, 60, new Line(0.9, 116.2, 0.8, 116.8, 0.85, 117.4,
                0.75, 118.1).spots()),
                new Border("meratus north", Follows.GRADUAL, 40, new Line(-1.7, 115.9, -1.75, 116.3,
                -1.72, 116.75).spots()),
                new Border("meratus west", Follows.FOOT, 0, new Line(-1.7, 115.9, -2.1, 115.65, -2.6, 115.45,
                -3, 115.3, -3.4, 115.05, -3.7, 114.9, -4, 114.75, -4.3, 114.6).spots()),
                new Border("celebes neck", Follows.GRADUAL, 40, new Line(0.1, 119.6, 0.15, 119.9,
                0.2, 120.2).spots()),
                new Border("poso east", Follows.GRADUAL, 40, new Line(-0.9, 121.2, -1.4, 121.3, -1.9, 121.3,
                -2.4, 121.2, -2.7, 121, -2.95, 120.85).spots()),
                new Border("celebes south", Follows.GRADUAL, 40, new Line(-3.6, 119.25, -3.45, 119.6, -3.4, 119.9,
                -3.25, 120.15, -3.3, 120.6).spots()));
    }
}
