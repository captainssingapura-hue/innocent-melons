package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The grids countries survey on, against what is published of them. */
class GridTest {

    /** The spot the Ordnance Survey works through in its guide: a water tower at Caister. */
    private static final double EAST = 651_409.903;
    private static final double NORTH = 313_177.270;

    @Test
    void theMapOfBritainIsTheOrdnanceSurveysOwnToAMillimetre() {
        final double radius = 6_377_563.396;
        final Mercator map = new Mercator(radius, 1 - 6_356_256.909 / radius, 0.9996012717, -2);
        final Grid.On on = map.on(52 + 39 / 60.0 + 27.2531 / 3600, 1 + 43 / 60.0 + 4.5177 / 3600);
        assertEquals(EAST, 400_000 + on.east(), 2e-3);
        assertEquals(NORTH, -100_000 + on.north() - map.on(49, -2).north(), 2e-3);
    }

    @Test
    void aSpotAsTheEarthIsMeasuredNowIsOnTheBritishGridToSomeMetres() {
        final Grid.On on = new BritishGrid().on(52 + 39 / 60.0 + 28.8282 / 3600, 1 + 42 / 60.0 + 57.8663 / 3600);
        assertEquals(EAST, on.east(), 4);
        assertEquals(NORTH, on.north(), 4);
    }

    @Test
    void aGridIsKnownByItsNumber() {
        assertEquals(Optional.of(new BritishGrid()), new GridNumber(27_700).grid());
        assertEquals(Optional.of(new Utm(32)), new GridNumber(25_832).grid());
        assertEquals(Optional.of(new Utm(48)), new GridNumber(32_648).grid());
        assertEquals(Optional.empty(), new GridNumber(4_326).grid());
        assertEquals(Optional.empty(), new GridNumber(32_661).grid());
    }
}
