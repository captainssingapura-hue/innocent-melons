package melons.innocent.earth.globe;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A tile's picture says what is land and what is sea, and which way the ground falls. */
class PaintedTest {

    /** A ridge along the equator, falling a metre for each so many degrees, with sea far from it. */
    private record Ridge() implements Relief {

        @Override
        public double metres(final double north, final double east, final double apart) {
            return 3_000 - 1_000 * Math.abs(north);
        }

        @Override
        public boolean known() {
            return true;
        }

        @Override
        public int finest() {
            return 3;
        }
    }

    private final Painted painted = new Painted(new Ridge());

    @Test
    void landAndSeaAreToldApart() {
        assertTrue(blue(painted.colour(-1)) > red(painted.colour(-1)));
        assertTrue(red(painted.colour(1)) > 0x90 && blue(painted.colour(1)) < red(painted.colour(1)));
        assertEquals(0xffffffff, painted.colour(8_849));
        assertEquals(painted.colour(-9_000), painted.colour(-10_900));
    }

    @Test
    void theSideTowardsTheLightIsLighter() {
        final int size = 65;
        final int[] north = painted.picture(new Tile(3, 15, 40), size);
        final int[] south = painted.picture(new Tile(3, 16, 40), size);
        // as far from the ridge, so as high, one falling to the north and one to the south
        assertTrue(red(north[(size - 10) * size + 30]) > red(south[9 * size + 30]));
    }

    /** A lake high on the land is water, with no colour of the land over it, and a dry one is neither. */
    @Test
    void aLakeIsWaterHoweverHighItIs() {
        final Tile tile = new Tile(3, 15, 40);
        final int red = 0xffff0000;
        final int middle = 9 * 4 + 4;
        final int land = new Painted(new Ridge(), (north, east) -> red, (north, east, metres, apart) -> 0).picture(tile,
                9)[middle];
        final int lake = new Painted(new Ridge(), (north, east) -> red, (north, east, metres, apart) -> 20).picture(
                tile, 9)[middle];
        final int dry = new Painted(new Ridge(), (north, east) -> red, (north, east, metres, apart) -> Water.DRY)
                .picture(tile, 9)[middle];
        assertTrue(red(land) > blue(land) && blue(lake) > red(lake));
        // in full light both are white
        assertTrue(red(dry) >= blue(dry) && blue(dry) > blue(land));
    }

    @Test
    void anUnmeasuredEarthIsOneColour() {
        final int[] plain = new Painted(new Unmeasured()).picture(new Tile(0, 1, 3), 9);
        assertEquals(1, java.util.Arrays.stream(plain).distinct().count());
    }

    private int red(final int colour) {
        return colour >> 16 & 0xff;
    }

    private int blue(final int colour) {
        return colour & 0xff;
    }
}
