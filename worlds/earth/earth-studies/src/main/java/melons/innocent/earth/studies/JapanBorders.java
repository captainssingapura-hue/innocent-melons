package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The lines Japan is divided by: drawn from general knowledge, good to some 20 to 40 km. */
record JapanBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("ishikari west", Follows.FOOT, 0, new Line(43.3, 141.1, 43.05, 141.2, 42.8, 141.4,
                42.5, 141.5).spots()),
                new Border("ishikari east", Follows.FOOT, 0, new Line(42.45, 141.95, 42.75, 141.95, 43.1, 141.95,
                43.5, 142, 43.65, 141.9, 43.5, 141.65, 43.5, 141.25).spots()),
                new Border("hokkaido middle", Follows.GRADUAL, 30, new Line(43.5, 142, 43.62, 142.3, 43.65, 142.65,
                43.88, 142.95, 43.9, 143.2).spots()),
                new Border("tokachi west", Follows.FOOT, 0, new Line(42.1, 143.4, 42.4, 143.1, 42.8, 142.95,
                43.1, 142.9, 43.3, 143.15, 43.35, 143.5).spots()),
                new Border("konsen north", Follows.FOOT, 0, new Line(43.35, 143.5, 43.35, 144, 43.35, 144.35,
                43.45, 144.6, 43.65, 144.95, 43.9, 145.1, 44, 145.35).spots()),
                new Border("okhotsk", Follows.GRADUAL, 40, new Line(43.35, 143.5, 43.65, 143.3, 43.9, 143.2,
                44.2, 143.05, 44.55, 143.1).spots()),
                new Border("kitakami west", Follows.FOOT, 0, new Line(40.45, 141.75, 40.25, 141.35, 39.9, 141.25,
                39.5, 141.25, 39.1, 141.25, 38.8, 141.25, 38.55, 141.35, 38.35, 141.4).spots()),
                new Border("ou east", Follows.FOOT, 0, new Line(41, 141, 40.7, 140.98, 40.4, 141.02, 40, 141,
                39.7, 141, 39.4, 140.98, 39, 141, 38.7, 140.8, 38.3, 140.72, 38, 140.65).spots()),
                new Border("sendai south", Follows.FOOT, 0, new Line(38, 140.65, 37.92, 140.85,
                37.85, 141.1).spots()),
                new Border("abukuma west", Follows.GRADUAL, 20, new Line(38, 140.65, 37.75, 140.55, 37.4, 140.45,
                37.1, 140.32, 36.95, 140.2, 36.85, 140.1).spots()),
                new Border("ou west", Follows.GRADUAL, 30, new Line(41, 140.65, 40.75, 140.68, 40.55, 140.72,
                40.35, 140.72, 40.15, 140.68, 39.95, 140.55, 39.7, 140.45, 39.3, 140.4, 38.95, 140.2, 38.6, 140.12,
                38.3, 140.1, 38, 139.95, 37.75, 139.8).spots()),
                new Border("echigo foot", Follows.FOOT, 0, new Line(38.4, 139.35, 38.15, 139.5, 37.9, 139.45,
                37.65, 139.2, 37.4, 139, 37.1, 138.92, 37, 138.65, 36.95, 138.35, 37, 138.1, 37.1, 137.95).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("iide", Follows.GRADUAL, 20, new Line(37.9, 139.45, 37.8, 139.65, 37.75, 139.8).spots()),
                new Border("aizu", Follows.GRADUAL, 30, new Line(37.75, 139.8, 37.45, 139.68, 37.2, 139.72,
                37, 139.95).spots()),
                new Border("kanto north", Follows.FOOT, 0, new Line(36.5, 140.8, 36.6, 140.4, 36.72, 140.2,
                36.85, 140.1, 37, 139.95, 36.8, 139.75, 36.55, 139.4, 36.5, 139.05, 36.3, 138.8).spots()),
                new Border("kanto west", Follows.FOOT, 0, new Line(36.3, 138.8, 36.15, 139.05, 35.9, 139.25,
                35.65, 139.25, 35.45, 139.2, 35.35, 139.1, 35.15, 139.2).spots()),
                new Border("mikuni south", Follows.GRADUAL, 40, new Line(36.95, 138.35, 36.85, 138.5, 36.7, 138.5,
                36.5, 138.6, 36.3, 138.8).spots()),
                new Border("itoigawa to shizuoka", Follows.FOOT, 0, new Line(37.15, 137.85, 36.75, 137.85,
                36.5, 137.8, 36.25, 137.85, 36, 137.95, 35.9, 138.12, 35.75, 138.3, 35.6, 138.38, 35.35, 138.42,
                35.1, 138.45, 34.95, 138.55).spots()),
                new Border("kiso valley", Follows.GRADUAL, 20, new Line(36, 137.95, 35.95, 137.68, 35.78, 137.58,
                35.6, 137.45, 35.45, 137.3).spots()),
                new Border("hokuriku foot", Follows.FOOT, 0, new Line(37.05, 137.6, 36.85, 137.6, 36.65, 137.4,
                36.55, 137.1, 36.5, 136.88, 36.4, 136.7, 36.2, 136.45, 36, 136.4, 35.8, 136.2,
                35.75, 135.92).spots()),
                new Border("nobi west", Follows.FOOT, 0, new Line(35.4, 136.45, 35.1, 136.48, 34.85, 136.4,
                34.6, 136.4, 34.45, 136.6, 34.35, 136.95).spots()),
                new Border("nobi north", Follows.FOOT, 0, new Line(35.4, 136.45, 35.5, 136.7, 35.5, 137,
                35.45, 137.3).spots()),
                new Border("tokai foot", Follows.FOOT, 0, new Line(35.45, 137.3, 35.2, 137.3, 35, 137.4,
                34.95, 137.6, 34.92, 137.85, 34.97, 138.1, 35.08, 138.3, 35.1, 138.45).spots()),
                new Border("ibuki", Follows.GRADUAL, 20, new Line(35.8, 136.2, 35.6, 136.3, 35.4, 136.45).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("median kii", Follows.FOOT, 0, new Line(34.45, 136.6, 34.42, 136.3, 34.38, 135.95,
                34.32, 135.6, 34.25, 135.3, 34.2, 135.05).spots()),
                new Border("tamba foot", Follows.FOOT, 0, new Line(35.8, 136.2, 35.55, 136.05, 35.3, 135.92,
                35.08, 135.68, 34.95, 135.48, 34.92, 135.2, 34.85, 135, 34.6, 135).spots()),
                new Border("setouchi north", Follows.FOOT, 0, new Line(34.85, 135, 34.97, 134.7, 34.88, 134.3,
                34.78, 133.9, 34.62, 133.4, 34.52, 133, 34.56, 132.6, 34.5, 132.4, 34.4, 132.18, 34.15, 131.9,
                34.18, 131.5, 34.1, 131.1, 34.05, 130.8).spots()),
                new Border("misumi", Follows.EDGE, 0, new Line(32.7, 130.4, 32.615, 130.46, 32.52, 130.5).spots()),
                new Border("kanmon", Follows.EDGE, 0, new Line(34.03, 130.84, 33.96, 130.94, 33.94, 131.06).spots()),
                new Border("median shikoku", Follows.FOOT, 0, new Line(33.98, 134.75, 34.03, 134.4, 34.02, 134,
                33.98, 133.6, 33.9, 133.3, 33.78, 132.95, 33.65, 132.7, 33.55, 132.35).spots()),
                new Border("kyushu north", Follows.GRADUAL, 40, new Line(33.7, 131.4, 33.48, 131.28, 33.25, 131,
                33.15, 130.75, 33, 130.6, 32.87, 130.4).spots()),
                new Border("kyushu mountains north", Follows.FOOT, 0, new Line(33.2, 131.95, 33.1, 131.6,
                32.95, 131.3, 32.75, 131.1, 32.7, 130.85, 32.6, 130.7, 32.45, 130.5).spots()),
                new Border("kyushu mountains south", Follows.FOOT, 0, new Line(32.12, 130.15, 32.15, 130.4,
                32.08, 130.6, 32.08, 130.8, 32, 131.1, 32.15, 131.35, 32.32, 131.5, 32.35, 131.75).spots()));
    }
}
