package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * Iran and Afghanistan in regions: the high land between the Zagros and the Hindu Kush, with what rims it. Its
 * edges are how far it goes, and no country's border.
 */
record IranAndAfghanistan() {

    /** It as it stands. */
    Study study() {
        return new Study("Iran and Afghanistan in regions", "After the parts geologists cut Iran into since "
                + "Stocklin, 1968, as an encyclopedia tells of them, and the regions of Afghanistan in common "
                + "use, joined and cut by us. Where the lines run and the climate are from general knowledge. "
                + "Its edges are only how far it goes, and no country's border.",
                new Spot(33, 59.5), 2900, all(new IranianBorders().all(), new AfghanBorders().all()),
                all(new IranianRegions().all(), new AfghanRegions().all()),
                all(new IranianPlaces().all(), new AfghanPlaces().all()), List.of(
                "Geology of Iran, after Stocklin, 1968, seen in a search summary only: Encyclopaedia Iranica",
                "Geography of Afghanistan: https://en.wikipedia.org/wiki/Geography_of_Afghanistan"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
