package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * South Asia in regions, from the crest of the Himalaya to Sri Lanka. It ends in the north at the study of China
 * and in the east at that of the mainland of Southeast Asia. Its edges are how far it goes, and no country's
 * border.
 */
record SouthAsia() {

    /** It as it stands. */
    Study study() {
        return new Study("South Asia in regions", "From the Hindu Kush to the Brahmaputra and Sri Lanka, after the "
                + "parts in common use in textbooks of India and Pakistan: the mountains, the plains of the "
                + "great rivers, the desert, the plateaus and the coasts. How these are cut further is our own. "
                + "Where the lines run and the climate are from general knowledge. Its edges are only how far "
                + "it goes, and no country's border.",
                new Spot(23, 79.5), 4200, all(new SouthAsianNorthBorders().all(),
                new SouthAsianSouthBorders().all()),
                all(new SouthAsianNorthRegions().all(), new SouthAsianSouthRegions().all()),
                all(new SouthAsianNorthPlaces().all(), new SouthAsianSouthPlaces().all()), List.of(
                "Physical divisions of India, in the course of the open school: "
                + "https://digital.nios.ac.in/content/316en/ch16.pdf",
                "Topography of Pakistan: https://en.wikipedia.org/wiki/Topography_of_Pakistan"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
