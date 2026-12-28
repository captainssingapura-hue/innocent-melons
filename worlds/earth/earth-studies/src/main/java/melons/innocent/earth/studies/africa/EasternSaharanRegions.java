package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the eastern Sahara. Ground, warmth, rain and ice are from general knowledge, and rough. */
record EasternSaharanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Coast plain of Tripoli", "the Jeffara in common use",
                        new Line(32.6, 12.3).spots(),
                        "sand and clay",
                        new Climate(12.5, 12.5, 28, 280),
                        "none",
                        List.of("flat plain", "dunes"),
                        List.of("salt flats and lakes", "beaches and sandbars"), 0xd4c997),
                new Region("Stone plateaus of Tripolitania", "the Hamada al-Hamra in common use",
                        new Line(30, 12.5).spots(),
                        "flat limestone; young lavas in the east",
                        new Climate(10, 13, 32, 80),
                        "none",
                        List.of("plains of bare rock and stones", "flat tops with cliffs round them"),
                        List.of("volcanic cone", "dry valleys"), 0xddd2ab),
                new Region("Sands and scarps of the Fezzan", "in common use",
                        new Line(26, 13).spots(),
                        "wind-blown sand and sandstone",
                        new Climate(12, 17, 35, 15),
                        "none",
                        List.of("seas of sand", "flat tops with cliffs round them"),
                        List.of("dry valleys", "salt flats and lakes"), 0xd3a894),
                new Region("Plain of the Sirte and the black Haruj", "in common use",
                        new Line(28.5, 17.5).spots(),
                        "limestone, gravel and young lavas",
                        new Climate(12, 14, 33, 50),
                        "none",
                        List.of("plains of bare rock and stones", "lava flows"),
                        List.of("salt flats and lakes", "volcanic cone"), 0xdac8a5),
                new Region("Cyrenaica and Marmarica", "in common use",
                        new Line(32, 21.7).spots(),
                        "flat limestone",
                        new Climate(11.5, 12.5, 26, 250),
                        "none",
                        List.of("flat tops with cliffs round them", "long scarps in steps"),
                        List.of("caves and sinkholes", "salt flats and lakes"), 0xd2be91),
                new Region("Sand seas of Calanshio, Rebiana and Egypt", "in common use",
                        new Line(27.5, 23, 25, 21).spots(),
                        "wind-blown sand",
                        new Climate(12.5, 15.5, 33.5, 5),
                        "none",
                        List.of("seas of sand"),
                        List.of("plains of bare rock and stones"), 0xd8bda1));
    }

    private List<Region> second() {
        return List.of(
                new Region("Tibesti", "in common use",
                        new Line(21, 17.5).spots(),
                        "young lavas over very old rock and sandstone",
                        new Climate(9, 13, 26, 60),
                        "none",
                        List.of("volcanic cone", "broad rounded ridges"),
                        List.of("lakes in fallen craters", "hot springs", "deep gorges"), 0xc9bf9b),
                new Region("Low sands of the Bodele and Djurab", "in common use",
                        new Line(17.5, 17.5).spots(),
                        "sand and white lake dust",
                        new Climate(17, 23, 34, 30),
                        "none",
                        List.of("seas of sand", "salt flats and lakes"),
                        List.of("old lake beds", "ridges cut by the wind"), 0xd3a893),
                new Region("Tablelands of Ennedi and Erdi", "in common use",
                        new Line(17.5, 22.6).spots(),
                        "flat sandstone",
                        new Climate(18, 22, 31, 80),
                        "none",
                        List.of("flat tops with cliffs round them", "deep gorges"),
                        List.of("towers and walls of sandstone"), 0xc6b795),
                new Region("Sandstone desert from the Gilf Kebir to the Nile", "in common use",
                        new Line(22, 27, 18.5, 27).spots(),
                        "sandstone and wind-blown sand",
                        new Climate(14.5, 22.5, 32.5, 3),
                        "none",
                        List.of("plains of bare rock and stones", "flat tops with cliffs round them"),
                        List.of("dunes", "old lava hills"), 0xd6b29a),
                new Region("Limestone desert and hollows of Egypt", "the Western Desert in common use",
                        new Line(27.8, 28.7).spots(),
                        "flat limestone and chalk",
                        new Climate(12.5, 14.5, 31, 5),
                        "none",
                        List.of("flat tops with cliffs round them", "wide hollows cut by the wind"),
                        List.of("white towers of chalk", "salt flats and lakes", "land under the level of the "
                                + "sea"), 0xd8bda1),
                new Region("Valley and delta of the Nile", "in common use",
                        new Line(30.8, 31).spots(),
                        "river silt",
                        new Climate(13.5, 16, 29, 30),
                        "none",
                        List.of("flat plain", "river delta"),
                        List.of("lagoons behind sandbars"), 0xddd0ac));
    }

    private List<Region> third() {
        return List.of(
                new Region("Red Sea hills", "in common use",
                        new Line(26.5, 33.5, 21, 35.8).spots(),
                        "granite and very old rock; limestone at the coast",
                        new Climate(14, 22, 31.5, 20),
                        "none",
                        List.of("broad rounded ridges", "ridges and valleys"),
                        List.of("dry valleys", "coral reefs"), 0xbd9785),
                new Region("Sinai", "in common use",
                        new Line(29.3, 33.7).spots(),
                        "flat limestone in the north; granite in the south",
                        new Climate(9, 13, 27, 50),
                        "none",
                        List.of("flat tops with cliffs round them", "sharp ridges and deep valleys"),
                        List.of("dry valleys", "dunes", "coral reefs"), 0xc6b696),
                new Region("Nubian Desert and the Bayuda", "in common use",
                        new Line(20.5, 32.5).spots(),
                        "sandstone and very old rock",
                        new Climate(17, 22.5, 34.5, 20),
                        "none",
                        List.of("plains of bare rock and stones", "hills standing alone"),
                        List.of("volcanic cone", "dunes"), 0xd6b39a));
    }
}
