package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/**
 * The lines New Guinea is divided by: drawn from general knowledge, good to some 20 to 40
 * km.
 */
record NewGuineaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("birds head south", Follows.FOOT, 0, new Line(-0.95, 131.15, -1.1, 131.6, -1.3, 132.1,
                -1.45, 132.6, -1.6, 133.2, -1.75, 133.6, -1.9, 133.95, -2.2, 134.25).spots()),
                new Border("lengguru west", Follows.FOOT, 0, new Line(-1.9, 133.95, -2.6, 133.8, -3, 133.7,
                -3.4, 133.7, -3.75, 133.6).spots()),
                new Border("neck south", Follows.GRADUAL, 40, new Line(-3.25, 135.3, -3.7, 135, -4.1, 134.95,
                -4.25, 135.1).spots()),
                new Border("etna bay", Follows.GRADUAL, 20, new Line(-4.25, 135.1, -4.6, 135).spots()),
                new Border("south foot west", Follows.FOOT, 0, new Line(-4.25, 135.1, -4.2, 135.7, -4.25, 136.3,
                -4.4, 137, -4.6, 137.7, -4.85, 138.4, -5.05, 139.1, -5.2, 139.8, -5.3, 140.4, -5.5, 141,
                -5.7, 141.6).spots()),
                new Border("south foot east", Follows.FOOT, 0, new Line(-5.7, 141.6, -6, 142.2, -6.4, 142.8,
                -6.7, 143.4, -6.95, 144, -7.2, 144.6, -7.4, 145.1, -7.75, 145.6).spots()),
                new Border("gulf foot", Follows.FOOT, 0, new Line(-7.75, 145.6, -7.95, 145.85,
                -8.15, 145.85).spots()),
                new Border("north foot west", Follows.FOOT, 0, new Line(-3.2, 135.65, -3.5, 136, -3.6, 136.6,
                -3.5, 137.2, -3.55, 137.9, -3.6, 138.6, -3.7, 139.3, -3.9, 140, -4.1, 140.7, -4.2, 141.4).spots()),
                new Border("north foot east", Follows.FOOT, 0, new Line(-4.2, 141.4, -4.4, 142.1, -4.7, 142.8,
                -4.8, 143.5, -5, 144.2, -5.2, 144.8, -5.5, 145.3, -5.85, 145.8, -6.15, 146.1, -6.5, 146.4,
                -6.75, 146.75).spots()),
                new Border("wau foot", Follows.FOOT, 0, new Line(-6.75, 146.75, -6.8, 146.95, -6.88, 147.1).spots()),
                new Border("strickland", Follows.GRADUAL, 60, new Line(-4.2, 141.4, -4.8, 141.7, -5.4, 141.65,
                -5.7, 141.6).spots()),
                new Border("papuan ranges north", Follows.GRADUAL, 40, new Line(-6.75, 146.75, -7.1, 146.4,
                -7.5, 146.1, -7.75, 145.6).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("north coast ranges", Follows.FOOT, 0, new Line(-2.2, 136.45, -2.4, 136.9, -2.5, 137.3,
                -2.6, 137.9, -2.6, 138.5, -2.75, 139.2, -3, 139.9, -3.2, 140.6, -3.3, 141.3, -3.45, 142,
                -3.6, 142.7, -3.75, 143.3, -3.85, 143.8, -3.7, 144.2).spots()),
                new Border("adelbert", Follows.FOOT, 0, new Line(-4.05, 144.85, -4.4, 144.85, -4.8, 145.05,
                -5.2, 145.35, -5.55, 145.65).spots()),
                new Border("astrolabe", Follows.GRADUAL, 20, new Line(-5.55, 145.65, -5.5, 145.95).spots()),
                new Border("finisterre south", Follows.FOOT, 0, new Line(-5.55, 145.65, -5.75, 146, -5.95, 146.3,
                -6.2, 146.5, -6.45, 146.75, -6.6, 147, -6.75, 147.25).spots()),
                new Border("fly and digul", Follows.GRADUAL, 80, new Line(-7.1, 138.4, -7, 139.5, -7.2, 140.4,
                -7.6, 141.1, -8, 141.8, -8.4, 142.6, -8.65, 143.4).spots()));
    }
}
