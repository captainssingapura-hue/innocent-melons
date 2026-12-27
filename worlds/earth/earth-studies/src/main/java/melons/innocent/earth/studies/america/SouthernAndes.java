package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * The Andes from Peru to Tierra del Fuego in regions, with the desert coast and Chile. Its edges are how far it
 * goes, and no country's border.
 */
record SouthernAndes() {

    /** It as it stands. */
    Study study() {
        return new Study("The central and southern Andes in regions", "After the geological provinces of Argentina "
                + "and the long bands of Peru, Bolivia and Chile, in common use; of these search summaries and "
                + "our own knowledge were used. How they are cut is ours. Where the lines run and the climate "
                + "are from general knowledge. Its edges are only how far it goes, and no country's border.",
                new Spot(-29, -71), 4600, all(new CentralAndeanBorders().all(),
                new ChileanAndeanBorders().all()),
                all(new CentralAndeanRegions().all(), new ChileanAndeanRegions().all()),
                all(new CentralAndeanPlaces().all(), new ChileanAndeanPlaces().all()), List.of(
                "Geology of Argentina: https://www.wikipedia.org/wiki/Geology_of_Argentina",
                "Andes: https://en.wikipedia.org/wiki/Andes"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
