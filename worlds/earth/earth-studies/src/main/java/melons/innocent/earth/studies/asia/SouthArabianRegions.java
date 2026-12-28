package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the south of Arabia. Ground, warmth, rain and ice are from general knowledge, and rough. */
record SouthArabianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Coastal plain of the Red Sea", "the coastal plains of the map, as Tihama",
                        new Line(22, 39.2, 17.3, 42.4, 12.9, 44.6, 16.758, 41.942, 25.642, 36.558).spots(),
                        "gravel, sand and salt clay",
                        new Climate(18, 25.5, 32, 90),
                        "none",
                        List.of("gravel plain", "flat plain"),
                        List.of("coral reefs", "dunes", "salt lakes"), 0xd5b697),
                new Region("Scarp mountains of Hejaz, Asir and Yemen", "the scarp mountains of the map",
                        new Line(26.9, 37, 21, 40.9, 15.3, 44.1).spots(),
                        "granite and changed rock; old lavas in Yemen",
                        new Climate(13, 14, 24, 280),
                        "none",
                        List.of("sharp ridges and deep valleys", "long cliff at the edge"),
                        List.of("high plateau", "lava flows", "river terraces"), 0xbfb588),
                new Region("Najd on the old rock", "the crystalline Najd of the map",
                        new Line(25, 41.5, 21, 43.4).spots(),
                        "granite and changed rock",
                        new Climate(13, 18, 34, 100),
                        "none",
                        List.of("high plain", "single low hills"),
                        List.of("lava flows", "gravel plain", "bare granite"), 0xdcd3aa),
                new Region("Scarps of Tuwayq", "the sedimentary Najd and Tuwayq of the map",
                        new Line(25.4, 45.6, 21.4, 45.9).spots(),
                        "limestone and sandstone in tilted layers",
                        new Climate(13, 18, 36, 90),
                        "none",
                        List.of("long ridges with one steep side"),
                        List.of("dunes", "caves and sinkholes"), 0xbc9a83),
                new Region("Dahna, Summan and the Gulf plains", "the Dahna of the map, with the plains east of it",
                        new Line(27.4, 46.4, 25.6, 51.3, 23.9, 53.2, 26.175, 50.508, 24.175, 53.775).spots(),
                        "sand, gravel and flat limestone",
                        new Climate(13, 18, 36, 85),
                        "none",
                        List.of("dunes", "gravel plain"),
                        List.of("salt flats", "caves and sinkholes"), 0xdacaa4),
                new Region("Rub al Khali", "the sand sea of the map",
                        new Line(20, 50.5).spots(),
                        "wind-blown sand over gravel and clay",
                        new Climate(18, 21, 35, 35),
                        "none",
                        List.of("dunes"),
                        List.of("salt flats", "gravel plain"), 0xd5b499));
    }

    private List<Region> second() {
        return List.of(
                new Region("Mountains of Oman", "the Oman Mountains of the map",
                        new Line(23.2, 57.5, 25.7, 56.15, 23.63, 57.79, 24.625, 56.442).spots(),
                        "dark deep-sea rock and limestone",
                        new Climate(17, 19, 32, 180),
                        "none",
                        List.of("sharp ridges and deep valleys", "ridges and valleys"),
                        List.of("deep gorges", "caves and sinkholes", "drowned valleys"), 0xc1b18c),
                new Region("Gravel plains and sands of Oman", "own",
                        new Line(20.8, 57.2, 20.342, 58.725).spots(),
                        "gravel, limestone and sand",
                        new Climate(20, 22, 31, 50),
                        "none",
                        List.of("gravel plain"),
                        List.of("dunes", "salt lakes"), 0xddd1ac),
                new Region("Hadramawt and Dhofar", "own; plateau of the south in the map",
                        new Line(15.6, 48.6, 17.2, 53.6).spots(),
                        "flat limestone cut by dry rivers",
                        new Climate(20, 23, 28, 110),
                        "none",
                        List.of("plateau cut by rivers", "flat tops with cliffs round them"),
                        List.of("deep gorges", "caves and sinkholes"), 0xd2ac90),
                new Region("Socotra", "own",
                        new Line(12.5, 54).spots(),
                        "limestone over granite",
                        new Climate(24, 25, 28, 230),
                        "none",
                        List.of("high plateau"),
                        List.of("caves and sinkholes", "bare granite", "dunes"), 0xd8d09f));
    }
}
