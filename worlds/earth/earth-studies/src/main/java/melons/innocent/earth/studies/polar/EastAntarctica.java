package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * East Antarctica in regions, from Coats Land to Victoria Land. Its edges are only how far it goes, and nobody's
 * claim.
 */
record EastAntarctica() {

    /** It as it stands. */
    Study study() {
        return new Study("East Antarctica in regions", "After the parts in common use: the high ice, the mountains "
                + "of Queen Maud Land, Enderby Land, the trough of the Lambert Glacier and the slope of Wilkes "
                + "Land. How they are cut is ours; the ground is what the ice is known or thought to lie on. "
                + "Where the lines run and the climate are from general knowledge. A small round about the pole "
                + "itself is left out.",
                new Spot(-76, 70), 5800, new EastAntarcticBorders().all(),
                new EastAntarcticRegions().all(),
                new EastAntarcticPlaces().all(), List.of(
                "Geography of Antarctica: https://www.wikipedia.org/wiki/Geography_of_Antarctica",
                "Geology of Antarctica: https://www.wikipedia.org/wiki/Geology_of_Antarctica"));
    }
}
