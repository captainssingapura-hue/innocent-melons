package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.globe.Water;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A lake is where the land has it, however roughly it is drawn, and as high as its water. */
class FittingTest {

    private static final Spot MIDDLE = new Spot(10, 20);
    private static final double ROUND = 0.25;

    /**
     * A round hollow with a lake in it, the land rising from its shore.
     *
     * @param level how high the water is
     * @param bed   whether the heights are those of the bed, and not of the water
     */
    private record Hollow(double level, boolean bed) implements Relief {

        @Override
        public double metres(final double north, final double east, final double apart) {
            final double out = Math.hypot(north - MIDDLE.north(), east - MIDDLE.east()) - ROUND;
            return Math.floor(out < 0 && !bed ? level : level + 1 + 2_000 * out) + 0.5;
        }

        @Override
        public boolean known() {
            return true;
        }

        @Override
        public int finest() {
            return 5;
        }
    }

    /** A square, its sides so long and its middle so far east of the lake's. */
    private Outline square(final double side, final double off, final Outline.Kind kind) {
        final double south = MIDDLE.north() - side / 2;
        final double west = MIDDLE.east() + off - side / 2;
        return new Outline("Round Lake", kind, List.of(List.of(new Spot(south, west), new Spot(south + side, west),
                new Spot(south + side, west + side), new Spot(south, west + side), new Spot(south, west))));
    }

    private double round() {
        final double side = Math.toRadians(ROUND) * Spot.RADIUS_KM;
        return Math.PI * side * side * Math.cos(Math.toRadians(MIDDLE.north()));
    }

    @Test
    void levelWaterIsFollowedToItsShore() {
        final Lake lake = new Fitting(new Hollow(300, false)).of(square(0.45, 0.02, Outline.Kind.LAKE)).orElseThrow();
        assertFalse(lake.bed());
        assertEquals(300.5, lake.level());
        assertEquals(round(), lake.km(), 0.02 * round());
        assertTrue(lake.covers(10, 20.24) && lake.covers(10.24, 20) && !lake.covers(10, 20.26));
    }

    /** Where the bed is what is known, the water is as high as the land along the shore on the map. */
    @Test
    void aLakeKnownByItsBedIsFilledToItsShore() {
        final Lake lake = new Fitting(new Hollow(300, true)).of(square(0.46, 0, Outline.Kind.LAKE)).orElseThrow();
        assertTrue(lake.bed());
        assertEquals(300, lake.level(), 60);
        assertEquals(round(), lake.km(), 0.15 * round());
    }

    @Test
    void theWaterIsAsDeepAsItsBedIsLow() {
        final Relief relief = new Hollow(300, true);
        final Lakes lakes = new Lakes(List.of(square(0.46, 0, Outline.Kind.LAKE)), relief);
        final double bed = relief.metres(10, 20, 0);
        assertEquals(lakes.all().getFirst().level() - bed, lakes.depth(10, 20, bed, 0));
        assertEquals(0, lakes.depth(10, 20.4, 500, 0));
        assertEquals("Round Lake", lakes.at(MIDDLE).orElseThrow().name());
    }

    @Test
    void aDryLakeHasNoWater() {
        final Lakes lakes = new Lakes(List.of(square(0.45, 0, Outline.Kind.DRY)), new Hollow(300, false));
        assertEquals(Water.DRY, lakes.depth(10, 20, 300.5, 0));
    }

    /** One of some two thousand square kilometres is not seen where dots are a degree apart. */
    @Test
    void aLakeTooSmallToBeSeenIsLeftOut() {
        final Lakes lakes = new Lakes(List.of(square(0.45, 0, Outline.Kind.LAKE)), new Hollow(300, false));
        assertTrue(lakes.depth(10, 20, 300.5, 0.1) > 0);
        assertEquals(0, lakes.depth(10, 20, 300.5, 1));
    }
}
