package melons.innocent.grounds.real;

import melons.innocent.grounds.works.Borne;
import melons.innocent.grounds.works.Sited;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The glass tower at Mount Everest's base camp: it stands about as high over the sea as the camp does, on a
 * groundwork whose piers reach the solid layer under everything it bears.
 * Passed over where the elevation cache is empty.
 */
class CampTest {

    @Test
    void theTowerStandsAtBaseCampsHeightOnPiersThatReachTheSolidLayer() {
        final Elevation elevation = new Elevation();
        final Place where = new Place("everest");
        Assumptions.assumeTrue(elevation.has(where.southmost(), where.westmost()) && elevation.has(
                where.northmost(), where.eastmost()), "the elevation cache has not the files");
        final RealLand real = new Gathering(where).land(0);
        final Sited sited = new Camp(real).sited();
        assertEquals(1, sited.plots().size());
        final Sited.Plot plot = sited.plots().getFirst();
        final double overTheSea = plot.site().foot() / 100 + real.heights().base();
        assertTrue(overTheSea > 5_200 && overTheSea < 5_450, "base camp is some 5,360 m over the sea: " + overTheSea);
        assertEquals(List.of(), new Borne(sited.bears(plot), sited.anchors(plot), sited.relief(), plot.site())
                .problems());
    }
}
