package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of the plains east of the Andes. Ground, warmth, rain and ice are from general knowledge, and rough. */
record ChacoToPatagoniaRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Dry Chaco", "the Chaco in common use",
                        new Line(-22.5, -61.5).spots(),
                        "river silt and sand",
                        new Climate(28.5, 26.5, 16.5, 650),
                        "none",
                        List.of("flat plain"),
                        List.of("fans of gravel at the foot", "dunes", "salt flats and lakes"), 0xbfcf89),
                new Region("Wet Chaco", "in common use",
                        new Line(-25.8, -58.9).spots(),
                        "river clay",
                        new Climate(28, 26, 15.5, 1150),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("river arms and lakes in a plain"), 0x84cd84),
                new Region("Pampean ranges", "the Sierras Pampeanas in common use",
                        new Line(-30.5, -66.5).spots(),
                        "granite and old changed rock",
                        new Climate(26, 24, 10.5, 380),
                        "none, but on the highest",
                        List.of("tilted block", "basins between mountains"),
                        List.of("salt flats and lakes", "fans of gravel at the foot", "red walls of "
                                + "sandstone"), 0xceba86),
                new Region("Wet Pampa", "in common use",
                        new Line(-35, -61.5).spots(),
                        "blown silt",
                        new Climate(26, 20.5, 9.5, 950),
                        "none",
                        List.of("flat plain"),
                        List.of("loess", "shallow lakes in blown hollows", "beaches and sandbars"), 0x9ccd85),
                new Region("Ranges of southern Buenos Aires", "the Tandil and Ventana ranges in common use",
                        new Line(-37.9, -60).spots(),
                        "quartzite and granite under blown silt",
                        new Climate(21.5, 20.5, 7.5, 850),
                        "none",
                        List.of("low rounded hills", "long ridges side by side"),
                        List.of("flat plain"), 0x9ab270),
                new Region("Dry Pampa", "in common use",
                        new Line(-36, -67).spots(),
                        "sand, gravel and old lavas",
                        new Climate(24.5, 22.5, 7, 350),
                        "none",
                        List.of("flat plain", "flat tops with cliffs round them"),
                        List.of("dunes", "salt flats and lakes", "a field of young volcanoes"), 0xd3cd94));
    }

    private List<Region> second() {
        return List.of(
                new Region("Plains of the Neuquen and the Negro", "the Neuquen and Colorado basins in common use",
                        new Line(-39.2, -67.5).spots(),
                        "sandstone, clay and gravel",
                        new Climate(23, 21.5, 6, 200),
                        "none",
                        List.of("flat tops with cliffs round them", "deep gorges"),
                        List.of("gullies in soft clay", "salt flats and lakes", "land under the level of the "
                                + "sea"), 0xc7c397),
                new Region("Massif of northern Patagonia", "the Somuncura massif in common use",
                        new Line(-41.3, -67.8).spots(),
                        "old lavas on granite",
                        new Climate(19, 16, 1.5, 200),
                        "none",
                        List.of("flat tops with cliffs round them", "volcanic cone"),
                        List.of("salt flats and lakes", "long scarps in steps"), 0xd0b08d),
                new Region("Tablelands of Chubut", "in common use",
                        new Line(-44.3, -68.5, -42.5, -64).spots(),
                        "sandstone, clay and gravel",
                        new Climate(18.5, 16, 4, 190),
                        "none",
                        List.of("flat tops with cliffs round them", "gullies in soft clay"),
                        List.of("river terraces", "coastal cliffs", "salt flats and lakes"), 0xd8cea0),
                new Region("Massif of the Deseado", "in common use",
                        new Line(-48, -68.5).spots(),
                        "old lavas and ash",
                        new Climate(15, 13.5, 1.5, 190),
                        "none",
                        List.of("high plateau", "low rounded hills"),
                        List.of("salt flats and lakes", "beaches and sandbars"), 0xd3bb94),
                new Region("Tablelands of Santa Cruz and Tierra del Fuego", "in common use",
                        new Line(-50.5, -70, -53.3, -68.8, -54.808, -64.492).spots(),
                        "gravel, clay and young lavas",
                        new Climate(15, 9.5, 0.5, 260),
                        "ice from the mountains covered the west",
                        List.of("flat tops with cliffs round them", "low mounds left by ice"),
                        List.of("lava flows", "coastal cliffs", "long lakes left by ice"), 0xd5c897),
                new Region("Falklands or Malvinas", "in common use",
                        new Line(-51.7, -58.7, -51.8, -60.2).spots(),
                        "quartzite and sandstone",
                        new Climate(9.5, 9.5, 2.5, 600),
                        "small glaciers only",
                        List.of("low rounded hills"),
                        List.of("streams of broken stones", "bogs", "beaches and sandbars"), 0x81a490));
    }
}
