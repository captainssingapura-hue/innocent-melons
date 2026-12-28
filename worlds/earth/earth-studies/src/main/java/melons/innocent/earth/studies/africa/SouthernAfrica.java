package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * Southern Africa in regions, from the lower Congo to the Cape. Its edges are how far it goes, and no country's
 * border.
 */
record SouthernAfrica() {

    /** It as it stands. */
    Study study() {
        return new Study("Southern Africa in regions", "After the high plateau and its Great Escarpment, the "
                + "Kalahari basin inside it and the coast lands below it, in common use since King; for South "
                + "Africa the thirty-four provinces of Partridge and others were seen in a summary only and are "
                + "not followed one by one. Where the lines run and the climate are from general knowledge. Its "
                + "edges are only how far it goes, and no country's border.",
                new Spot(-20.5, 24.5), 3500, all(new NorthernPlateauBorders().all(),
                new SouthernPlateauBorders().all()),
                all(new NorthernPlateauRegions().all(), new SouthernPlateauRegions().all()),
                all(new NorthernPlateauPlaces().all(), new SouthernPlateauPlaces().all()), List.of(
                "Geomorphic provinces of South Africa, abstract: "
                + "https://researchspace.csir.co.za/items/c3e73117-31a3-4271-ae4c-7c930f698c81",
                "Great Escarpment, Southern Africa: "
                + "https://en.wikipedia.org/wiki/Great_Escarpment,_Southern_Africa"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
