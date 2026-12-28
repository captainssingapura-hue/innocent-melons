package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * The east of the United States in regions, after Fenneman, from the eastern edge of the Great Plains to the
 * Atlantic. Its edges are how far it goes.
 */
record EasternUnitedStates() {

    /** It as it stands. */
    Study study() {
        return new Study("The eastern United States in regions", "After Fenneman's physiographic divisions of the "
                + "United States, 1916 to 1946: his provinces, with some of them cut into his sections; of "
                + "these a search summary and our own knowledge were used and not his map. Where the lines run "
                + "and the climate are from general knowledge. Its edges are only how far it goes, and no "
                + "country's border.",
                new Spot(37, -85), 3000, all(new InteriorLowlandBorders().all(),
                new AppalachianAndCoastBorders().all()),
                all(new InteriorLowlandRegions().all(), new AppalachianAndCoastRegions().all()),
                all(new InteriorLowlandPlaces().all(), new AppalachianAndCoastPlaces().all()), List.of(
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
