package melons.innocent.maps.land;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A hill as a map shows it: at every pixel as high as the land there is, as steep, and covered as it is; and as
 * painted, brighter on its north-west side than on its south-east, dark along its contours and nowhere between.
 */
class SeenTest {

    private static final int WIDE = 400;
    private static final int TALL = 300;
    private static final double SEA = 100_000;
    private static final int PAPER = 0xfff4f2ec;

    private final Relief hill = new Cone(300, 200, 4).land();
    private final Looking at = new Looking(300, 200, 0.2);

    @Test
    void everyPixelIsAsHighAndAsSteepAsTheLandIsThereHoweverFineTheWindow() {
        for (final double fine : new double[] {1, 1.5}) {
            final Seen seen = new Seen(hill, SEA, at, (int) (WIDE * fine), (int) (TALL * fine), fine);
            for (final int[] pixel : new int[][] {{0, 0}, {50, 220}, {390, 12}, {333, 299}}) {
                final double east = at.east((pixel[0] + 0.5) / fine, WIDE);
                final double north = at.north((pixel[1] + 0.5) / fine, TALL);
                assertEquals((hill.high(100 * east, 100 * north) + SEA) / 100, seen.metres(pixel[0], pixel[1]), 1e-6);
                assertEquals(0.25, Math.hypot(seen.eastward(pixel[0], pixel[1]), seen.northward(pixel[0], pixel[1])),
                        0.002);
            }
            assertTrue(seen.eastward(0, (int) (TALL * fine) / 2) > 0.2, "west of its top the hill rises to the east");
            assertTrue(seen.northward((int) (WIDE * fine) / 2, 0) < -0.2, "north of it, it falls to the north");
        }
    }

    @Test
    void itIsCoveredAsTheLandSaysAndEndsWhereTheLandDoes() {
        final Seen seen = new Seen(hill, SEA, at, WIDE, TALL, 1);
        assertEquals(Ground.SNOW, seen.cover(WIDE / 2, TALL / 2));
        assertEquals(Ground.GRASS, seen.cover(5, 5));
        final Seen edge = new Seen(hill, SEA, new Looking(2_000, 1_000, 0.2), WIDE, TALL, 1);
        assertTrue(edge.on(WIDE / 2 - 2, TALL / 2 + 2));
        assertFalse(edge.on(WIDE / 2 + 2, TALL / 2 + 2));
        assertFalse(edge.on(WIDE / 2 - 2, TALL / 2 - 2));
        final int[] pixels = new Painted(true, true, true).of(edge, new Contours(0.2), 1);
        assertEquals(PAPER, pixels[0]);
        assertNotEquals(PAPER, pixels[(TALL - 1) * WIDE]);
    }

    @Test
    void itIsLitFromTheNorthWest() {
        final Seen seen = new Seen(hill, SEA, at, WIDE, TALL, 1);
        final int[] lit = new Painted(false, true, false).of(seen, new Contours(0.2), 1);
        assertTrue(bright(lit, WIDE / 2 - 60, TALL / 2 - 60) > bright(lit, WIDE / 2 + 60, TALL / 2 + 60) + 60);
    }

    @Test
    void aContourIsWhereTheLandIsSoHighAndNowhereElse() {
        final Contours every = new Contours(50);
        final Seen seen = new Seen(hill, SEA, at, WIDE, TALL, 1);
        final int[] plain = new Painted(false, false, false).of(seen, every, 1);
        final int[] lined = new Painted(false, false, true).of(seen, every, 1);
        int dark = 0;
        for (int k = 0; k < lined.length; k++) {
            final double off = Math.abs(Math.IEEEremainder(seen.metres(k % WIDE, k / WIDE), 50));
            // the hill falls 1.25 m a pixel, and no line is two pixels wide
            assertTrue(off < 2 || lined[k] == plain[k], "drawn on, " + off + " m off a contour");
            dark += lined[k] != plain[k] ? 1 : 0;
        }
        assertTrue(dark > 1_000, "pixels of contours: " + dark);
    }

    @Test
    void contoursAreFurtherApartTheFurtherOffTheMapIsLookedAt() {
        assertEquals(10, new Contours(2.0).every());
        assertTrue(new Contours(0.02).every() > new Contours(0.2).every());
        assertEquals(500, new Contours(0.004).every());
    }

    private int bright(final int[] pixels, final int across, final int down) {
        final int colour = pixels[down * WIDE + across];
        return (colour >> 16 & 0xff) + (colour >> 8 & 0xff) + (colour & 0xff);
    }
}
