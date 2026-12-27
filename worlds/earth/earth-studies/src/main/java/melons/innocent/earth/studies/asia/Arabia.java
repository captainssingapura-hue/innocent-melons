package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * Arabia, Mesopotamia and the Levant in regions, from the foot of the Taurus to the Indian Ocean. The Sinai is in
 * the study of northeastern Africa. Its edges are how far it goes, and no country's border.
 */
record Arabia() {

    /** It as it stands. */
    Study study() {
        return new Study("Arabia, Mesopotamia and the Levant in regions", "After the physiographic provinces of "
                + "the Arabian Peninsula that the geological survey of the United States mapped in 1982, of "
                + "which only the names in the legend were read, joined and cut by us; Mesopotamia and the "
                + "Levant are in common use. Where the lines run and the climate are from general knowledge. "
                + "Its edges are only how far it goes, and no country's border.",
                new Spot(25, 46), 3700, all(new NorthArabianBorders().all(),
                new SouthArabianBorders().all()),
                all(new NorthArabianRegions().all(), new SouthArabianRegions().all()),
                all(new NorthArabianPlaces().all(), new SouthArabianPlaces().all()), List.of(
                "Brown, Physiographic provinces of the Arabian Peninsula, 1982: "
                + "https://pubs.usgs.gov/publication/ofr82889",
                "Geography of Iraq: https://en.wikipedia.org/wiki/Geography_of_Iraq",
                "Geography of Syria: https://en.wikipedia.org/wiki/Geography_of_Syria"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
