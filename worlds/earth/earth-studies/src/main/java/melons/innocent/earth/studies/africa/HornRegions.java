package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the plains of the Nile and the Horn of Africa. Ground, warmth, rain and ice are from general
 * knowledge, and rough.
 */
record HornRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Darfur and the Marra", "in common use",
                        new Line(13, 24.5).spots(),
                        "very old rock, young lavas and sand",
                        new Climate(21, 29, 25.5, 500),
                        "none",
                        List.of("volcanic cone", "flat plain"),
                        List.of("hills standing alone", "old river beds", "a lake in a fallen crater"), 0xcdd18f),
                new Region("Sands of Kordofan and the Nuba hills", "in common use",
                        new Line(13, 29).spots(),
                        "old dunes of sand; granite in the hills",
                        new Climate(22, 30.5, 28, 400),
                        "none",
                        List.of("dunes", "flat plain"),
                        List.of("hills standing alone"), 0xcfd89f),
                new Region("Clay plain of the Gezira and the Butana", "in common use",
                        new Line(14, 34.2).spots(),
                        "river clay",
                        new Climate(23, 31.5, 28, 420),
                        "none",
                        List.of("flat plain"),
                        List.of("hills standing alone"), 0xcdbd85),
                new Region("Clay plain of the Sudd", "in common use",
                        new Line(8.3, 31).spots(),
                        "river clay",
                        new Climate(27, 29.5, 26, 900),
                        "none",
                        List.of("flat plain", "swamps"),
                        List.of("river arms and lakes in a plain"), 0xa2ce87),
                new Region("Ironstone plateau", "in common use",
                        new Line(7, 27.7).spots(),
                        "very old rock under an iron crust",
                        new Climate(26, 27.5, 25, 1150),
                        "none",
                        List.of("high plateau", "iron crust on flat tops"),
                        List.of("hills standing alone"), 0x8ac571),
                new Region("Highlands of Ethiopia and Eritrea", "in common use",
                        new Line(10, 37.8).spots(),
                        "thick old lavas over sandstone",
                        new Climate(15.5, 18.5, 16, 1300),
                        "small glaciers on the highest",
                        List.of("flat tops with cliffs round them", "deep gorges"),
                        List.of("volcanic cone", "waterfalls"), 0x69ad67));
    }

    private List<Region> second() {
        return List.of(
                new Region("Rift valley of Ethiopia", "in common use",
                        new Line(7.3, 38.45, 5, 37.4).spots(),
                        "young lavas, ash and lake clay",
                        new Climate(20, 22.5, 20, 850),
                        "none",
                        List.of("blocks parted by breaks", "volcanic cone"),
                        List.of("hot springs", "salt flats and lakes"), 0xa5d18f),
                new Region("Highlands of Bale and Harar", "in common use",
                        new Line(7.3, 40.3).spots(),
                        "old lavas over limestone",
                        new Climate(17, 19, 17, 900),
                        "ice cap on the highest",
                        List.of("high plateau", "flat tops with cliffs round them"),
                        List.of("deep gorges", "caves and sinkholes"), 0xacc674),
                new Region("Afar", "in common use",
                        new Line(11.8, 41.3, 14, 40.8, 15.758, 40.042).spots(),
                        "young lavas, salt and gravel",
                        new Climate(25, 30, 34.5, 150),
                        "none",
                        List.of("lava flows", "blocks parted by breaks"),
                        List.of("salt flats and lakes", "land under the level of the sea", "hot springs",
                        "volcanic cone"), 0xd9cca2),
                new Region("Tableland of the Ogaden", "in common use",
                        new Line(6.5, 45).spots(),
                        "limestone, gypsum and sandstone",
                        new Climate(24.5, 28, 25.5, 280),
                        "none",
                        List.of("flat tops with cliffs round them", "flat plain"),
                        List.of("dry valleys", "salt flats and lakes"), 0xd2bf90),
                new Region("Mountains and coast of northern Somalia", "the Golis in common use",
                        new Line(10.3, 47, 10.425, 51.325, 12.158, 52.292).spots(),
                        "limestone, gypsum and very old rock",
                        new Climate(20, 26, 28, 250),
                        "none",
                        List.of("long scarps in steps", "high plateau"),
                        List.of("dry valleys", "beaches and sandbars"), 0xd5c898),
                new Region("Plain of the Juba and the Shebelle", "in common use",
                        new Line(2.3, 44.3).spots(),
                        "river clay, sand and limestone",
                        new Climate(27, 29, 26, 450),
                        "none",
                        List.of("flat plain"),
                        List.of("dunes", "beaches and sandbars", "hills standing alone"), 0xcbd79d));
    }
}
