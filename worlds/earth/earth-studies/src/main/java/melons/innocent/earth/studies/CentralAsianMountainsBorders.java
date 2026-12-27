package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines the mountains of Central Asia is divided by: drawn from general knowledge, good to some 20 to 40
 * km.
 */
record CentralAsianMountainsBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("panj", Follows.EDGE, 0, new Line(37.8, 70.2, 38.3, 70.7, 38.45, 71, 38.3, 71.2,
                37.9, 71.45, 37.4, 71.35, 36.9, 71.5, 36.7, 71.8, 36.7, 72.6, 37, 73.1, 37.4, 73.7, 37.25, 74.4,
                37.4, 74.9).spots()),
                new Border("pamir east", Follows.EDGE, 0, new Line(37.4, 74.9, 38.3, 74.8, 38.5, 73.9, 39.3, 73.7,
                39.7, 73.9).spots()),
                new Border("kashgar", Follows.EDGE, 0, new Line(39.7, 73.9, 39.9, 73.9, 40.3, 74.6, 40.5, 75.4,
                40.4, 76.2, 40.7, 76.9, 41.1, 78.2, 41.9, 79.2, 42.2, 80.2, 42.7, 80.2, 43.1, 80.4,
                43.5, 80.6).spots()),
                new Border("ili and tacheng", Follows.EDGE, 0, new Line(43.5, 80.6, 44.3, 80.4, 44.8, 80.2,
                45.1, 80.9, 45.35, 81.9, 45.2, 82.4, 45.35, 82.5, 45.9, 82.3, 46.5, 82.5, 47.05, 82.9, 47.2, 83.6,
                47.05, 84.9, 47.3, 85.4, 47.7, 85.5, 48.3, 85.6, 48.6, 86, 49.1, 86.8).spots()),
                new Border("kopetdag north", Follows.FOOT, 0, new Line(37.5, 55.4, 38, 55.5, 38.6, 55.7, 39, 56.1,
                38.9, 56.6, 38.6, 57.2, 38.3, 57.7, 38.05, 58, 37.86, 58.35, 37.72, 58.8, 37.5, 59.3, 37.2, 59.8,
                36.6, 60.4).spots()),
                new Border("altai northwest", Follows.FOOT, 0, new Line(50.3, 80, 50.5, 81.1, 51.1, 81.3).spots()),
                new Border("kalba west", Follows.GRADUAL, 40, new Line(50.3, 80, 49.9, 80.7, 49.2, 81,
                48.3, 81.5).spots()),
                new Border("zaisan north", Follows.FOOT, 0, new Line(48.3, 81.5, 48.5, 82.3, 48.5, 82.9, 48.6, 83.5,
                48.5, 84.2, 48.3, 85, 48.3, 85.6).spots()),
                new Border("tarbagatay north", Follows.FOOT, 0, new Line(47.3, 80.4, 47.7, 80.9, 47.6, 81.7,
                47.4, 82.6, 47.3, 83.4, 47.35, 84.2, 47.35, 84.9, 47.7, 85.5).spots()),
                new Border("tarbagatay south", Follows.FOOT, 0, new Line(47.3, 80.4, 47.2, 81.2, 47.2, 82,
                47.05, 82.9).spots()),
                new Border("dzungarian foot", Follows.FOOT, 0, new Line(44.3, 80.4, 44.3, 79.6, 44.35, 78.9,
                44.6, 78.6, 44.95, 78.65, 45.25, 79.2, 45.5, 79.9, 45.6, 80.6, 45.6, 81.3, 45.4, 82,
                45.35, 82.5).spots()),
                new Border("karatau north", Follows.FOOT, 0, new Line(44.7, 67, 44.3, 68, 43.9, 69, 43.5, 69.8,
                43.1, 70.4, 42.9, 71.1).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("karatau south", Follows.FOOT, 0, new Line(44.7, 67, 44, 67.6, 43.4, 68.4, 42.8, 69.2,
                42.45, 69.75, 42.1, 70, 41.7, 69.9, 41.4, 69.8, 41.1, 69.9).spots()),
                new Border("kuramin", Follows.FOOT, 0, new Line(41.1, 69.9, 40.9, 69.6, 40.6, 69.4,
                40.35, 69.45).spots()),
                new Border("tian shan north", Follows.FOOT, 0, new Line(42.9, 71.1, 42.7, 71.8, 42.65, 72.8,
                42.65, 73.8, 42.7, 74.8, 42.95, 75.5, 43.08, 76, 43.13, 77, 43.35, 77.7, 43.5, 78.5, 43.55, 79.4,
                43.5, 80.6).spots()),
                new Border("talas and chu", Follows.GRADUAL, 40, new Line(42.65, 72.8, 42.3, 73, 42, 73.2).spots()),
                new Border("terskey", Follows.GRADUAL, 40, new Line(42, 73.2, 42, 74.2, 42, 75.3, 42, 76.3,
                41.85, 77.5, 42, 78.8, 42.2, 80.2).spots()),
                new Border("fergana range", Follows.GRADUAL, 40, new Line(42, 73.2, 41.7, 73.5, 41.3, 73.8,
                40.9, 74, 40.55, 74).spots()),
                new Border("torugart", Follows.GRADUAL, 40, new Line(40.55, 74, 40.3, 74.6).spots()),
                new Border("fergana and alai", Follows.GRADUAL, 40, new Line(40.55, 73.2, 40.45, 73.6,
                40.55, 74).spots()),
                new Border("fergana north", Follows.FOOT, 0, new Line(40.35, 69.45, 40.75, 70.3, 41.1, 70.9,
                41.35, 71.6, 41.3, 72.3, 41, 72.9, 40.8, 73.2, 40.55, 73.2).spots()),
                new Border("fergana south", Follows.FOOT, 0, new Line(40.55, 73.2, 40.3, 72.9, 40.2, 72.2,
                40.1, 71.4, 39.95, 70.6, 40, 69.9, 40.05, 69.4).spots()),
                new Border("khujand gate", Follows.GRADUAL, 20, new Line(40.35, 69.45, 40.05, 69.4).spots()),
                new Border("turkestan foot", Follows.FOOT, 0, new Line(40.05, 69.4, 39.95, 68.9, 39.95, 68.3,
                39.85, 67.8, 39.55, 67.5, 39.35, 67.1, 39.1, 66.9, 38.8, 66.8, 38.4, 66.7, 38, 66.6,
                37.6, 66.6).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("kugitang south", Follows.GRADUAL, 20, new Line(37.6, 66.6, 37.2, 66.6).spots()),
                new Border("gissar south", Follows.FOOT, 0, new Line(37.6, 66.6, 38.1, 67.1, 38.4, 67.6, 38.6, 68.2,
                38.7, 68.8, 38.75, 69.4).spots()),
                new Border("darvaz west", Follows.FOOT, 0, new Line(38.75, 69.4, 38.5, 69.8, 38.1, 70,
                37.8, 70.2).spots()),
                new Border("surkhob and alai", Follows.GRADUAL, 20, new Line(38.75, 69.4, 39, 70.2, 39.2, 71,
                39.4, 71.8, 39.55, 72.6, 39.6, 73.3, 39.7, 73.9).spots()),
                new Border("middle pamir", Follows.GRADUAL, 60, new Line(39.6, 73.3, 39, 73, 38.5, 72.9, 38.1, 72.9,
                37.7, 72.9, 36.9, 73).spots()));
    }
}
