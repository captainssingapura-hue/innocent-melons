package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Packed;
import com.example.fxsuite.vulkan.form.Panel;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A stack of pictures on the card, checked by facts: a plate shows the layer it is told it wears; a layer filled again
 * shows its new picture in the next frame, and no other layer changes; one never filled is white, and so is
 * everything where a frame is drawn with no stack; a chequer of black and white seen from far off is an even grey; what
 * a stack holds is counted as the card's memory while it is open and not after; and what the card cannot keep, or
 * is not there, is refused. The validation layer says nothing of any of it.
 */
class PicturesTest {

    private static final int SIZE = 64;
    private static final int WHITE = 0xffffffff;
    private static final int BLACK = 0xff000000;
    private final Laid laid = new Laid().picturing(true);
    /** Four centimetres each way, its foot at nothing. */
    private final Mesh plate = new Panel(4, 4, 4).formed();
    private final Vec3 sky = new Vec3(0, 0, 1);
    private final Look look = new Look(laid, new Surface(worn(), List.of(), new Colour(0, 0, 0), 8));
    private final Camera near = camera(10);

    @Test
    void aPlateShowsTheLayerItIsToldAndALayerFilledAgainShowsItsNewPictureInTheNextFrame() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate)); Pictures pictures = card.pictures(16, 3)) {
            pictures.filled(0, even(16, 0xffc02040)).filled(1, even(16, 0xff10a0f0));
            canvas.pictured(Optional.of(pictures));
            assertEquals(0xffc02040, shown(canvas, drawing, sent, 0), "the first layer");
            assertEquals(0xff10a0f0, shown(canvas, drawing, sent, 1), "the second");
            assertEquals(WHITE, shown(canvas, drawing, sent, 2), "one never filled is white");
            pictures.filled(0, even(16, 0xff00ff00));
            assertEquals(0xff00ff00, shown(canvas, drawing, sent, 0), "filled again, its new picture");
            assertEquals(0xff10a0f0, shown(canvas, drawing, sent, 1), "and no other layer is changed");
            canvas.pictured(Optional.empty());
            assertEquals(WHITE, shown(canvas, drawing, sent, 1), "with no stack, white");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aPictureStandsUprightItsFirstRowAtItsTopAndItsFirstPointAtItsLeft() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate)); Pictures pictures = card.pictures(2, 1)) {
            pictures.filled(0, new int[] {0xffff0000, 0xff00ff00, 0xffffffff, 0xff000000});
            canvas.pictured(Optional.of(pictures));
            shown(canvas, drawing, sent, 0);
            final Picture picture = new Picture(SIZE, canvas.pixels());
            // the plate covers the middle 35 pixels each way: just within its corners
            assertEquals(0xffff0000, picture.at(18, 18), "the first point, at the top left");
            assertEquals(0xff00ff00, picture.at(45, 18), "the second, at the top right");
            assertEquals(0xffffffff, picture.at(18, 45), "the third, at the bottom left");
            assertEquals(0xff000000, picture.at(45, 45), "the last, at the bottom right");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aChequerSeenFromFarOffOrAsIfFromFarOffIsAnEvenGrey() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate)); Pictures pictures = card.pictures(256, 1)) {
            final int[] chequer = new int[256 * 256];
            for (int point = 0; point < chequer.length; point++) {
                chequer[point] = (point / 256 + point) % 2 == 0 ? WHITE : BLACK;
            }
            pictures.filled(0, chequer);
            canvas.pictured(Optional.of(pictures));
            canvas.drawn(sky, frame(camera(40)), pass -> pass.draw(drawing, sent, told(camera(40), 0, 1)));
            final Picture far = new Picture(SIZE, canvas.pixels());
            for (int x = SIZE / 2 - 3; x <= SIZE / 2 + 2; x++) {
                assertEquals(128, far.part(x, SIZE / 2, 0), 2, "far off, " + x + " across");
            }
            // drawn large, some eleven pixels to a point, the points are told apart; as from far off, no more
            final Camera close = camera(0.12);
            canvas.drawn(sky, frame(close), pass -> pass.draw(drawing, sent, told(close, 0, 1)));
            assertTrue(spread(new Picture(SIZE, canvas.pixels())) > 180, "from close, black and white");
            canvas.drawn(sky, frame(close), pass -> pass.draw(drawing, sent, told(close, 0, 64)));
            assertTrue(spread(new Picture(SIZE, canvas.pixels())) <= 2, "as from sixty-four times as far, one grey");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void whatAStackHoldsIsCountedWhileItIsOpenAndLetGoWhenItIsClosed() {
        try (Card card = new Card()) {
            final Memory before = card.memory();
            // 32 of 256 points each way, four bytes a point and a third more for the halved sizes: 10.7 megabytes
            final double pictures = 32 * 256 * 256 * 4 * 4.0 / 3 / (1024 * 1024);
            final Memory held;
            try (Pictures stack = card.pictures(256, 32)) {
                held = card.memory();
                assertEquals(256, stack.size());
                assertEquals(32, stack.layers());
            }
            System.out.printf("a stack of 32 pictures of 256 points each way: %.2f MB of the card's own, %.2f MB"
                    + " reached, where its points come to %.2f%n", held.carded() - before.carded(), held.reached()
                    - before.reached(), pictures);
            assertEquals(pictures, held.carded() - before.carded(), pictures * 0.1);
            assertEquals(0.25, held.reached() - before.reached(), 0.01, "one layer's points, handed over");
            assertEquals(before, card.memory(), "closed, all of it is let go");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void whatTheCardCannotKeepOrIsNotThereIsRefusedAndAStackLeftOpenIsNamed() {
        final Card card = new Card();
        assertThrows(IllegalArgumentException.class, () -> card.pictures(100, 1), "not halved down to one point");
        assertThrows(IllegalArgumentException.class, () -> card.pictures(16, 0));
        assertThrows(IllegalArgumentException.class, () -> card.pictures(16, 1_000_000), "more than any card keeps");
        final Pictures pictures = card.pictures(16, 2);
        assertThrows(IllegalArgumentException.class, () -> pictures.filled(2, even(16, WHITE)));
        assertThrows(IllegalArgumentException.class, () -> pictures.filled(0, even(8, WHITE)));
        final IllegalStateException left = assertThrows(IllegalStateException.class, card::close);
        assertTrue(left.getMessage().contains("a stack of pictures"), left.getMessage());
    }

    @Test
    void aStackClosedWhileATargetIsStillToldToReadItIsRefusedByName() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate))) {
            final Pictures pictures = card.pictures(4, 1);
            canvas.pictured(Optional.of(pictures));
            assertEquals(WHITE, shown(canvas, drawing, sent, 0));
            pictures.close();
            final IllegalStateException closed = assertThrows(IllegalStateException.class,
                    () -> shown(canvas, drawing, sent, 0));
            assertTrue(closed.getMessage().contains("a stack of pictures is closed"), closed.getMessage());
            canvas.pictured(Optional.empty());
            assertEquals(WHITE, shown(canvas, drawing, sent, 0), "told of none, it draws again");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void looksThatReadPicturesAndLooksThatReadNoneAreDrawnInOneFrameToldAlike() {
        final Laid plainly = new Laid();
        final Look red = new Look(plainly, new Surface(new Colour(1, 0, 0), List.of(), new Colour(0, 0, 0), 8));
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing wearing = card.drawing(laid, look.vertex(), look.fragment());
             Drawing plain = card.drawing(plainly, red.vertex(), red.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate)); Pictures pictures = card.pictures(1, 1)) {
            pictures.filled(0, even(1, 0xff10a0f0));
            canvas.pictured(Optional.of(pictures));
            final Camera wide = camera(20);
            final Filling left = new Filling(plainly.draw()).with("placed", wide.placed(new Vec3(-3, 0, 0)).columns())
                    .with("coarsened", 1).with("tint", 1, 1, 1).with("layer", 0);
            final Filling right = new Filling(plainly.draw()).with("placed", wide.placed(new Vec3(3, 0, 0)).columns())
                    .with("coarsened", 1).with("tint", 1, 1, 1).with("layer", 0);
            canvas.drawn(sky, frame(wide), pass -> {
                pass.draw(plain, sent, left);
                pass.draw(wearing, sent, right);
            });
            final Picture both = new Picture(SIZE, canvas.pixels());
            assertEquals(0xffff0000, both.at(19, SIZE / 2), "the plain plate");
            assertEquals(0xff10a0f0, both.at(45, SIZE / 2), "the one that wears a picture");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** How far apart the darkest and the brightest are of the pixels in the picture's middle quarter. */
    private int spread(final Picture picture) {
        int least = 255;
        int most = 0;
        for (int y = SIZE / 4; y < 3 * SIZE / 4; y++) {
            for (int x = SIZE / 4; x < 3 * SIZE / 4; x++) {
                least = Math.min(least, picture.part(x, y, 0));
                most = Math.max(most, picture.part(x, y, 0));
            }
        }
        return most - least;
    }

    /** The plate drawn wearing layer {@code layer}: the pixel in its middle. */
    private int shown(final Canvas canvas, final Drawing drawing, final Sent sent, final int layer) {
        canvas.drawn(sky, frame(near), pass -> pass.draw(drawing, sent, told(near, layer, 1)));
        return new Picture(SIZE, canvas.pixels()).at(SIZE / 2, SIZE / 2);
    }

    private int[] even(final int size, final int colour) {
        final int[] all = new int[size * size];
        Arrays.fill(all, colour);
        return all;
    }

    private Camera camera(final double distance) {
        return new Orbit(new Vec3(0, 2, 0), 0, 0, distance).camera(40, 0.1);
    }

    /** The thing's first picture, laid over the whole of the plate. */
    private Colour worn() {
        final Point at = new Seen().at();
        return new Pictured(0, at.across().over(4).plus(new Real(0.5)), new Real(1).less(at.up().over(4))).colour();
    }

    /** A frame seen by {@code camera}, an even white light on everything and no sun. */
    private Filling frame(final Camera camera) {
        return new Filling(laid.frame()).with("seen", camera.seen(1).columns())
                .with("sunTowards", 0, -1, 1).with("sun", 0, 0, 0).with("ambient", 1, 1, 1)
                .with("sky", 0, 0, 0).with("ground", 0, 0, 0).with("beam", new double[16]).with("eased", 0, 0)
                .with("rays", 0, 0).with("mirrors", 0).with("bright", 0)
                .with("eye", 0, 0, 0).with("lamps", 0, 0, 0, 0);
    }

    private Filling told(final Camera camera, final int layer, final double coarsened) {
        return new Filling(laid.draw()).with("placed", camera.placed(new Vec3(0, 0, 0)).columns())
                .with("coarsened", coarsened).with("tint", 1, 1, 1).with("layer", layer);
    }
}
