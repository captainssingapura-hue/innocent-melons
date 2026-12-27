package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of France, the Low Countries and the Alps. Ground, warmth, rain and ice are from general knowledge,
 * and rough.
 */
record WesternEuropeanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Armorican massif", "in common use",
                        new Line(48.1, -2.8, 49.208, -2.192).spots(),
                        "granite, slate and sandstone",
                        new Climate(5, 6, 17.5, 850),
                        "none",
                        List.of("low rounded hills"),
                        List.of("rocky coast", "drowned valleys"), 0xaacc82),
                new Region("Paris basin", "in common use",
                        new Line(48.6, 2.5).spots(),
                        "limestone, chalk and clay in rings",
                        new Climate(2.5, 5, 19.5, 650),
                        "none",
                        List.of("high plain", "long ridges with one steep side"),
                        List.of("chalk cliffs", "loess"), 0xa7bf88),
                new Region("Aquitaine basin", "in common use",
                        new Line(44.3, 0.2, 45.958, -1.308).spots(),
                        "sand, clay and limestone",
                        new Climate(5, 6.5, 21, 850),
                        "none, but glaciers at the foot of the Pyrenees",
                        List.of("flat plain", "low rounded hills"),
                        List.of("dunes", "fans of gravel at the foot", "caves and sinkholes"), 0xb2c775),
                new Region("Massif Central", "in common use",
                        new Line(45.2, 2.9).spots(),
                        "granite, limestone and young lavas",
                        new Climate(1, 3, 18, 950),
                        "ice caps on the highest",
                        List.of("high plateau", "broad rounded ridges"),
                        List.of("volcanic cone", "deep gorges", "caves and sinkholes"), 0x8cb678),
                new Region("Valleys of the Saone and Rhone, and the coast", "in common use",
                        new Line(46.6, 5, 43.7, 4.6).spots(),
                        "river gravel, clay and limestone",
                        new Climate(2, 7, 22.5, 750),
                        "none, but glaciers from the Alps at Lyon",
                        List.of("flat plain", "wide valleys"),
                        List.of("river delta", "lagoons behind sandbars", "bare limestone hills"), 0xb8cb7f),
                new Region("Jura", "in common use",
                        new Line(46.8, 6.3).spots(),
                        "folded limestone",
                        new Climate(-1, 0, 17, 1400),
                        "ice cap",
                        List.of("long parallel ridges"),
                        List.of("caves and sinkholes", "deep gorges"), 0x63ab69));
    }

    private List<Region> second() {
        return List.of(
                new Region("Western Alps", "in common use",
                        new Line(45.3, 6.8).spots(),
                        "granite, changed rock and limestone",
                        new Climate(-5, 5, 17, 1200),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys"),
                        List.of("glaciers", "ice-carved peaks", "deep gorges"), 0x75b579),
                new Region("Eastern Alps", "in common use",
                        new Line(47, 12.5).spots(),
                        "granite, changed rock and limestone",
                        new Climate(-6, 0, 16.5, 1300),
                        "large glaciers; some still",
                        List.of("sharp ridges and deep valleys", "long parallel ridges"),
                        List.of("glaciers", "ice-carved peaks", "caves and sinkholes"), 0x6ca75b),
                new Region("Plain of the Low Countries", "in common use",
                        new Line(51.9, 5, 50.9, 2.7, 53.408, 5.842, 53.225, 5.042, 51.525, 3.725).spots(),
                        "sea clay, peat and river sand",
                        new Climate(3, 4, 18, 800),
                        "edge of an older ice sheet in the north",
                        List.of("flat plain", "river delta"),
                        List.of("dunes", "land under the level of the sea"), 0xaccf8a));
    }
}
