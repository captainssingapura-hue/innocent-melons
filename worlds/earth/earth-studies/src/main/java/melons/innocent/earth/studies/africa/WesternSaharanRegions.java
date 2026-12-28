package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the western Sahara and the Canary Islands. Ground, warmth, rain and ice are from general
 * knowledge, and rough.
 */
record WesternSaharanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Great Western Erg and the Mzab", "in common use",
                        new Line(31.5, 1).spots(),
                        "wind-blown sand; limestone in the east",
                        new Climate(10, 13.5, 34, 60),
                        "none",
                        List.of("seas of sand", "flat tops with cliffs round them"),
                        List.of("deep gorges", "dry valleys"), 0xdac9a5),
                new Region("Great Eastern Erg and the salt lakes", "in common use",
                        new Line(31.5, 7).spots(),
                        "wind-blown sand; clay and salt",
                        new Climate(10.5, 13.5, 34, 60),
                        "none",
                        List.of("seas of sand", "salt flats and lakes"),
                        List.of("flat tops with cliffs round them", "land under the level of the sea"), 0xd5b598),
                new Region("Tablelands of the Tademait", "in common use",
                        new Line(28.5, 2.3).spots(),
                        "flat limestone",
                        new Climate(13, 16, 37, 20),
                        "none",
                        List.of("plains of bare rock and stones", "flat tops with cliffs round them"),
                        List.of("salt flats and lakes"), 0xd8bda0),
                new Region("Stone plains of Tindouf and the Draa", "in common use",
                        new Line(28.3, -7).spots(),
                        "flat limestone and sandstone",
                        new Climate(12.5, 15, 35, 40),
                        "none",
                        List.of("plains of bare rock and stones", "long ridges with one steep side"),
                        List.of("seas of sand", "salt flats and lakes"), 0xcabe9c),
                new Region("Old rock of the Reguibat", "the Eglab and the shield in common use",
                        new Line(25, -9).spots(),
                        "granite and changed rock",
                        new Climate(15.5, 20.5, 33, 30),
                        "none",
                        List.of("flat plain", "hills standing alone"),
                        List.of("plains of bare rock and stones", "dunes", "salt flats and lakes"), 0xd3a893),
                new Region("Tablelands of the Adrar and the Tagant", "in common use",
                        new Line(19.5, -11.5).spots(),
                        "flat sandstone",
                        new Climate(20, 23.5, 33.5, 110),
                        "none",
                        List.of("flat tops with cliffs round them", "dunes"),
                        List.of("a great round hollow of worn rings", "deep gorges"), 0xdacba3));
    }

    private List<Region> second() {
        return List.of(
                new Region("Coast sands of Mauritania", "in common use",
                        new Line(18.8, -15.2).spots(),
                        "wind-blown sand",
                        new Climate(20, 24, 29.5, 100),
                        "none",
                        List.of("seas of sand", "flat plain"),
                        List.of("salt flats and lakes", "beaches and sandbars"), 0xd4b697),
                new Region("Sands of the Djouf and the Azawad", "in common use",
                        new Line(21, -5).spots(),
                        "wind-blown sand over flat old rock",
                        new Climate(17, 22.5, 36, 40),
                        "none",
                        List.of("seas of sand", "flat plain"),
                        List.of("salt flats and lakes", "old river beds"), 0xd8be9f),
                new Region("Tanezrouft", "in common use",
                        new Line(24, 0.5).spots(),
                        "flat sandstone and limestone under gravel",
                        new Climate(14.5, 19.5, 38, 15),
                        "none",
                        List.of("plains of bare rock and stones"),
                        List.of("dunes"), 0xded0ad),
                new Region("Tassili round the Ahaggar", "in common use",
                        new Line(26.4, 6).spots(),
                        "flat sandstone",
                        new Climate(12.5, 16, 33, 25),
                        "none",
                        List.of("flat tops with cliffs round them", "deep gorges"),
                        List.of("towers and walls of sandstone", "dunes"), 0xbd9885),
                new Region("Ahaggar", "in common use",
                        new Line(23, 6).spots(),
                        "very old rock, granite and young lavas",
                        new Climate(12, 17, 28, 50),
                        "none",
                        List.of("broad rounded ridges", "volcanic cone"),
                        List.of("necks of old volcanoes", "hills standing alone"), 0xc6b696),
                new Region("Adrar of the Ifoghas", "in common use",
                        new Line(19, 1.6).spots(),
                        "granite and very old rock",
                        new Climate(19.5, 22.5, 35, 120),
                        "none",
                        List.of("low rounded hills", "hills standing alone"),
                        List.of("dry valleys", "dunes"), 0xd4b796));
    }

    private List<Region> third() {
        return List.of(
                new Region("Plain of the Azawagh and the Talak", "in common use",
                        new Line(18.3, 5.3).spots(),
                        "clay, sand and sandstone",
                        new Climate(19.5, 22.5, 33.5, 150),
                        "none",
                        List.of("flat plain", "old river beds"),
                        List.of("dunes", "long ridges with one steep side"), 0xd6c39b),
                new Region("Air", "in common use",
                        new Line(18.5, 8.5).spots(),
                        "granite, very old rock and young lavas",
                        new Climate(17, 20.5, 30, 100),
                        "none",
                        List.of("broad rounded ridges", "volcanic cone"),
                        List.of("rings of granite", "dry valleys"), 0xc9c09a),
                new Region("Tenere", "in common use",
                        new Line(18.5, 12).spots(),
                        "wind-blown sand and gravel",
                        new Climate(15.5, 21, 34, 20),
                        "none",
                        List.of("seas of sand", "plains of bare rock and stones"),
                        List.of("salt flats and lakes"), 0xd3a893),
                new Region("Canary Islands", "in common use",
                        new Line(28.3, -16.6, 28, -15.6, 28.7, -17.9, 28.1, -17.2, 28.4, -14, 29.05, -13.65,
                                27.75, -18).spots(),
                        "young and old lavas",
                        new Climate(16, 18, 24, 300),
                        "none",
                        List.of("volcanic cone", "lava flows"),
                        List.of("deep gorges", "coastal cliffs", "lakes in fallen craters"), 0xd7d39c));
    }
}
