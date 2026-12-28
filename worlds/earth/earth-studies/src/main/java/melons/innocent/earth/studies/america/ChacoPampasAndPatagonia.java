package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * The plains east of the southern Andes in regions, from the Chaco to Tierra del Fuego, with the Falklands or
 * Malvinas. Its edges are how far it goes, and no country's border.
 */
record ChacoPampasAndPatagonia() {

    /** It as it stands. */
    Study study() {
        return new Study("The Chaco, the Pampas and Patagonia in regions", "After the geological provinces of "
                + "Argentina in common use, of which search summaries and our own knowledge were used: the "
                + "Chaco, the Pampean ranges, the Pampas, the massifs and basins of Patagonia. How they are cut "
                + "is ours. Where the lines run and the climate are from general knowledge. Its edges are only "
                + "how far it goes, and no country's border.",
                new Spot(-36, -64), 4300, new ChacoToPatagoniaBorders().all(),
                new ChacoToPatagoniaRegions().all(),
                new ChacoToPatagoniaPlaces().all(), List.of(
                "Geology of Argentina: https://www.wikipedia.org/wiki/Geology_of_Argentina"));
    }
}
