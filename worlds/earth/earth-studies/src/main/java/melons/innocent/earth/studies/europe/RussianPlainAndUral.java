package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * The Russian plain and the Ural in regions, from the Baltic to the eastern foot of the Ural and from the Arctic
 * Ocean to the Black Sea and the Manych. Its edges are how far it goes, and no country's border.
 */
record RussianPlainAndUral() {

    /** It as it stands. */
    Study study() {
        return new Study("The Russian plain and the Ural in regions", "After the uplands and low plains that "
                + "Russian and Ukrainian geographers name in common, and after how far the last ice came. How "
                + "they are cut is ours. Where the lines run and the climate are from general knowledge. Its "
                + "edges are only how far it goes, and no country's border.",
                new Spot(59, 43), 4100, all(new NorthernPlainBorders().all(),
                new SouthernPlainBorders().all()),
                all(new NorthernPlainRegions().all(), new SouthernPlainRegions().all()),
                all(new NorthernPlainPlaces().all(), new SouthernPlainPlaces().all()), List.of(
                "East European Plain: https://en.wikipedia.org/wiki/East_European_Plain",
                "Geography of Ukraine: https://en.wikipedia.org/wiki/Geography_of_Ukraine",
                "Ural Mountains: https://en.wikipedia.org/wiki/Ural_Mountains"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
