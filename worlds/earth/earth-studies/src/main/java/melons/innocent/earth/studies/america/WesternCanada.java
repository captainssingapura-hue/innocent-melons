package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * The mountains and the interior plains of western Canada in regions, with the coast of southeastern Alaska. Its
 * edges are how far it goes, and no country's border.
 */
record WesternCanada() {

    /** It as it stands. */
    Study study() {
        return new Study("Western Canada in regions", "After Bostock's physiographic regions of Canada, 1967: his "
                + "Cordillera and Interior Plains, of which search summaries and our own knowledge were used "
                + "and not the map itself; his small ones are put together. Where the lines run and the climate "
                + "are from general knowledge. Its edges are only how far it goes, and no country's border.",
                new Spot(58.5, -119), 3200, all(new CanadianMountainBorders().all(),
                new CanadianPlainsBorders().all()),
                all(new CanadianMountainRegions().all(), new CanadianPlainsRegions().all()),
                all(new CanadianMountainPlaces().all(), new CanadianPlainsPlaces().all()), List.of(
                "Physiographic Regions of Canada: https://atlas.gc.ca/phys/en/index.html",
                "Physiographic regions, Canadian Encyclopedia: "
                + "https://thecanadianencyclopedia.ca/en/article/physiographic-regions"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
