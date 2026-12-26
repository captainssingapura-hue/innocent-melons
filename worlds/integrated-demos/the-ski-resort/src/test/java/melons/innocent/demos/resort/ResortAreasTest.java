package melons.innocent.demos.resort;

import melons.innocent.road.runs.Area;
import melons.innocent.road.runs.SkiArea;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The resort's marked areas: each the ground of a joint the design has, and the summit platform as large as it was
 * marked and holding the summit building and the upper stations of the two lifts well within it; the third stands at
 * its edge.
 */
class ResortAreasTest {

    @Test
    void theSummitPlatformIsTheGroundOfThePeakAndHoldsItsStations() {
        final SkiArea design = new ResortRuns().area();
        final Area platform = new ResortAreas().areas().getFirst();
        for (final Area area : new ResortAreas().areas()) {
            area.joint().ifPresent(joint -> assertTrue(design.joint(joint).isPresent(), joint));
        }
        assertEquals(9_900, platform.squareMetres(111_073, 82_660), 300);
        assertTrue(platform.holds(42.09866, 127.48983), "the generals' lift's upper station");
        assertTrue(platform.holds(42.09829, 127.48888), "the dragons'");
        assertTrue(platform.holds(42.09837, 127.48958), "the summit building");
    }
}
