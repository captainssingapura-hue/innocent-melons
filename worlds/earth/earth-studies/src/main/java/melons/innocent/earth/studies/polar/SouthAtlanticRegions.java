package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the islands of the South Atlantic. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record SouthAtlanticRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Ascension", "in common use",
                        new Line(-7.95, -14.36).spots(),
                        "young lavas",
                        new Climate(26.5, 26.5, 25.5, 180),
                        "none",
                        List.of("volcanic cone", "lava flows"),
                        List.of("beaches and sandbars"), 0xd6c49a),
                new Region("Saint Helena", "in common use",
                        new Line(-15.96, -5.71).spots(),
                        "old lavas",
                        new Climate(20.5, 20.5, 17, 600),
                        "none",
                        List.of("coastal cliffs", "low rounded hills"),
                        List.of("necks of old volcanoes"), 0xbed598),
                new Region("Tristan da Cunha and Gough", "in common use",
                        new Line(-37.1, -12.28, -40.33, -9.93).spots(),
                        "young lavas",
                        new Climate(17, 14, 11, 1900),
                        "none",
                        List.of("volcanic cone", "coastal cliffs"),
                        List.of("bogs"), 0x6cbf61),
                new Region("South Georgia", "in common use",
                        new Line(-54.4, -36.6).spots(),
                        "folded sandstone and slate",
                        new Climate(5, 4.5, -2, 1500),
                        "ice cap; many glaciers still",
                        List.of("sharp ridges and deep valleys", "fjords"),
                        List.of("glaciers", "ice-carved peaks"), 0x689074),
                new Region("South Sandwich and Bouvet islands", "in common use",
                        new Line(-57.8, -26.45, -58.42, -26.35, -59.45, -27.2, -54.42, 3.38).spots(),
                        "young lavas under ice",
                        new Climate(1.5, 0, -8, 1000),
                        "ice caps, still",
                        List.of("volcanic cone", "ice cliffs at the sea"),
                        List.of("hot springs"), 0x729973));
    }
}
