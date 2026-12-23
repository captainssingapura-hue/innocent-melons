package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Packed;
import com.example.fxsuite.vulkan.form.Panel;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pictures kept on the card to be worn, checked by facts: a plate shows the picture it is told, by its draw or by its
 * copy; one filled again shows its new points in the next frame, and no other changes; a place no picture has is white,
 * and so is that of one let go, until another has it; a chequer of black and white seen from far off is an even grey,
 * whatever shape it is; what pictures stand in is counted as the card's memory, many to a piece of it, and let go; and
 * what the card cannot keep, or comes or goes while a frame is drawn, is refused. The validation layer says nothing of
 * any of it.
 */
class PrintsTest {

    private static final int SIZE = 64;
    private static final int WHITE = 0xffffffff;
    private static final int BLACK = 0xff000000;
    private static final int RED = 0xffc02040;
    private static final int BLUE = 0xff10a0f0;
    private final Laid laid = new Laid().picturing(true);
    /** Four centimetres each way, its foot at nothing. */
    private final Mesh plate = new Panel(4, 4, 4).formed();
    private final Vec3 sky = new Vec3(0, 0, 1);
    private final Look look = new Look(laid, new Surface(worn(), List.of(), new Colour(0, 0, 0), 8));
    private final Camera near = camera(10);

    @Test
    void aPlateShowsThePictureItIsToldAndOneFilledAgainShowsItsNewPointsInTheNextFrame() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate)); Print red = card.print(even(16, RED));
             Print blue = card.print(even(40, BLUE))) {
            assertEquals(RED, shown(canvas, drawing, sent, red.place()));
            assertEquals(BLUE, shown(canvas, drawing, sent, blue.place()));
            assertEquals(WHITE, shown(canvas, drawing, sent, 0), "told of none, white");
            assertEquals(WHITE, shown(canvas, drawing, sent, 9_999), "and so is a place no picture has");
            red.filled(even(16, 0xff00ff00));
            assertEquals(0xff00ff00, shown(canvas, drawing, sent, red.place()), "filled again, its new points");
            assertEquals(BLUE, shown(canvas, drawing, sent, blue.place()), "and no other is changed");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aCopyWearsThePictureItSaysAndWhereItSaysNoneTheDraws() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate)); Print red = card.print(even(16, RED));
             Print blue = card.print(even(4, BLUE)); Copies copies = card.copies(laid, 2).filled(List.of(laid.copied(
                     new Mat4(new Vec3(-3, 0, 0)), blue.place()), laid.copied(new Mat4(new Vec3(3, 0, 0)))))) {
            final Camera wide = camera(20);
            canvas.drawn(sky, frame(wide), pass -> pass.draw(drawing, sent, told(wide, red.place(), 1), copies));
            final Picture both = new Picture(SIZE, canvas.pixels());
            assertEquals(BLUE, both.at(19, SIZE / 2), "the copy that says one");
            assertEquals(RED, both.at(45, SIZE / 2), "the one that says none");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aPlaceIsWhiteOnceItsPictureIsLetGoAndTheNextPictureHasIt() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate))) {
            final List<Print> all = card.prints(List.of(even(16, RED), even(8, BLUE), even(4, BLACK)));
            final int place = all.get(1).place();
            assertEquals(BLUE, shown(canvas, drawing, sent, place));
            all.get(1).close();
            all.get(1).close();
            assertEquals(WHITE, shown(canvas, drawing, sent, place), "let go, and seen to be gone");
            assertThrows(IllegalStateException.class, all.get(1)::place, "it has no place any more");
            assertThrows(IllegalStateException.class, () -> all.get(1).filled(even(8, RED)));
            try (Print next = card.print(even(32, 0xff20c040))) {
                assertEquals(place, next.place(), "the lowest that is free");
                assertEquals(0xff20c040, shown(canvas, drawing, sent, place));
                assertEquals(3, card.printed().pictures());
            }
            all.forEach(Print::close);
            assertEquals(0, card.printed().pictures());
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aPictureStandsUprightItsFirstRowAtItsTopAndItsFirstPointAtItsLeft() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate)); Print print = card.print(new Layers(2, List.of(
                     new int[] {0xffff0000, 0xff00ff00, 0xffffffff, 0xff000000})))) {
            shown(canvas, drawing, sent, print.place());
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
    void aChequerOfAnyShapeSeenFromFarOffOrAsIfFromFarOffIsAnEvenGrey() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate))) {
            for (final int[] shape : List.of(new int[] {256, 256}, new int[] {512, 128}, new int[] {384, 96},
                    new int[] {200, 330})) {
                final int[] chequer = new int[shape[0] * shape[1]];
                for (int point = 0; point < chequer.length; point++) {
                    chequer[point] = (point / shape[0] + point % shape[0]) % 2 == 0 ? WHITE : BLACK;
                }
                final String said = shape[0] + " by " + shape[1];
                try (Print print = card.print(new Layers(shape[0], shape[1], List.of(chequer)))) {
                    final Camera off = camera(40);
                    canvas.drawn(sky, frame(off), pass -> pass.draw(drawing, sent, told(off, print.place(), 1)));
                    final Picture far = new Picture(SIZE, canvas.pixels());
                    for (int x = SIZE / 2 - 3; x <= SIZE / 2 + 2; x++) {
                        assertEquals(128, far.part(x, SIZE / 2, 0), 2, said + ", far off, " + x + " across");
                    }
                    // drawn large, many pixels to a point, the points are told apart; as from far off, no more
                    final Camera close = camera(0.12);
                    canvas.drawn(sky, frame(close), pass -> pass.draw(drawing, sent, told(close, print.place(), 1)));
                    assertTrue(spread(new Picture(SIZE, canvas.pixels())) > 180, said
                            + ", from close, black and white");
                    canvas.drawn(sky, frame(close), pass -> pass.draw(drawing, sent, told(close, print.place(), 64)));
                    assertTrue(spread(new Picture(SIZE, canvas.pixels())) <= 2, said + ", as from sixty-four times as"
                            + " far, one grey");
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void picturesStandManyToAPieceOfMemoryWhichIsCountedAndAllLetGoWithTheLast() {
        try (Card card = new Card()) {
            // the list itself and its one white picture are made with the first that is asked for
            card.print(even(1, WHITE)).close();
            final Memory before = card.memory();
            final Printed none = card.printed();
            // 32 of 256 points each way, four bytes a point and a third more for the halved sizes: 10.7 megabytes
            final double points = 32 * 256 * 256 * 4 * 4.0 / 3 / (1024 * 1024);
            final List<Print> all = card.prints(Collections.nCopies(32, even(256, RED)));
            final Printed held = card.printed();
            System.out.println("pictures on the card, 32 of 256 points each way: " + held.said() + ", in " + held
                    .fields() + " pieces; the card keeps them up to " + held.largest() + " points each way, of up to "
                    + held.layers() + " layers");
            assertEquals(points, all.stream().mapToDouble(Print::megabytes).sum(), points * 0.15);
            assertEquals(held.held() - none.held(), card.memory().carded() - before.carded(), 0.1);
            assertTrue(held.held() < 3 * points && held.fields() < 8, held.toString());
            all.subList(0, 31).forEach(Print::close);
            assertTrue(card.printed().held() < held.held(), "what stands empty is let go but for a piece: " + card
                    .printed());
            all.getLast().close();
            assertEquals(before, card.memory(), "and all of it with the last");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** Pictures of every size come and go by chance, and those that stay are each still their own colour. */
    @Test
    void howeverPicturesComeAndGoNoneIsLaidOverAnother() {
        final Random chance = new Random(5);
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate))) {
            final Map<Print, Integer> all = new LinkedHashMap<>();
            for (int turn = 0; turn < 40; turn++) {
                final List<Print> had = new ArrayList<>(all.keySet());
                Collections.shuffle(had, chance);
                had.subList(0, had.size() / 3).forEach(gone -> {
                    gone.close();
                    all.remove(gone);
                });
                final List<Integer> colours = chance.ints(6, 0, 1 << 24).mapToObj(colour -> colour | BLACK).toList();
                final List<Print> come = card.prints(colours.stream().map(colour -> {
                    final int[] points = new int[(1 + chance.nextInt(300)) * 64];
                    Arrays.fill(points, colour);
                    return new Layers(64, points.length / 64, List.of(points));
                }).toList());
                IntStream.range(0, 6).forEach(one -> all.put(come.get(one), colours.get(one)));
            }
            all.forEach((print, colour) -> assertEquals(colour, shown(canvas, drawing, sent, print.place())));
            assertEquals(all.size(), all.keySet().stream().mapToInt(Print::place).distinct().count());
            all.keySet().forEach(Print::close);
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void whatTheCardCannotKeepIsRefusedAndAPictureLeftOpenIsNamed() {
        final Card card = new Card();
        final int largest = card.printed().largest();
        assertThrows(IllegalArgumentException.class, () -> card.print(new Layers(largest + 1, 1, List.of(
                new int[largest + 1]))), "larger than the card keeps");
        final Print print = card.print(even(16, WHITE));
        assertThrows(IllegalArgumentException.class, () -> print.filled(even(8, WHITE)), "not as large");
        final IllegalStateException left = assertThrows(IllegalStateException.class, card::close);
        assertTrue(left.getMessage().contains("a picture to be worn"), left.getMessage());
    }

    @Test
    void nothingComesOrGoesWhileAFrameIsDrawnAndTheNextFrameIsDrawnAllTheSame() {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing drawing = card.drawing(laid, look.vertex(), look.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate)); Print red = card.print(even(16, RED))) {
            for (final Runnable wrong : List.<Runnable>of(() -> card.print(even(4, BLUE)), red::close,
                    () -> red.filled(even(16, BLUE)), () -> card.sent(new Packed(laid.point(), plate)))) {
                final IllegalStateException refused = assertThrows(IllegalStateException.class, () -> canvas.drawn(sky,
                        frame(near), pass -> wrong.run()));
                assertTrue(refused.getMessage().contains("between frames"), refused.getMessage());
            }
            assertEquals(RED, shown(canvas, drawing, sent, red.place()));
            assertEquals(1, card.printed().pictures());
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void looksThatReadPicturesAndLooksThatReadNoneAreDrawnInOneFrameToldAlikeAndWithTheSameCopies() {
        final Laid plainly = new Laid();
        final Look green = new Look(plainly, new Surface(new Colour(0, 1, 0), List.of(), new Colour(0, 0, 0), 8));
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Drawing wearing = card.drawing(laid, look.vertex(), look.fragment());
             Drawing plain = card.drawing(plainly, green.vertex(), green.fragment());
             Sent sent = card.sent(new Packed(laid.point(), plate)); Print blue = card.print(even(1, BLUE));
             Copies left = card.copies(laid, 1).filled(List.of(laid.copied(new Mat4(new Vec3(-3, 0, 0)), blue
                     .place()))); Copies right = card.copies(plainly, 1).filled(List.of(plainly.copied(new Mat4(
                             new Vec3(3, 0, 0)), blue.place())))) {
            final Camera wide = camera(20);
            for (final boolean first : List.of(true, false)) {
                canvas.drawn(sky, frame(wide), pass -> {
                    pass.draw(plain, sent, told(wide, 0, 1), first ? left : right);
                    pass.draw(wearing, sent, told(wide, 0, 1), first ? right : left);
                });
                final Picture both = new Picture(SIZE, canvas.pixels());
                assertEquals(0xff00ff00, both.at(first ? 19 : 45, SIZE / 2), "the plain plate");
                assertEquals(BLUE, both.at(first ? 45 : 19, SIZE / 2), "the one that wears a picture");
            }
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

    /** The plate drawn wearing the picture at {@code place}: the pixel in its middle. */
    private int shown(final Canvas canvas, final Drawing drawing, final Sent sent, final int place) {
        canvas.drawn(sky, frame(near), pass -> pass.draw(drawing, sent, told(near, place, 1)));
        return new Picture(SIZE, canvas.pixels()).at(SIZE / 2, SIZE / 2);
    }

    private Layers even(final int size, final int colour) {
        final int[] all = new int[size * size];
        Arrays.fill(all, colour);
        return new Layers(size, List.of(all));
    }

    private Camera camera(final double distance) {
        return new Orbit(new Vec3(0, 2, 0), 0, 0, distance).camera(40, 0.1);
    }

    /** The first layer of the thing's picture, laid over the whole of the plate. */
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

    private Filling told(final Camera camera, final int place, final double coarsened) {
        return new Filling(laid.draw()).with("placed", camera.placed(new Vec3(0, 0, 0)).columns())
                .with("coarsened", coarsened).with("tint", 1, 1, 1).with("wears", place);
    }
}
