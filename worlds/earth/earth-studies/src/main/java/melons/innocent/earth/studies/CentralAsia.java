package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/**
 * Central Asia in regions, from the Caspian Sea to the Altai and the Pamir. It is written in two parts, the plains and
 * the mountains, and is one study all the same: a line between the two is in one of them only.
 */
record CentralAsia() {

    /** It as it stands. */
    Study study() {
        return new Study("Central Asia in regions", "From the Caspian Sea to the Altai and the Pamir, after "
                + "the way the lectures of Vitchenko part the plains from the mountains and name what is in "
                + "each. Many of the regions are cut or joined by us. Where the lines run and the climate are "
                + "from general knowledge. Its edges are only how far it goes, and no country's border.",
                new Spot(45, 67), 3700, both(new TuranPlainBorders().all(),
                new CentralAsianMountainsBorders().all()), both(new TuranPlainRegions().all(),
                new CentralAsianMountainsRegions().all()), both(new TuranPlainPlaces().all(),
                new CentralAsianMountainsPlaces().all()), List.of(
                "Vitchenko, Physical geography of the CIS, the Asian part, lectures in Russian: "
                + "https://elib.bsu.by/handle/123456789/40891"));
    }

    private <T> List<T> both(final List<T> one, final List<T> other) {
        return Stream.concat(one.stream(), other.stream()).toList();
    }
}
