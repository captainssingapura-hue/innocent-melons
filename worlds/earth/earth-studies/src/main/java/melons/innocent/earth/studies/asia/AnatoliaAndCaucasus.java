package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * Anatolia and the Caucasus in regions, from the Aegean Sea to the Caspian. In the north it ends where the plain
 * of eastern Europe begins, at the Manych. Its edges are how far it goes, and no country's border.
 */
record AnatoliaAndCaucasus() {

    /** It as it stands. */
    Study study() {
        return new Study("Anatolia and the Caucasus in regions", "After the six parts of Turkey in Kuzucuoglu, "
                + "Ciner and Kazanci, 2019, cut further by us, and after the way the Caucasus is told of in "
                + "common use: the plain before it, the Greater and the Lesser Caucasus and the low land "
                + "between them. Where the lines run and the climate are from general knowledge. Its edges are "
                + "only how far it goes, and no country's border.",
                new Spot(40.5, 37.5), 2500, all(new AnatolianBorders().all(), new CaucasianBorders().all()),
                all(new AnatolianRegions().all(), new CaucasianRegions().all()),
                all(new AnatolianPlaces().all(), new CaucasianPlaces().all()), List.of(
                "Kuzucuoglu, Ciner and Kazanci, The Geomorphological Regions of Turkey, 2019, seen in a "
                + "search summary only: https://link.springer.com/doi/10.1007/978-3-030-03515-0_4",
                "Geography of Turkey: https://en.wikipedia.org/wiki/Geography_of_Turkey",
                "Caucasus: https://en.wikipedia.org/wiki/Caucasus"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
