package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Line;

import java.util.List;
import java.util.stream.Stream;

/** The lines Mexico is divided by: drawn from general knowledge, good to some 20 to 60 km. */
record MexicanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("rio grande", Follows.EDGE, 0, new Line(25.95, -96.8, 26, -98, 26.5, -99.1, 27.5, -99.6,
                28.7, -100.5, 29.35, -101, 29.8, -102.3, 29.1, -103.1, 29.7, -104.5, 31.2, -106, 31.75, -106.6,
                31.4, -108.3, 31.35, -111, 32.5, -114.8, 32.55, -117.4).spots()),
                new Border("gulf head", Follows.GRADUAL, 40, new Line(32.5, -114.8, 31.6, -114.6).spots()),
                new Border("sierra madre occidental west", Follows.FOOT, 0, new Line(31.37, -110, 30.4, -109.8,
                29.3, -109.3, 28.2, -109, 27, -108.4, 26, -107.8, 25, -107, 24, -106.2, 23, -105.4, 22.2, -104.9,
                21.6, -104.6).spots()),
                new Border("sierra madre occidental east", Follows.FOOT, 0, new Line(31.37, -110, 31, -108.6,
                30, -107.9, 29, -107.2, 28, -106.4, 27, -105.9, 26, -105.4, 25, -104.9, 24, -104, 23, -103.3,
                22.2, -102.7, 21.5, -103).spots()),
                new Border("northern basins east", Follows.GRADUAL, 60, new Line(29.7, -104.5, 28.8, -103.6,
                27.9, -102.9, 26.8, -102.6, 25.9, -102.8, 25.3, -102.9).spots()),
                new Border("sierra madre oriental east", Follows.FOOT, 0, new Line(29.35, -101, 28.4, -101.6,
                27.3, -101, 26.4, -100.6, 25.7, -100.2, 24.9, -99.6, 23.9, -99.2, 23, -99, 22, -98.9, 21.3, -98.5,
                20.6, -97.9, 20, -97.2).spots()),
                new Border("sierra madre oriental west", Follows.FOOT, 0, new Line(25.3, -102.9, 24.9, -101.6,
                24.2, -100.8, 23.3, -100.4, 22.3, -100.2, 21.4, -99.8, 20.9, -99.4, 20.5, -98.6, 20, -97.2).spots()),
                new Border("central table north", Follows.GRADUAL, 60, new Line(25.3, -102.9, 24.7, -103.7,
                24, -104).spots()),
                new Border("volcanic belt north", Follows.FOOT, 0, new Line(20.6, -105.8, 21.1, -104.6, 21.5, -103,
                21, -102, 20.9, -101, 20.7, -100, 20.9, -99.4).spots()),
                new Border("nayarit", Follows.GRADUAL, 40, new Line(21.6, -104.6, 21.1, -104.6).spots()),
                new Border("yaqui", Follows.GRADUAL, 40, new Line(28.2, -109, 27.9, -110.2, 27.6, -111.3).spots()),
                new Border("azuero", Follows.GRADUAL, 40, new Line(8.8, -80.6, 8.3, -79.8).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("mazatlan", Follows.GRADUAL, 40, new Line(23, -105.4, 22.9, -106.4).spots()),
                new Border("gulf plain south", Follows.GRADUAL, 60, new Line(20, -97.2, 19.9, -96.3).spots()),
                new Border("volcanic belt east", Follows.FOOT, 0, new Line(20, -97.2, 19.4, -96.8, 18.9, -96.9,
                18.7, -97.2).spots()),
                new Border("volcanic belt south", Follows.FOOT, 0, new Line(20.6, -105.8, 20, -104.8, 19.3, -103.9,
                19, -102.8, 18.9, -101.6, 18.8, -100.4, 18.6, -99.4, 18.5, -98.4, 18.7, -97.2).spots()),
                new Border("sierra madre del sur east", Follows.FOOT, 0, new Line(18.7, -97.2, 18.1, -96.4,
                17.6, -95.8, 17, -95.3, 16.6, -94.8, 16.1, -94.6).spots()),
                new Border("chiapas west", Follows.GRADUAL, 40, new Line(17, -95.3, 17.2, -94.3,
                17.4, -93.4).spots()),
                new Border("chiapas north", Follows.FOOT, 0, new Line(17.4, -93.4, 17.5, -92.5, 17.2, -91.7,
                16.6, -91, 15.9, -90.7, 15.7, -89.8, 15.6, -89).spots()),
                new Border("yucatan west", Follows.GRADUAL, 60, new Line(18.7, -91.8, 18, -91.3, 17.4, -91.3,
                17.2, -91.7).spots()));
    }
}
