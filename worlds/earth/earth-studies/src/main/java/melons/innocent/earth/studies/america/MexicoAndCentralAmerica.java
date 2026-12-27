package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * Mexico and Central America in regions, from the Rio Grande to the foot of the Darien. Its edges are how far it
 * goes, and no country's border.
 */
record MexicoAndCentralAmerica() {

    /** It as it stands. */
    Study study() {
        return new Study("Mexico and Central America in regions", "After the fifteen physiographic provinces of "
                + "the Mexican survey, whose number was seen in search summaries and whose names are from our "
                + "own knowledge; for Central America after the volcanic line, the old highlands and the low "
                + "coasts in common use. Where the lines run and the climate are from general knowledge. Its "
                + "edges are only how far it goes, and no country's border.",
                new Spot(19.5, -97), 3900, all(new MexicanBorders().all(),
                new CentralAmericanBorders().all()),
                all(new MexicanRegions().all(), new CentralAmericanRegions().all()),
                all(new MexicanPlaces().all(), new CentralAmericanPlaces().all()), List.of(
                "Physiographic provinces of Mexico, in Spanish: "
                + "https://paot.org.mx/centro/inegi/amb1997/capitulo2-1-4.pdf",
                "Central America: https://en.wikipedia.org/wiki/Central_America"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
