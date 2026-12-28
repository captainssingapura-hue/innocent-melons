package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * Western and central Europe in regions, from Brittany to the Bug and from the North Sea to the southern foot of
 * the Alps. Its edges are how far it goes, and no country's border.
 */
record CentralEurope() {

    /** It as it stands. */
    Study study() {
        return new Study("Western and central Europe in regions", "After the parts in common use in France and "
                + "Germany, the old massifs, the basins with their scarps, the Alps and the plain left by the "
                + "ice, and after Kondracki for Poland, of whom only a summary was read. Where the lines run "
                + "and the climate are from general knowledge. Its edges are only how far it goes, and no "
                + "country's border.",
                new Spot(49.5, 9), 2500, all(new WesternEuropeanBorders().all(),
                new GermanAndPolishBorders().all()),
                all(new WesternEuropeanRegions().all(), new GermanAndPolishRegions().all()),
                all(new WesternEuropeanPlaces().all(), new GermanAndPolishPlaces().all()), List.of(
                "Geography of France: https://en.wikipedia.org/wiki/Geography_of_France",
                "Natural regions of Germany: https://en.wikipedia.org/wiki/Natural_regions_of_Germany",
                "Kondracki's regions of Poland, seen in a search summary only: "
                + "https://core.ac.uk/download/157783477.pdf"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
