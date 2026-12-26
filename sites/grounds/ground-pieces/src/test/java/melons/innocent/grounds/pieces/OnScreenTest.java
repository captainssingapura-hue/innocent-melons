package melons.innocent.grounds.pieces;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * How many pixels a block of land covers from any distance and any angle, and from how far it covers so many, with no
 * card: the paper's own figures; straight above a plain square, level a plain oblong; the one the other's inverse; and
 * nearer the lower it is looked at from, wherever what stands is lower than the block is wide.
 */
class OnScreenTest {

    private final Pixel pixel = new Pixel();
    private final OnScreen wood = new OnScreen(250, 10);
    private final double pixels = wood.pixels(4_000, 90, pixel);

    @Test
    void thePapersFiguresComeOutAsThePaperHasThem() {
        assertEquals(0.000428, pixel.angle(), 5e-7);
        assertEquals(21_300, pixels, 50);
        assertEquals(4_000, wood.metres(pixels, 90, pixel), 1e-6);
        assertEquals(3_430, wood.metres(pixels, 45, pixel), 5);
        assertEquals(2_180, wood.metres(pixels, 15, pixel), 5);
        assertEquals(1_430, wood.metres(pixels, 5, pixel), 5);
        assertEquals(800, wood.metres(pixels, 0, pixel), 5);
        assertEquals(1_960, new OnScreen(250, 60).metres(pixels, 0, pixel), 5);
        assertEquals(620, new OnScreen(250, 6).metres(pixels, 0, pixel), 5);
    }

    @Test
    void straightAboveItIsAPlainSquareAndLevelAsWideAsItIsByAsHighAsWhatStandsOnIt() {
        final double each = 250 / (3_000 * pixel.angle());
        assertEquals(each * each, wood.pixels(3_000, 90, pixel), 1e-6);
        assertEquals(each * each, new OnScreen(250, 90).pixels(3_000, 90, pixel), 1e-6, "however high what stands is");
        assertEquals(each * 10 / (3_000 * pixel.angle()), wood.pixels(3_000, 0, pixel), 1e-6);
        assertEquals(0, new OnScreen(250, 0).pixels(3_000, 0, pixel), 0, "and bare ground seen level is nothing");
        assertEquals(wood.wide(900, pixel) * wood.tall(900, 30, pixel), wood.pixels(900, 30, pixel), 1e-9);
    }

    @Test
    void theDistanceForSoManyPixelsAndThePixelsFromSoFarOffAreEachOthersInverse() {
        for (final double across : new double[] {250, 500, 1_000}) {
            for (final double high : new double[] {1, 10, 60}) {
                for (double angle = 0; angle <= 90; angle += 7.5) {
                    final OnScreen block = new OnScreen(across, high);
                    for (final double metres : new double[] {120, 1_000, 17_000}) {
                        assertEquals(metres, block.metres(block.pixels(metres, angle, pixel), angle, pixel), metres
                                * 1e-12);
                    }
                    assertEquals(block.pixels(500, angle, pixel) / 4, block.pixels(1_000, angle, pixel), 1e-6,
                            "twice as far, a quarter");
                }
            }
        }
    }

    @Test
    void theLowerItIsSeenFromTheNearerItHasToBeToCoverAsMuch() {
        double last = 0;
        for (double angle = 0; angle <= 85; angle += 5) {
            final double metres = wood.metres(pixels, angle, pixel);
            assertTrue(metres > last, angle + " degrees: " + metres + " after " + last);
            last = metres;
        }
        // past the angle whose tangent is the block's width over what stands, it looks a very little less tall again
        final double fullest = Math.toDegrees(Math.atan(250.0 / 10));
        assertTrue(wood.upright(fullest) > wood.upright(90) && wood.upright(fullest) > wood.upright(fullest - 1));
        assertEquals(Math.hypot(250, 10), wood.upright(fullest), 1e-9);
    }

    @Test
    void onFootTheEyeIsWhereItsOwnHeightAndTheDistanceAgreeEvenForBareGround() {
        for (final double high : new double[] {0, 6, 10, 60}) {
            final OnScreen block = new OnScreen(250, high);
            final double metres = block.afoot(pixels, 1.7, pixel);
            assertEquals(pixels, block.pixels(metres, block.over(metres, 1.7), pixel), pixels * 1e-9);
            assertTrue(metres > block.metres(pixels, 0, pixel), "a little of the ground is seen besides");
        }
        assertEquals(wood.metres(pixels, 0, pixel), wood.afoot(pixels, 1.7, pixel), 25);
    }

    @Test
    void everyOneOfTheViewsCoversAsManyPixelsAsFromStraightAbove() {
        final Alike alike = new Alike(wood, 4_000, pixel);
        final List<Alike.From> all = alike.all();
        assertEquals(List.of(90.0, 45.0, 15.0, 5.0), all.stream().limit(4).map(Alike.From::angle).toList());
        assertTrue(all.getLast().afoot() && all.getLast().angle() < 0.2);
        for (final Alike.From from : all) {
            assertEquals(pixels, wood.pixels(from.metres(), from.angle(), pixel), pixels * 1e-9);
        }
        // a picture of any height, its pixels as large as the window's
        assertEquals(48, pixel.field(2_080, 1), 1e-12);
        assertEquals(pixel.angle(), new Pixel(pixel.field(400, 1), 400).angle(), 1e-15);
        assertEquals(pixel.angle() / 3, new Pixel(pixel.field(400, 3), 400).angle(), 1e-15);
    }

    @Test
    void whatCoversAPictureIsCountedPixelByPixelAndToldWhereItReachesTheEdge() {
        final int[] picture = new int[40 * 20];
        Arrays.fill(picture, 0xffff00ff);
        assertEquals(new Covered(0, 0, 0, true), new Covered(picture, 40, 20));
        for (int y = 8; y < 12; y++) {
            for (int x = 15; x < 25; x++) {
                picture[40 * y + x] = 0xff336633;
            }
        }
        assertEquals(new Covered(40, 5, 2, true), new Covered(picture, 40, 20));
        picture[0] = 0xffffffff;
        assertFalse(new Covered(picture, 40, 20).whole());
    }

    @Test
    void whatIsNoBlockNorAnyWayOffIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new OnScreen(0, 10));
        assertThrows(IllegalArgumentException.class, () -> wood.pixels(0, 10, pixel));
        assertThrows(IllegalArgumentException.class, () -> wood.metres(pixels, 91, pixel));
        assertThrows(IllegalArgumentException.class, () -> new Pixel(180, 100));
    }
}
