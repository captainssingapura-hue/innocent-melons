package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of Iran. Ground, warmth, rain and ice are from general knowledge, and rough. */
record IranianRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Caspian coast", "the Caspian lowlands of Iranica",
                        new Line(37.3, 49.5, 36.6, 52.6, 37.2, 54.3).spots(),
                        "river silt and sea sand",
                        new Climate(6, 8, 26, 1100),
                        "none",
                        List.of("flat plain"),
                        List.of("lagoons behind sandbars", "river delta"), 0x8dc879),
                new Region("Alborz and Talysh", "the Alborz of Stocklin",
                        new Line(36.3, 51.6, 38, 48).spots(),
                        "folded limestone, sandstone and lavas",
                        new Climate(0, 1, 23, 450),
                        "small glaciers; a few still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("volcanic cone", "deep gorges", "caves and sinkholes"), 0xb7c28e),
                new Region("Azerbaijan high land", "own",
                        new Line(37.6, 46.4).spots(),
                        "lavas and ash, with lake clay",
                        new Climate(-3, 0, 24.5, 320),
                        "glaciers on the highest",
                        List.of("high plateau", "lake basins"),
                        List.of("volcanic cone", "salt lakes", "lava plateau"), 0xcfb789),
                new Region("Kopetdag and Khorasan ranges", "the Kopet-Dag of Stocklin, with the Binalud added",
                        new Line(37, 58.2).spots(),
                        "folded limestone and shale",
                        new Climate(0, 3, 25, 280),
                        "none",
                        List.of("long parallel ridges", "wide valleys"),
                        List.of("deep gorges", "gullies in soft clay"), 0xc2be8e),
                new Region("Inner Zagros", "the Sanandaj-Sirjan ranges and thrust zone of Stocklin",
                        new Line(34.3, 49, 30.6, 53).spots(),
                        "changed rock, limestone and granite",
                        new Climate(-1, 5, 26, 350),
                        "small glaciers on the highest",
                        List.of("long parallel ridges", "high plateau"),
                        List.of("salt lakes", "caves and sinkholes", "ice-carved peaks"), 0xbbaf80),
                new Region("Folded Zagros", "the folded belt of Stocklin",
                        new Line(33, 48.4, 29.2, 52, 27.6, 54.6, 26.892, 56.075).spots(),
                        "folded limestone and salt",
                        new Climate(5, 18, 32, 400),
                        "small glaciers on the highest",
                        List.of("long parallel ridges"),
                        List.of("domes and tongues of salt", "deep gorges", "caves and sinkholes"), 0xbdba84));
    }

    private List<Region> second() {
        return List.of(
                new Region("Great Kavir", "central Persia of Stocklin, in part",
                        new Line(34.9, 54.8).spots(),
                        "salt clay, gravel and soft red rock",
                        new Climate(4, 7, 32, 110),
                        "none",
                        List.of("salt flats", "gravel plain"),
                        List.of("salt domes worn flat", "dunes"), 0xdcd3aa),
                new Region("Ranges and basins of Yazd and Kerman", "central Persia of Stocklin, in part",
                        new Line(32.4, 55, 30.3, 56.6).spots(),
                        "granite, lavas and limestone; gravel in the basins",
                        new Climate(5, 8, 30, 110),
                        "small glaciers on the highest",
                        List.of("long parallel ridges", "basins between mountains"),
                        List.of("dunes", "salt lakes", "fans of gravel at the foot", "volcanic cone"), 0xbc9b82),
                new Region("Lut", "the Lut block of Stocklin",
                        new Line(30.9, 58.7, 33.3, 57.8).spots(),
                        "salt clay and sand; young lavas in the north",
                        new Climate(9, 14, 38, 40),
                        "none",
                        List.of("ridges cut by the wind", "dunes"),
                        List.of("salt flats", "lava sheets", "gravel plain"), 0xc7b596),
                new Region("Ranges of eastern Iran", "East Persia of Stocklin",
                        new Line(33.4, 59.5, 30, 60.4).spots(),
                        "shale, granite and lavas",
                        new Climate(4, 9, 29, 150),
                        "none",
                        List.of("long parallel ridges", "basins between mountains"),
                        List.of("volcanic cone", "fans of gravel at the foot", "gravel plain"), 0xbea687),
                new Region("Jaz Murian basin", "own; in the Makran of others",
                        new Line(27.6, 58.8).spots(),
                        "gravel, sand and lake clay",
                        new Climate(14, 17, 35, 130),
                        "none",
                        List.of("basins between mountains"),
                        List.of("dunes", "fans of gravel at the foot"), 0xd7c29c),
                new Region("Makran of Iran", "the Makran ranges of Stocklin",
                        new Line(26.2, 59.6).spots(),
                        "folded clay and sandstone",
                        new Climate(18, 20, 32, 150),
                        "none",
                        List.of("long parallel ridges", "gullies in soft clay"),
                        List.of("mud volcanoes", "coastal cliffs"), 0xc8c198));
    }
}
