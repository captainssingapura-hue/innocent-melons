package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of East Africa. Ground, warmth, rain and ice are from general knowledge, and rough. */
record EastAfricanRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Western Rift with its lakes and high rims", "in common use",
                        new Line(1.2, 30, -2.6, 29.3, -6.5, 30.2).spots(),
                        "very old rock, young lavas and lake clay",
                        new Climate(20.5, 20.5, 19.5, 1200),
                        "glaciers; small ones still on the Ruwenzori",
                        List.of("blocks parted by breaks", "broad rounded ridges"),
                        List.of("volcanic cone", "lava flows", "hot springs", "ice-carved peaks"), 0x74af6a),
                new Region("Plateau of Uganda and Lake Victoria", "in common use",
                        new Line(1.5, 32.8, -2.5, 32.9).spots(),
                        "very old rock and granite under iron crust",
                        new Climate(22.5, 23, 21.5, 1250),
                        "none",
                        List.of("low rounded hills", "high plateau"),
                        List.of("swamps", "iron crust on flat tops", "hills standing alone"), 0x80cb89),
                new Region("Rift and volcanoes of Kenya and northern Tanzania", "in common use",
                        new Line(0, 36, -3, 36, 3, 35.8).spots(),
                        "young lavas and ash",
                        new Climate(19.5, 20, 17, 950),
                        "glaciers on the highest; a few small ones still",
                        List.of("blocks parted by breaks", "volcanic cone"),
                        List.of("salt flats and lakes", "hot springs", "lakes in fallen craters"), 0xa6c572),
                new Region("Lava deserts of northern Kenya", "in common use",
                        new Line(2.7, 38).spots(),
                        "young lavas, sand and very old rock",
                        new Climate(26, 28, 25, 280),
                        "none",
                        List.of("lava flows", "flat plain"),
                        List.of("salt flats and lakes", "volcanic cone", "hills standing alone"), 0xd7d29d),
                new Region("Low plains of the Tana and the Swahili coast", "in common use",
                        new Line(-0.5, 40, -7, 38.9, -6.1, 39.4, -5.2, 39.75, -7.9, 39.75).spots(),
                        "clay, sand and coral limestone",
                        new Climate(27.5, 28, 24.5, 800),
                        "none",
                        List.of("flat plain"),
                        List.of("coral reefs", "mangroves", "beaches and sandbars"), 0xb3ca7e),
                new Region("Dry plains and old blocks of the Eastern Arc", "in common use",
                        new Line(-5, 37.5).spots(),
                        "very old changed rock",
                        new Climate(25, 24.5, 20.5, 800),
                        "none",
                        List.of("flat plain", "broad rounded ridges"),
                        List.of("hills standing alone", "volcanic cone"), 0x9cb677));
    }

    private List<Region> second() {
        return List.of(
                new Region("High plain of central Tanzania", "in common use",
                        new Line(-5.5, 33.3).spots(),
                        "granite",
                        new Climate(23, 24.5, 22, 750),
                        "none",
                        List.of("flat plain", "hills standing alone"),
                        List.of("bare granite", "salt flats and lakes", "swamps"), 0xafd392),
                new Region("Southern highlands of Tanzania and the Rukwa trough", "in common use",
                        new Line(-8.6, 33.5).spots(),
                        "very old rock and young lavas",
                        new Climate(18.5, 18, 14.5, 1100),
                        "none",
                        List.of("high plateau", "blocks parted by breaks"),
                        List.of("volcanic cone", "salt flats and lakes", "lakes in fallen craters"), 0x94c36c),
                new Region("Trough of Lake Malawi and the Shire", "in common use",
                        new Line(-13.5, 33.9, -15.7, 34.9).spots(),
                        "very old rock, sandstone and lake clay",
                        new Climate(23, 22.5, 17.5, 1050),
                        "none",
                        List.of("blocks parted by breaks", "high plateau"),
                        List.of("hills standing alone", "swamps"), 0x91cc81),
                new Region("Plateau of the Ruvuma and the Lurio", "in common use",
                        new Line(-13, 37.8).spots(),
                        "very old changed rock and granite; sandstone in the north",
                        new Climate(24.5, 24, 19.5, 1100),
                        "none",
                        List.of("flat plain", "hills standing alone"),
                        List.of("bare granite", "low rounded hills"), 0x90c673),
                new Region("Low coast of northern Mozambique", "in common use",
                        new Line(-13.5, 40.4).spots(),
                        "clay, sand and coral limestone",
                        new Climate(27.5, 27, 22.5, 950),
                        "none",
                        List.of("flat plain"),
                        List.of("mangroves", "coral reefs", "river delta"), 0x9fca7e));
    }
}
