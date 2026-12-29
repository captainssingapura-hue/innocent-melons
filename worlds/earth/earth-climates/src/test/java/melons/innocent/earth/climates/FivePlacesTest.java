package melons.innocent.earth.climates;

import melons.innocent.grounds.climate.Climate;
import melons.innocent.grounds.climate.Leaves;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Month;
import melons.innocent.grounds.climate.Season;
import melons.innocent.grounds.climate.Snow;
import melons.innocent.grounds.climate.Working;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The places there are, by the globe as it is kept on this computer; left out where it is not. */
class FivePlacesTest {

    private final GlobeClimates globe = new GlobeClimates();
    private final Working working = new Working(globe.here());

    private double from(final double north, final double east, final int month) {
        Assumptions.assumeTrue(globe.relief().known(), "the Earth's heights are not kept here");
        return working.of(new Leaves(new Location(north, east)).with(new Season().month(), new Month(month))).value(
                working.ask(working.here().snow()), Snow.class).orElseThrow().from().orElseThrow();
    }

    @Test
    void theLakeInTheDolomitesIsSnowedInFromDecemberToApril() {
        for (final int month : new int[] {12, 1, 2, 3, 4}) {
            assertTrue(from(46.68, 12.11, month) <= 1_500, "month " + month);
        }
        assertTrue(from(46.68, 12.11, 8) > 2_700);
    }

    @Test
    void theSkiResortIsSnowedInAllWinterAndTheRidgeOnlyHighUp() {
        assertTrue(from(42.10, 127.495, 1) < 800);
        assertTrue(from(33.97, 107.55, 1) > 1_000 && from(33.97, 107.55, 1) < 2_500);
    }

    @Test
    void everestHasSnowAllYearAndMountTaiHasNoneInSummer() {
        assertTrue(from(27.9881, 86.925, 8) < 6_500);
        assertTrue(from(36.26, 117.10, 7) > 1_545);
    }

    @Test
    void theOpenSeaHasNoClimate() {
        assertEquals(java.util.Optional.empty(), globe.at(new Location(30, -40)).map(Climate::high));
    }
}
