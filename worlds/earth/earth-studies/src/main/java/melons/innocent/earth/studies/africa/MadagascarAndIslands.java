package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/** Madagascar in regions, with the Comoros, the Mascarenes and the Seychelles. */
record MadagascarAndIslands() {

    /** It as it stands. */
    Study study() {
        return new Study("Madagascar and the islands round it in regions", "After the high plateau of Madagascar, "
                + "its steep eastern side and the basins of the west, in common use, with the Comoros, the "
                + "Mascarenes and the Seychelles. How they are cut is ours. Where the lines run and the climate "
                + "are from general knowledge.",
                new Spot(-16.5, 50), 2700, new MadagascanBorders().all(),
                new MadagascanRegions().all(),
                new MadagascanPlaces().all(), List.of(
                "Geography of Madagascar: https://en.wikipedia.org/wiki/Geography_of_Madagascar"));
    }
}
