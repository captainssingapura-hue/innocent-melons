package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the peninsula of India and Sri Lanka. Ground, warmth, rain and ice are from general knowledge,
 * and rough.
 */
record SouthAsianSouthRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Kutch and the Ranns", "textbooks of India",
                        new Line(23.4, 69.8).spots(),
                        "sandstone and lavas; salt mud in the Ranns",
                        new Climate(18, 20, 29.5, 370),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("salt flats under water in the rains"), 0xd5d69a),
                new Region("Saurashtra", "textbooks of India, as Kathiawar",
                        new Line(22, 70.8).spots(),
                        "old lavas; limestone at the coast",
                        new Climate(20, 21, 28, 620),
                        "none",
                        List.of("high plain", "low rounded hills"),
                        List.of("old lava mountains", "beaches and sandbars"), 0xc5cd84),
                new Region("Plain of Gujarat", "textbooks of India",
                        new Line(22.9, 72.7).spots(),
                        "river silt",
                        new Climate(20, 21, 29, 850),
                        "none",
                        List.of("flat plain"),
                        List.of("gullies in soft clay", "mud flats"), 0xaacc82),
                new Region("Malwa and Bundelkhand", "textbooks of India",
                        new Line(24.3, 77.5).spots(),
                        "old lavas in the west; sandstone and granite in the east",
                        new Climate(16, 18, 27, 950),
                        "none",
                        List.of("high plain", "flat tops with cliffs round them"),
                        List.of("gullies in soft clay", "deep gorges"), 0x9bd08b),
                new Region("Satpura, with the valleys of the Narmada and Tapi", "textbooks of India",
                        new Line(22, 78, 21.3, 75).spots(),
                        "old lavas; sandstone and granite in the east",
                        new Climate(18, 21, 27, 1100),
                        "none",
                        List.of("broad rounded ridges", "wide valleys"),
                        List.of("flat tops with cliffs round them", "deep gorges"), 0x83aa62),
                new Region("Lava plateau of the Deccan", "textbooks of India",
                        new Line(18.8, 75.6).spots(),
                        "lava flows one on another",
                        new Climate(21, 22, 26, 750),
                        "none",
                        List.of("lava plateau", "flat tops with cliffs round them"),
                        List.of("wide valleys"), 0xb2d08c));
    }

    private List<Region> second() {
        return List.of(
                new Region("Western Ghats", "textbooks of India",
                        new Line(17.5, 73.85, 13.9, 75.05, 11.4, 76.4, 9.8, 77.2).spots(),
                        "lavas in the north; granite and changed rock in the south",
                        new Climate(20, 22, 21, 3500),
                        "none",
                        List.of("sharp ridges and deep valleys", "long cliff at the edge"),
                        List.of("flat tops with cliffs round them", "red crust of iron"), 0x5fa85d),
                new Region("Konkan and Malabar coast", "textbooks of India",
                        new Line(18.2, 73.1, 9.5, 76.45).spots(),
                        "red crust of iron over lavas and granite; sand at the sea",
                        new Climate(23.5, 27, 27, 2800),
                        "none",
                        List.of("low rounded hills"),
                        List.of("lagoons behind sandbars", "beaches and sandbars", "coastal cliffs"), 0x6ec475),
                new Region("Plateau of Mysore", "textbooks of India",
                        new Line(13.6, 76.6).spots(),
                        "old granite and changed rock",
                        new Climate(22, 23, 24.5, 700),
                        "none",
                        List.of("high plain", "rounded domes of bare rock"),
                        List.of("low rounded hills", "river islands and falls"), 0xb4d394),
                new Region("Plateau of Telangana", "textbooks of India",
                        new Line(17.7, 78.8).spots(),
                        "old granite",
                        new Climate(21.5, 23, 27, 900),
                        "none",
                        List.of("high plain", "rounded domes of bare rock"),
                        List.of("single low hills", "shallow lakes"), 0xacc674),
                new Region("Ranges of Cuddapah and Nallamala", "textbooks of India",
                        new Line(14.8, 78.6).spots(),
                        "folded quartzite, shale and limestone; granite in the west",
                        new Climate(23.5, 25, 29, 720),
                        "none",
                        List.of("long parallel ridges", "high plain"),
                        List.of("caves and sinkholes", "deep gorges"), 0xa2ba80),
                new Region("Tamil uplands", "textbooks of India",
                        new Line(11.4, 77.9).spots(),
                        "granite and changed rock",
                        new Climate(22, 25, 28, 780),
                        "none",
                        List.of("high plain", "single low hills"),
                        List.of("bare granite", "steep single hills"), 0xb5ca7e));
    }

    private List<Region> third() {
        return List.of(
                new Region("Coromandel coast and the deltas", "textbooks of India",
                        new Line(16.3, 81, 11, 79.4, 20.25, 86.1, 18.35, 84.05).spots(),
                        "river silt and sand",
                        new Climate(23, 25.5, 30, 1000),
                        "none",
                        List.of("flat plain", "river delta"),
                        List.of("lagoons behind sandbars", "beaches and sandbars"), 0x99ca7d),
                new Region("Eastern Ghats and hills of Odisha", "textbooks of India",
                        new Line(19.7, 83.3).spots(),
                        "old changed rock and granite",
                        new Climate(18, 22, 26, 1400),
                        "none",
                        List.of("low rounded hills", "sharp ridges and deep valleys"),
                        List.of("deep gorges", "high plateau"), 0x6fb182),
                new Region("Baghelkhand and Chota Nagpur", "textbooks of India",
                        new Line(23.5, 84.2).spots(),
                        "old granite, sandstone and coal beds; iron crust on the tops",
                        new Climate(16, 18, 27, 1250),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("flat tops with cliffs round them", "rounded domes of bare rock"), 0x81c167),
                new Region("Basin of Chhattisgarh", "textbooks of India",
                        new Line(21.4, 82).spots(),
                        "flat limestone and shale",
                        new Climate(20, 20.5, 27.5, 1250),
                        "none",
                        List.of("flat plain"),
                        List.of("low rounded hills"), 0x7ac97b),
                new Region("Wainganga valley and Bastar", "own; Dandakaranya of textbooks",
                        new Line(19.6, 80.6).spots(),
                        "old granite and changed rock; sandstone",
                        new Climate(20, 21.5, 27, 1400),
                        "none",
                        List.of("low rounded hills", "high plain"),
                        List.of("caves and sinkholes", "waterfalls"), 0x69c168),
                new Region("Lowlands of Sri Lanka", "own",
                        new Line(8.2, 80.6).spots(),
                        "old granite and changed rock; limestone in the north",
                        new Climate(25.5, 26.5, 28, 1600),
                        "none",
                        List.of("flat plain", "single low hills"),
                        List.of("lagoons behind sandbars", "beaches and sandbars"), 0x6ec475));
    }

    private List<Region> fourth() {
        return List.of(
                new Region("Highlands of Sri Lanka", "own",
                        new Line(7, 80.75).spots(),
                        "old changed rock and granite",
                        new Climate(20, 18, 20, 2300),
                        "none",
                        List.of("sharp ridges and deep valleys", "high plateau"),
                        List.of("waterfalls", "long cliff at the edge"), 0x6fb182),
                new Region("Andaman and Nicobar islands", "own",
                        new Line(12.5, 92.88, 13.3, 92.95, 11.8, 92.7, 10.7, 92.5, 7, 93.8, 8.058, 93.542,
                                12.125, 93.042, 7.325, 93.675, 7.958, 93.375).spots(),
                        "folded sandstone and shale; coral limestone",
                        new Climate(26, 26.5, 27, 3000),
                        "none",
                        List.of("low rounded hills"),
                        List.of("coral reefs", "small volcanoes"), 0x6cbf61));
    }
}
