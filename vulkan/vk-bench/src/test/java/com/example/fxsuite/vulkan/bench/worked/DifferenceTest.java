package com.example.fxsuite.vulkan.bench.worked;

import com.example.fxsuite.vulkan.bake.Difference;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Two pictures told apart, on pictures made up so that every figure is known beforehand. */
class DifferenceTest {

    private static final int SKY = 0xff80a0ff;
    private static final int WIDE = 32;
    private static final int TALL = 16;

    private Picture all(final int colour) {
        final int[] pixels = new int[WIDE * TALL];
        Arrays.fill(pixels, colour);
        return new Picture(WIDE, pixels);
    }

    /** The left half one colour, the right the sky. */
    private Picture half(final int colour) {
        final int[] pixels = new int[WIDE * TALL];
        for (int at = 0; at < pixels.length; at++) {
            pixels[at] = at % WIDE < WIDE / 2 ? colour : SKY;
        }
        return new Picture(WIDE, pixels);
    }

    @Test
    void aPictureIsNoWayApartFromItself() {
        final Difference.Apart apart = new Difference(half(0xff305020), half(0xff305020), SKY).apart();
        assertEquals(WIDE / 2 * TALL, apart.looked(), "only what is not sky in both is looked at");
        assertEquals(0, apart.most());
        assertEquals(0, apart.changed());
        assertEquals(0, apart.mean());
        assertEquals(0, apart.percent());
    }

    @Test
    void anEvenDifferenceIsAsLargeEvenedAsAtAPixelAndSaysHowMuchLighter() {
        final Difference.Apart apart = new Difference(half(0xff303030), half(0xff3c3630), SKY).apart();
        assertEquals(256, apart.changed());
        assertEquals(12, apart.most());
        assertEquals(12, apart.mean());
        assertEquals(12, apart.evened());
        assertEquals(6, apart.brighter(), 1e-9, "twelve, six and nothing, on the mean of the three");
        assertEquals(48, apart.bright(), 1e-9);
        assertEquals(12.5, apart.percent(), 1e-9);
    }

    @Test
    void grainIsGoneOnceItIsEvened() {
        final int[] pixels = new int[WIDE * TALL];
        for (int at = 0; at < pixels.length; at++) {
            pixels[at] = (at % WIDE + at / WIDE) % 2 == 0 ? 0xff505050 : 0xff303030;
        }
        final Difference.Apart apart = new Difference(all(0xff404040), new Picture(WIDE, pixels), SKY).apart();
        assertEquals(16, apart.mean());
        assertEquals(0, apart.evened());
        assertEquals(0, apart.brighter());
    }

    @Test
    void whatIsSkyInOneAloneIsLookedAtAndWhatIsHardlySkyIsNot() {
        final Difference.Apart gone = new Difference(half(0xff000000), all(SKY), SKY).apart();
        assertEquals(WIDE / 2 * TALL, gone.looked());
        assertEquals(255, gone.most());
        assertEquals(0, new Difference(all(0xff82a2ff), all(SKY), SKY).apart().looked(), "a glow is sky still");
        assertTrue(new Difference(all(SKY), all(SKY), SKY).apart().said().contains("nothing but sky"));
    }

    @Test
    void whereTheyDifferIsShownOrangeWhereLighterAndBlueWhereDarker() {
        final Picture lighter = new Difference(half(0xff303030), half(0xff404040), SKY).shown();
        assertEquals(0xff402000, lighter.at(0, 0), "sixteen, four times over");
        assertEquals(0xff181818, lighter.at(WIDE - 1, 0));
        final Picture darker = new Difference(half(0xff404040), half(0xff303030), SKY).shown();
        assertEquals(0xff002040, darker.at(0, 0));
        final Picture row = new Difference(half(0xff404040), half(0xff303030), SKY).row();
        assertEquals(3 * WIDE + 8, row.width());
        assertEquals(0xff404040, row.at(0, 0));
        assertEquals(0xff303030, row.at(WIDE + 4, 0));
        assertEquals(0xff002040, row.at(2 * WIDE + 8, 0));
    }

    @Test
    void twoPicturesOfOneViewAreAsLargeAsEachOther() {
        assertThrows(IllegalArgumentException.class, () -> new Difference(all(SKY), new Picture(1, new int[] {SKY}),
                SKY));
    }
}
