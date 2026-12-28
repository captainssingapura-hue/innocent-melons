package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the plateaus from Angola to the Zambezi. Ground, warmth, rain and ice are from general knowledge,
 * and rough.
 */
record NorthernPlateauRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Coast plain of Angola", "in common use",
                        new Line(-9.7, 13.4).spots(),
                        "sandstone, clay and limestone",
                        new Climate(26, 22.5, 20.5, 450),
                        "none",
                        List.of("flat plain", "low rounded hills"),
                        List.of("beaches and sandbars", "coastal cliffs"), 0xd1d291),
                new Region("Highland of Angola", "the Bie plateau in common use",
                        new Line(-12, 16).spots(),
                        "granite and very old rock",
                        new Climate(21, 21, 16.5, 1300),
                        "none",
                        List.of("high plateau"),
                        List.of("hills standing alone", "long scarps in steps", "waterfalls"), 0x7eca8b),
                new Region("Sand plains of Barotse and Lunda", "in common use",
                        new Line(-13, 21).spots(),
                        "wind-blown sand of an older time",
                        new Climate(22.5, 24.5, 17, 1000),
                        "none",
                        List.of("flat plain", "dunes"),
                        List.of("swamps", "river arms and lakes in a plain"), 0xa0c570),
                new Region("Plateau of Katanga and the Copperbelt", "in common use",
                        new Line(-10.5, 27.5).spots(),
                        "very old folded rock and limestone",
                        new Climate(21.5, 22.5, 16.5, 1200),
                        "none",
                        List.of("high plateau"),
                        List.of("swamps", "long ridges side by side", "shallow round hollows with grass"), 0x7fc97c),
                new Region("Troughs of the middle Zambezi and the Luangwa", "in common use",
                        new Line(-15.6, 31.3).spots(),
                        "sandstone and clay",
                        new Climate(25, 26.5, 20.5, 750),
                        "none",
                        List.of("blocks parted by breaks", "flat plain"),
                        List.of("deep gorges", "river terraces"), 0xb8cb7f),
                new Region("High plain of Zimbabwe", "in common use",
                        new Line(-19, 30).spots(),
                        "granite and very old rock",
                        new Climate(21, 21.5, 14, 750),
                        "none",
                        List.of("high plateau", "hills standing alone"),
                        List.of("bare granite"), 0xb4cd86));
    }

    private List<Region> second() {
        return List.of(
                new Region("Low plain of Mozambique", "in common use",
                        new Line(-22, 34.5, -18.5, 35).spots(),
                        "sand and river clay",
                        new Climate(28, 25, 20, 850),
                        "none",
                        List.of("flat plain"),
                        List.of("dunes", "lagoons behind sandbars", "mangroves", "beaches and sandbars"), 0xa5d18f));
    }
}
