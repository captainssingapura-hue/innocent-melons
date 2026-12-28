package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * The north of South America in regions, from the Darien to the mouth of the Orinoco and the Guianas, with the
 * Galapagos. Its edges are how far it goes, and no country's border.
 */
record NorthernAndesAndGuianas() {

    /** It as it stands. */
    Study study() {
        return new Study("The northern Andes and the Guianas in regions", "After the three chains of the Colombian "
                + "Andes, the plains of the Orinoco and the tablelands of the Guianas, in common use. How they "
                + "are cut is ours. Where the lines run and the climate are from general knowledge. Its edges "
                + "are only how far it goes, and no country's border.",
                new Spot(4.5, -69), 3600, new NorthAndeanBorders().all(),
                new NorthAndeanRegions().all(),
                new NorthAndeanPlaces().all(), List.of(
                "Natural regions of Colombia: https://en.wikipedia.org/wiki/Natural_regions_of_Colombia",
                "Guiana Shield: https://en.wikipedia.org/wiki/Guiana_Shield"));
    }
}
