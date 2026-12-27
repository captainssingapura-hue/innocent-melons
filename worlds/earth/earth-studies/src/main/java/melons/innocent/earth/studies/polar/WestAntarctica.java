package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * West Antarctica in regions, with the Transantarctic Mountains and the ice behind them. Its edges are only how
 * far it goes, and nobody's claim.
 */
record WestAntarctica() {

    /** It as it stands. */
    Study study() {
        return new Study("West Antarctica and the Transantarctic Mountains in regions", "After the parts in common "
                + "use: the Transantarctic Mountains, the great shelves, Marie Byrd Land, the Ellsworth "
                + "Mountains and the Antarctic Peninsula. How they are cut is ours; the ground is what the ice "
                + "is known or thought to lie on. Where the lines run and the climate are from general "
                + "knowledge. A small round about the pole itself is left out.",
                new Spot(-82, 250), 6400, new WestAntarcticBorders().all(),
                new WestAntarcticRegions().all(),
                new WestAntarcticPlaces().all(), List.of(
                "Geography of Antarctica: https://www.wikipedia.org/wiki/Geography_of_Antarctica",
                "Transantarctic Mountains: https://en.wikipedia.org/wiki/Transantarctic_Mountains",
                "West Antarctica: https://www.wikipedia.org/wiki/West_Antarctica"));
    }
}
