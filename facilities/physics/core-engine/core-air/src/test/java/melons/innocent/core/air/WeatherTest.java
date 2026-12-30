package melons.innocent.core.air;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The air of a place. */
class WeatherTest {

    private final Spot here = new Spot(120, 50, -340);

    @Test
    void aWindFromTheWestGoesEastAndFasterHigherUp() {
        final Weather weather = new Weather(Math.toRadians(270), 8, 0);
        final Spot low = weather.goes(here, 10, 3);
        assertEquals(8, low.across(), 1e-9);
        assertEquals(0, low.along(), 1e-9);
        assertTrue(weather.goes(here, 200, 3).across() > 11);
    }

    @Test
    void itsGustsComeAndGoAboutTheSameWindAndAreTheSameWheneverAsked() {
        final Weather weather = new Weather(0, 10, 0.4);
        double all = 0;
        double most = 0;
        for (int second = 0; second < 2_000; second++) {
            final double fast = -weather.goes(here, 10, second).along();
            all += fast / 2_000;
            most = Math.max(most, fast);
        }
        assertEquals(10, all, 0.5);
        assertTrue(most > 12 && most <= 14.001, "at its hardest " + most);
        assertEquals(weather.goes(here, 40, 7), weather.goes(here, 40, 7));
    }

    @Test
    void theAirIsAThirdThinnerNearlyFourKilometresUp() {
        assertEquals(1.2, new Weather().thick(0), 1e-9);
        assertEquals(0.69 * 1.2, new Weather().thick(3_700), 0.01);
    }
}
