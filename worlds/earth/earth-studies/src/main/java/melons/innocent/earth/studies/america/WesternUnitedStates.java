package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * The west of the United States in regions, after Fenneman, from the Pacific to the eastern edge of the Great
 * Plains. Its edges are how far it goes.
 */
record WesternUnitedStates() {

    /** It as it stands. */
    Study study() {
        return new Study("The western United States in regions", "After Fenneman's physiographic divisions of the "
                + "United States, 1916 to 1946: his provinces, with some of them cut into his sections; of "
                + "these a search summary and our own knowledge were used and not his map. Where the lines run "
                + "and the climate are from general knowledge. Its northern edge is the parallel of 49 degrees "
                + "and its southern the Rio Grande: only how far it goes.",
                new Spot(40, -111), 2700, all(new PacificAndBasinBorders().all(),
                new RockyAndPlainsBorders().all()),
                all(new PacificAndBasinRegions().all(), new RockyAndPlainsRegions().all()),
                all(new PacificAndBasinPlaces().all(), new RockyAndPlainsPlaces().all()), List.of(
                "Physiographic divisions of the conterminous U.S.: "
                + "https://catalog.data.gov/dataset/physiographic-divisions-of-the-conterminous-u-s",
                "Physiographic regions of the United States: "
                + "https://en.wikipedia.org/wiki/Physiographic_regions_of_the_United_States"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
