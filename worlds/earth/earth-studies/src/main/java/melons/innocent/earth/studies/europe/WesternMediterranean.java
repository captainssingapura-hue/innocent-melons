package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * Iberia and Italy in regions, with the islands of the western Mediterranean. The Alps are in the study of central
 * Europe. Its edges are how far it goes, and no country's border.
 */
record WesternMediterranean() {

    /** It as it stands. */
    Study study() {
        return new Study("Iberia and Italy in regions", "After the units of relief that Spanish schools teach: the "
                + "old rock of the west, the Meseta with its rims, the two basins outside it and the young "
                + "ranges; for Italy after the Alps, the plain and the Apennines in common use, cut further by "
                + "us. Where the lines run and the climate are from general knowledge. Its edges are only how "
                + "far it goes, and no country's border.",
                new Spot(41, 4), 2900, all(new IberianBorders().all(), new ItalianBorders().all()),
                all(new IberianRegions().all(), new ItalianRegions().all()),
                all(new IberianPlaces().all(), new ItalianPlaces().all()), List.of(
                "Main features of the relief of the peninsula, in Spanish: "
                + "https://geografia.unizar.es/sites/geografia/files/archivos/PAU/"
                + "los_rasgos_fundamentales_del_relieve_peninsular.pdf",
                "Geography of Portugal: https://en.wikipedia.org/wiki/Geography_of_Portugal",
                "Geography of Italy: https://en.wikipedia.org/wiki/Geography_of_Italy"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
