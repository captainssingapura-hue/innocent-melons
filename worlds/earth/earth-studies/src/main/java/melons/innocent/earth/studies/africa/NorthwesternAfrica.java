package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * The Maghreb and the western Sahara in regions, from the Mediterranean to the Sahel, with the Canary Islands. Its
 * edges are how far it goes, and no country's border.
 */
record NorthwesternAfrica() {

    /** It as it stands. */
    Study study() {
        return new Study("The Maghreb and the western Sahara in regions", "After the parts in common use since the "
                + "French geographers: the Tell, the high plains, the Atlas, and in the desert its sand seas, "
                + "stone tablelands and old mountains. How they are cut is ours. Where the lines run and the "
                + "climate are from general knowledge. Its edges are only how far it goes, and no country's "
                + "border.",
                new Spot(26, -1), 3400, all(new MaghrebBorders().all(),
                new WesternSaharanBorders().all()),
                all(new MaghrebRegions().all(), new WesternSaharanRegions().all()),
                all(new MaghrebPlaces().all(), new WesternSaharanPlaces().all()), List.of(
                "Sahara: https://en.wikipedia.org/wiki/Sahara",
                "Atlas Mountains: https://en.wikipedia.org/wiki/Atlas_Mountains"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
