package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/** Southeastern Europe in regions, from Vienna to Crete. Its edges are how far it goes, and no country's border. */
record SoutheasternEurope() {

    /** It as it stands. */
    Study study() {
        return new Study("Southeastern Europe in regions", "After the parts in common use: the bow of the "
                + "Carpathians and the basins inside it, the Dinaric ranges, the old rock of the Rhodope, the "
                + "ranges of the Balkans and Greece. How they are cut is ours. Where the lines run and the "
                + "climate are from general knowledge. Its edges are only how far it goes, and no country's "
                + "border.",
                new Spot(43, 21.5), 2300, all(new CarpathianBorders().all(), new BalkanBorders().all()),
                all(new CarpathianRegions().all(), new BalkanRegions().all()),
                all(new CarpathianPlaces().all(), new BalkanPlaces().all()), List.of(
                "Carpathian Mountains: https://en.wikipedia.org/wiki/Carpathian_Mountains",
                "Dinaric Alps: https://en.wikipedia.org/wiki/Dinaric_Alps",
                "Geography of Greece: https://en.wikipedia.org/wiki/Geography_of_Greece"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
