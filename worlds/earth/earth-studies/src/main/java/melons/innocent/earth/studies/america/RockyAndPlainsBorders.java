package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the plateaus, the Rocky Mountains and the Great Plains is divided by: drawn from general knowledge,
 * good to some 20 to 60 km.
 */
record RockyAndPlainsBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("north of the plains", Follows.EDGE, 0, new Line(49, -103.6, 49, -113.6,
                49, -115.2).spots()),
                new Border("plains east", Follows.EDGE, 0, new Line(49, -103.6, 47.8, -100.8, 46, -99.3, 44, -98.9,
                42.8, -98, 41.2, -97.9, 40, -98.1, 38.7, -97.9, 37.5, -98.6, 36, -99.4, 34, -99.8, 32.5, -99.6,
                31.3, -98.6, 30.3, -97.9, 29.5, -98.5, 29.3, -100, 29.35, -101).spots()),
                new Border("rio grande", Follows.EDGE, 0, new Line(29.35, -101, 29.8, -102.3, 29.43, -102.72,
                29.1, -103.1, 29.7, -104.5).spots()),
                new Border("rockies front", Follows.FOOT, 0, new Line(49, -113.6, 48.2, -112.8, 47.96, -112.66,
                47.2, -112.2, 46.4, -111.6, 45.9, -110.6, 45.5, -109.7, 45, -109.4, 44.4, -109.3,
                43.7, -109).spots()),
                new Border("yellowstone west", Follows.GRADUAL, 40, new Line(46.4, -111.6, 45.4, -112, 44.5, -111.6,
                43.7, -111.4, 42.6, -112.4).spots()),
                new Border("bitterroot south", Follows.FOOT, 0, new Line(43.7, -115.9, 43.6, -114.3, 43.9, -113,
                44.5, -111.6).spots()),
                new Border("wyoming north", Follows.FOOT, 0, new Line(43.7, -109, 43, -109.6, 42.5, -109,
                42.8, -108.2).spots()),
                new Border("bighorn basin", Follows.GRADUAL, 40, new Line(42.8, -108.2, 43.2, -107.6).spots()),
                new Border("bighorn south", Follows.FOOT, 0, new Line(43.7, -109, 43.5, -108.2,
                43.2, -107.6).spots()),
                new Border("bighorn east", Follows.FOOT, 0, new Line(45, -109.4, 45.6, -108, 45.2, -107.4,
                44.4, -106.9, 43.6, -106.8, 43.2, -107.6).spots()),
                new Border("laramie north", Follows.GRADUAL, 40, new Line(43.2, -107.6, 42.9, -106.6,
                42.7, -105.4).spots()),
                new Border("wyoming south", Follows.FOOT, 0, new Line(41.5, -111.9, 41.2, -110.9, 41, -109.6,
                40.9, -108.6, 40.7, -107.4, 41.1, -106.9, 41.8, -106.8, 42.5, -106.5, 42.7, -105.4).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("wyoming west", Follows.GRADUAL, 40, new Line(42.5, -109, 43, -110.2, 42.2, -110.8,
                41.2, -110.9).spots()),
                new Border("southern rockies east", Follows.FOOT, 0, new Line(42.7, -105.4, 41.7, -105.2,
                40.6, -105.2, 39.7, -105.3, 38.7, -104.9, 37.9, -104.9, 37, -105, 36, -105.3, 35.6, -105.6,
                35.6, -106.2).spots()),
                new Border("southern rockies west", Follows.FOOT, 0, new Line(40.7, -107.4, 40, -107.4,
                39.4, -107.3, 38.7, -107.6, 38, -107.9, 37.4, -108, 37.1, -107, 36.2, -106.8, 35.4, -107).spots()),
                new Border("uinta south", Follows.FOOT, 0, new Line(40.4, -111.7, 40.4, -110.6, 40.5, -109.4,
                40.9, -108.6).spots()),
                new Border("canyon lands south", Follows.GRADUAL, 60, new Line(37.3, -113.8, 37.3, -112, 37, -110.5,
                37.2, -109, 37.4, -108).spots()),
                new Border("black hills west", Follows.FOOT, 0, new Line(44.9, -104.1, 44.2, -104.5, 43.5, -104.1,
                43.3, -103.6).spots()),
                new Border("black hills east", Follows.FOOT, 0, new Line(44.9, -104.1, 44.7, -103.5, 44, -103.2,
                43.3, -103.6).spots()),
                new Border("missouri north", Follows.GRADUAL, 60, new Line(47.96, -112.66, 48, -110, 47.9, -107,
                47.8, -104.5, 47, -102, 45.5, -100.6, 44, -100.3, 42.9, -99, 42.8, -98).spots()),
                new Border("pine ridge", Follows.FOOT, 0, new Line(42.7, -105.4, 42.8, -104.2, 42.9, -103,
                43, -101.5, 42.9, -99).spots()),
                new Border("high plains west", Follows.FOOT, 0, new Line(42.8, -104.2, 41.9, -104.4, 41, -104.4,
                40.2, -103.4, 39.2, -103.2, 38.2, -102.8, 37.4, -103, 36.6, -103.6, 35.6, -104, 35.2, -103.3,
                34.4, -103.9, 33.4, -103.8, 32.4, -103.6, 31.9, -103).spots()),
                new Border("pecos south", Follows.GRADUAL, 60, new Line(31.9, -103, 31.2, -102.8,
                30.4, -103.6).spots()),
                new Border("high plains east", Follows.FOOT, 0, new Line(42.8, -98, 41, -98.6, 39.7, -100,
                38.5, -100.3, 37.2, -100.3, 36, -100.3, 35, -101, 34, -101, 33, -101.2, 32.4, -101.3, 31.7, -101.6,
                31.9, -103).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("edwards north", Follows.GRADUAL, 60, new Line(31.7, -101.6, 31.6, -100,
                31.3, -98.6).spots()));
    }
}
