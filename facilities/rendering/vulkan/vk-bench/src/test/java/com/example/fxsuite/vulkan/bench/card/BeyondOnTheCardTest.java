package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A surface that reads what is behind it, on the card: still water over a bed that goes down in steps from a dry
 * bank, two centimetres under, forty and two metres, with a red post standing in the deep; looked down on from the
 * bank's side.
 */
class BeyondOnTheCardTest {

    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;
    private static final double SUN = 32_000;
    private static final double SKY = 4_000;
    private static final double VIEW = 48;

    private final Laid laid = new Laid();
    private final Camera camera = new Camera(new Vec3(0, 420, -520), new Vec3(1, 0, 0), new Vec3(0, 0.8, 0.6),
            new Vec3(0, -0.6, 0.8), VIEW, 10);
    private final Light noon = new Light(new Vec3(0.2, -0.95, 0.24), new Vec3(SUN, SUN, SUN),
            new Vec3(SKY, SKY, SKY));

    @Test
    void waterIsClearAtItsShoreDarkOverTheDeepAndShowsWhatStandsInIt() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Developing developing = new Developing(card); Looked plain = plain(card);
             Looked water = water(card); Shaped box = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
            final int[] dry = drawn(canvas, developing, true, plain, water, box, false);
            final int[] wet = drawn(canvas, developing, true, plain, water, box, true);
            written(canvas, "beyond-water");
            final int shore = at(new Vec3(0, 0, -150));
            final int deep = at(new Vec3(0, 0, 320));
            final int post = at(new Vec3(120, -25, 139));
            final int beside = at(new Vec3(60, 0, 139));
            assertTrue(apart(dry[shore], wet[shore]) < 24, "at its shore the water shows its bed: "
                    + apart(dry[shore], wet[shore]) + " of 255 from the bed");
            assertTrue(apart(dry[deep], wet[deep]) > 50, "over the deep it hides its bed: "
                    + apart(dry[deep], wet[deep]));
            assertTrue(red(wet[post]) > red(wet[beside]) + 12, "a post under the water is seen through it: "
                    + red(wet[post]) + " against " + red(wet[beside]) + " beside it");
            assertEquals(List.of(), card.heard());
        }
    }

    @Test
    void offAWidePictureTheSameLookStillDrawsAndNothingIsSaid() {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Developing developing = new Developing(card); Looked plain = plain(card);
             Looked water = water(card); Shaped box = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
            final int[] dry = drawn(canvas, developing, false, plain, water, box, false);
            final int[] wet = drawn(canvas, developing, false, plain, water, box, true);
            // nothing is kept behind it there, so it is as deep as its mesh says, which is nothing: all but clear
            assertTrue(apart(dry[at(new Vec3(0, 0, 320))], wet[at(new Vec3(0, 0, 320))]) < 40, "as it always was");
            assertEquals(dry[at(new Vec3(0, 10, -250))], wet[at(new Vec3(0, 10, -250))], "the bank is untouched");
            assertEquals(List.of(), card.heard());
        }
    }

    /** What the water costs a frame, told and never held to: only with {@code -Dbench.measure=true}. */
    @Test
    void whatReadingWhatIsBehindItCostsAFrame() {
        org.junit.jupiter.api.Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "asked for");
        try (Card card = new Card(); Canvas canvas = card.canvas(8 * WIDTH, 8 * HEIGHT);
             Developing developing = new Developing(card); Looked plain = plain(card);
             Looked water = water(card); Shaped box = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
            for (final boolean wet : List.of(false, true, false, true)) {
                final List<Long> took = new java.util.ArrayList<>();
                for (int time = 0; time < 48; time++) {
                    final long began = System.nanoTime();
                    drawn(canvas, developing, true, plain, water, box, wet);
                    took.add(System.nanoTime() - began);
                }
                took.subList(0, 8).clear();
                took.sort(null);
                System.out.println("water " + (wet ? "drawn" : "left out") + ", " + 8 * WIDTH + " by " + 8 * HEIGHT
                        + ", read back: " + Math.round(took.get(20) / 1e4) / 100.0 + " ms a frame");
            }
        }
    }

    private Looked plain(final Card card) {
        return new Looked(card, new Look(laid, new Surface(new Tint().colour(), List.of(), new Colour(0, 0, 0), 1)));
    }

    /** Still water: dark green of itself, seen through, hiding its bed by two metres, and reading what is behind. */
    private Looked water(final Card card) {
        return new Looked(card, new Look(laid.reading(true), new Surface(new Colour(0.04, 0.2, 0.22), List.of(),
                new Colour(0.3, 0.3, 0.3), 80).clear(0.92).sunk(50).bending()));
    }

    private int[] drawn(final Canvas canvas, final Developing developing, final boolean truly, final Looked plain,
                        final Looked water, final Shaped box, final boolean wet) {
        developing.told(canvas, truly ? new Asked.Brightness(true, true, 0, 0) : new Asked.Brightness(), noon);
        final Consumer<Pass> all = pass -> {
            slab(pass, plain, box, -300, -200, 10, new Vec3(0.55, 0.5, 0.4));
            slab(pass, plain, box, -200, -100, -2, new Vec3(0.75, 0.7, 0.5));
            slab(pass, plain, box, -100, 50, -40, new Vec3(0.75, 0.7, 0.5));
            slab(pass, plain, box, 50, 900, -200, new Vec3(0.75, 0.7, 0.5));
            plain.drawn(pass, box, new Mat4(new Vec3(120, -70, 150)).times(new Sized(22, 260, 22).matrix()), camera,
                    1, new Vec3(0.9, 0.05, 0.05));
            if (wet) {
                water.drawn(pass, box, new Mat4(new Vec3(0, -0.5, 350)).times(new Sized(3000, 1, 1100).matrix()),
                        camera, 1, new Vec3(1, 1, 1));
            }
            pass.laidOver();
        };
        canvas.drawn(new Vec3(0.5, 0.7, 0.9), new Framed(laid, camera, noon).brightened(truly)
                .filling((double) WIDTH / HEIGHT), all);
        return canvas.pixels();
    }

    /** A slab of the bed from {@code from} to {@code to} along, its top at {@code top}. */
    private void slab(final Pass pass, final Looked plain, final Shaped box, final double from, final double to,
                      final double top, final Vec3 colour) {
        plain.drawn(pass, box, new Mat4(new Vec3(0, top - 150, (from + to) / 2))
                .times(new Sized(3000, 300, to - from).matrix()), camera, 1, colour);
    }

    /** Which pixel of the picture {@code spot} of the world is seen at. */
    private int at(final Vec3 spot) {
        final Vec3 off = spot.minus(camera.eye());
        final double ahead = off.dot(camera.ahead());
        final double reach = Math.tan(Math.toRadians(VIEW) / 2);
        final double across = off.dot(camera.right()) / (ahead * reach * WIDTH / HEIGHT);
        final double up = off.dot(camera.up()) / (ahead * reach);
        return (int) ((1 - up) / 2 * HEIGHT) * WIDTH + (int) ((1 + across) / 2 * WIDTH);
    }

    private int red(final int pixel) {
        return pixel >> 16 & 0xff;
    }

    /** How far apart two pixels are, the furthest of their red, green and blue. */
    private int apart(final int one, final int other) {
        return Math.max(Math.abs(red(one) - red(other)), Math.max(Math.abs((one >> 8 & 0xff) - (other >> 8 & 0xff)),
                Math.abs((one & 0xff) - (other & 0xff))));
    }

    private void written(final Canvas canvas, final String name) throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        ImageIO.write(new Picture(WIDTH, canvas.pixels()).image(), "png", folder.resolve(name + ".png").toFile());
    }
}
