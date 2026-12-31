package melons.innocent.core.wing;

import melons.innocent.core.air.Blades;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A propeller of 2.56 metres on 410 kilowatts, turned at 2,000 a minute. */
class AirscrewTest {

    private static final double WATTS = 410_000;
    private final Airscrew screw = new Airscrew(new Blades(1.28, 0.66, 0), new Spot(0, 0, 1), 209);

    private Airscrew.Does at(final double fast, final double watts) {
        return screw.does(watts, new Spot(0, 0, fast), 1.2);
    }

    @Test
    void itPullsHardestStandingAndAtSpeedMostOfItsPowerPulls() {
        final double standing = at(0, WATTS).pulls();
        assertTrue(standing > 7_500 && standing < 11_000, () -> "standing " + standing);
        final double share = at(60, WATTS).pulls() * 60 / WATTS;
        assertTrue(share > 0.75 && share < 0.88, () -> "of its power " + share);
    }

    @Test
    void itBlowsTheAirBackTheHarderTheSlowerItGoes() {
        assertTrue(at(0, WATTS).blows() > 35);
        assertTrue(at(60, WATTS).blows() < 15);
    }

    @Test
    void withNoPowerItHoldsBackAndBlowsNothing() {
        assertTrue(at(50, 0).pulls() < -200);
        assertEquals(0, at(50, 0).blows());
    }
}
