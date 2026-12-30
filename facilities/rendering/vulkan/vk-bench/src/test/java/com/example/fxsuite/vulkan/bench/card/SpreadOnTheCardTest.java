package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.render.Formed;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Light spread under what says it spreads it, on the card: two cards side by side forty centimetres from the eye, a
 * pale one on the left and a dark one on the right, meeting down the picture's middle.
 */
class SpreadOnTheCardTest {

    private static final int WIDTH = 320;
    private static final int HEIGHT = 240;
    private static final double SUN = 32_000;
    private static final double SKY = 4_000;
    /** A pixel of the pale card just beside where the cards meet, and one well away from it. */
    private static final int AT_THE_EDGE = 159;
    private static final int WELL_WITHIN = 110;

    private final Laid laid = new Laid();
    private final Camera camera = new Camera(new Vec3(0, 0, -40), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
            new Vec3(0, 0, 1), 48, 10);
    private final Light noon = new Light(new Vec3(0, 0, 1), new Vec3(SUN, SUN, SUN), new Vec3(SKY, SKY, SKY));

    @Test
    void whereBothCardsSpreadLightThePaleOneIsDarkerBesideTheDarkOneAndAsItWasWellAwayFromIt() {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Developing developing = new Developing(card); Formed pale = formed(card, 0.8, 1);
             Formed dark = formed(card, 0.1, 1)) {
            final int[] plain = drawn(canvas, developing, false, pale, dark, 0);
            final int[] spread = drawn(canvas, developing, true, pale, dark, 0);
            assertTrue(red(spread, AT_THE_EDGE) < red(plain, AT_THE_EDGE) - 4, "beside the dark card the pale "
                    + "one was " + red(plain, AT_THE_EDGE) + " and is " + red(spread, AT_THE_EDGE));
            assertEquals(red(plain, WELL_WITHIN), red(spread, WELL_WITHIN), 1);
            assertEquals(List.of(), card.heard());
        }
    }

    @Test
    void whatSpreadsNoLightIsThePictureItWasToTheLastPixel() {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Developing developing = new Developing(card); Formed pale = formed(card, 0.8, 0);
             Formed dark = formed(card, 0.1, 0)) {
            assertArrayEquals(drawn(canvas, developing, false, pale, dark, 0),
                    drawn(canvas, developing, true, pale, dark, 0));
            assertEquals(List.of(), card.heard());
        }
    }

    @Test
    void nothingIsTakenFromWhatSpreadsNoLightNorFromWhatLiesFarBehind() {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Developing developing = new Developing(card); Formed pale = formed(card, 0.8, 1);
             Formed dull = formed(card, 0.1, 0); Formed dark = formed(card, 0.1, 1)) {
            final int[] plain = drawn(canvas, developing, false, pale, dull, 0);
            final int[] beside = drawn(canvas, developing, true, pale, dull, 0);
            assertEquals(red(plain, AT_THE_EDGE), red(beside, AT_THE_EDGE), 1, "beside what spreads none");
            assertEquals(red(plain, AT_THE_EDGE + 6), red(beside, AT_THE_EDGE + 6), "what spreads none");
            final int[] before = drawn(canvas, developing, false, pale, dark, 30);
            final int[] behind = drawn(canvas, developing, true, pale, dark, 30);
            assertEquals(red(before, AT_THE_EDGE), red(behind, AT_THE_EDGE), 1, "before what lies far behind");
            assertEquals(List.of(), card.heard());
        }
    }

    private Formed formed(final Card card, final double share, final double scatters) {
        return new Formed(card, new Look(laid, new Surface(new Colour(share, share, share), List.of(),
                new Colour(0, 0, 0), 1).scattering(scatters)), new Cuboid(1, 1, 1).formed());
    }

    /** The two cards, the right one so far {@code behind} the left, with light spread or not. */
    private int[] drawn(final Canvas canvas, final Developing developing, final boolean spread, final Formed left,
                        final Formed right, final double behind) {
        developing.told(canvas, new Asked.Brightness(true, true, 0, 0), noon);
        if (spread) {
            developing.spreading(camera, HEIGHT);
        } else {
            developing.unspread();
        }
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, noon).brightened(true)
                .filling((double) WIDTH / HEIGHT), pass -> {
                    left.drawn(pass, new Mat4(new Vec3(-10, 0, 0)).times(new Sized(20, 60, 1).matrix()), camera, 1);
                    right.drawn(pass, new Mat4(new Vec3(40, 0, behind)).times(new Sized(80, 120, 1).matrix()),
                            camera, 1);
                    pass.laidOver();
                });
        return canvas.pixels();
    }

    /** How red the pixel {@code across} the picture's middle row is, of 255. */
    private int red(final int[] pixels, final int across) {
        return pixels[HEIGHT / 2 * WIDTH + across] >> 16 & 0xff;
    }
}
