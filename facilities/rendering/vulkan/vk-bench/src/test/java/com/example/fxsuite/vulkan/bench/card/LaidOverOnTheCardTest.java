package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.render.Formed;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Truly;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What is laid over the finished picture, on the card: a sign glowing at 3,000 candelas a square metre, laid over,
 * leaves the meter's reading and every pixel outside itself as they are without it, by night, where drawn among the
 * scene it moves both; it is hidden behind a nearer box and shows before a further one, with brightness true and off;
 * it is the colour it is told, as a screen shows it, at noon and at night; it shows in no mirror and casts nothing,
 * where drawn among the scene it shows in the one and casts on the ground.
 */
class LaidOverOnTheCardTest {

    private static final int WIDTH = 320;
    private static final int HEIGHT = 240;
    private static final double FRAME = 1.0 / 30;
    private static final int FRAMES = 40;
    /** The colour the sign is told: the peak signs' red, as a screen shows it. */
    private static final Vec3 RED = new Vec3(1, 0.22, 0.16);

    private final Surface grey = new Surface(new Colour("#909090"), List.of(), new Colour(0, 0, 0), 1);
    private final Surface sign = new Surface(new Colour(0, 0, 0), List.of(), new Colour(0, 0, 0), 1)
            .glowing(new Tint().colour(), 3_000);
    private final Surface mirror = new Surface(new Colour("#000000"), List.of(), new Colour(0, 0, 0), 1)
            .mirroring(new Colour(1, 1, 1));
    private final Camera camera = new Camera(new Vec3(0, 150, -500), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
            new Vec3(0, 0, 1), 48, 10);
    /** Where the sign stands, and how big it is: half of it behind the nearer box. */
    private final Mat4 signed = new Mat4(new Vec3(0, 150, 200)).times(new Sized(60, 60, 4).matrix());

    /** How the sign is drawn: laid over the picture, among the scene, or not at all. */
    private enum Drawn { OVER, AMONG, NOT }

    /** Each part of the picture, of 255, and the exposure it was drawn at. */
    private record Seen(Picture picture, double ev) {

        int part(final int x, final int y, final int at) {
            return picture.part(x, y, at);
        }
    }

    @Test
    void laidOverTheMeterAndThePixelsOutsideTheSignAreAsWithoutItByNight() {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Developing developing = new Developing(card); Shaded shadows = new Shaded(card, laid, 1_024);
                 Formed boxes = new Formed(card, new Look(laid, grey), new Cuboid(1, 1, 1).formed());
                 Looked glowing = new Looked(card, new Look(laid, sign));
                 Shaped cube = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
                final Daylight night = new Truly().set(40, 180, true);
                final List<Seen> without = settled(card, canvas, shadows, laid, night, boxes, glowing, cube,
                        Drawn.NOT);
                final List<Seen> over = settled(card, canvas, shadows, laid, night, boxes, glowing, cube,
                        Drawn.OVER);
                final List<Seen> among = settled(card, canvas, shadows, laid, night, boxes, glowing, cube,
                        Drawn.AMONG);
                for (int frame = 0; frame < FRAMES; frame++) {
                    assertEquals(without.get(frame).ev(), over.get(frame).ev(), 0, "the meter, frame " + frame);
                }
                final int[] box = signBox();
                int outside = 0;
                for (int x = 0; x < WIDTH; x++) {
                    for (int y = 0; y < HEIGHT; y++) {
                        final boolean in = x >= box[0] && x <= box[2] && y >= box[1] && y <= box[3];
                        for (int at = 0; at < 3 && !in; at++) {
                            outside += without.getLast().part(x, y, at) == over.getLast().part(x, y, at) ? 0 : 1;
                        }
                    }
                }
                assertEquals(0, outside, "no part of the picture outside the sign is other than without it");
                System.out.printf(Locale.ROOT, "LAID OVER the exposure without the sign %.3f, laid over %.3f, "
                        + "among the scene %.3f stops%n", without.getLast().ev(), over.getLast().ev(),
                        among.getLast().ev());
                assertNotEquals(without.getLast().ev(), among.getLast().ev(), "among the scene, it was metered");
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void itIsHiddenBehindTheNearerBoxAndShowsBeforeTheFurtherOneWithBrightnessTrueAndOff() {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Developing developing = new Developing(card); Shaded shadows = new Shaded(card, laid, 1_024);
                 Formed boxes = new Formed(card, new Look(laid, grey), new Cuboid(1, 1, 1).formed());
                 Looked glowing = new Looked(card, new Look(laid, sign));
                 Shaped cube = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
                final int[] box = signBox();
                final int y = (box[1] + box[3]) / 2;
                final int left = box[0] + 3;
                final int right = box[2] - 3;
                final List<Integer> colours = new ArrayList<>();
                for (final Daylight light : List.of(new Truly().set(40, 180, true), new Truly().set(60, 180,
                        false))) {
                    for (final boolean truly : List.of(true, false)) {
                        final Seen without = settled(card, canvas, shadows, laid, light, boxes, glowing, cube,
                                Drawn.NOT, truly).getLast();
                        final Seen over = settled(card, canvas, shadows, laid, light, boxes, glowing, cube,
                                Drawn.OVER, truly).getLast();
                        for (int at = 0; at < 3; at++) {
                            assertEquals(without.part(left, y, at), over.part(left, y, at), "behind the nearer box");
                            colours.add(over.part(right, y, at));
                        }
                    }
                }
                for (int at = 0; at < colours.size(); at++) {
                    assertEquals(colours.get(at % 3), colours.get(at), 1, "the same colour, night and noon, "
                            + "brightness true and off: " + colours);
                }
                assertEquals(255, colours.get(0), 1);
                assertEquals(RED.y() * 255, colours.get(1), 2);
                assertEquals(RED.z() * 255, colours.get(2), 2);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void itShowsInNoMirrorAndCastsNothingWhereAmongTheSceneItDoes() {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            Assumptions.assumeTrue(card.rays(), "the card answers no rays");
            final Laid laid = new Laid().asking(true);
            try (Developing developing = new Developing(card); Shaded shadows = new Shaded(card, laid, 1_024);
                 Formed boxes = new Formed(card, new Look(laid, grey), new Cuboid(1, 1, 1).formed());
                 Formed glass = new Formed(card, new Look(laid, mirror), new Cuboid(1, 1, 1).formed());
                 Looked glowing = new Looked(card, new Look(laid, sign));
                 Shaped cube = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
                final Daylight noon = new Truly().set(70, 180, false);
                final Picture none = mirrored(canvas, developing, shadows, laid, noon, boxes, glass, glowing, cube,
                        Drawn.NOT);
                final Picture over = mirrored(canvas, developing, shadows, laid, noon, boxes, glass, glowing, cube,
                        Drawn.OVER);
                final Picture among = mirrored(canvas, developing, shadows, laid, noon, boxes, glass, glowing, cube,
                        Drawn.AMONG);
                int differing = 0;
                int differs = 0;
                for (int x = 0; x < WIDTH; x++) {
                    for (int y = 0; y < HEIGHT; y++) {
                        for (int at = 0; at < 3; at++) {
                            differing += none.part(x, y, at) == over.part(x, y, at) ? 0 : 1;
                            differs += none.part(x, y, at) == among.part(x, y, at) ? 0 : 1;
                        }
                    }
                }
                System.out.printf(Locale.ROOT, "LAID OVER parts other than without the sign, in a mirror and on the"
                        + " ground under it: laid over %d, among the scene %d%n", differing, differs);
                assertEquals(0, differing, "laid over, nothing of it in the mirror or on the ground");
                assertTrue(differs > 100, "among the scene it shows in the mirror and casts a shadow");
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** Where the sign is in the picture: its least and most pixel across and down. */
    private int[] signBox() {
        final double aspect = (double) WIDTH / HEIGHT;
        int[] box = {WIDTH, HEIGHT, 0, 0};
        for (final double dx : List.of(-30.0, 30.0)) {
            for (final double dy : List.of(-30.0, 30.0)) {
                final Vec3 shown = camera.seen(aspect).clip(camera.from(new Vec3(dx, 150 + dy, 198))).shown();
                final int x = (int) ((shown.x() + 1) / 2 * WIDTH);
                final int y = (int) ((shown.y() + 1) / 2 * HEIGHT);
                box = new int[] {Math.min(box[0], x - 2), Math.min(box[1], y - 2), Math.max(box[2], x + 2),
                    Math.max(box[3], y + 2)};
            }
        }
        return box;
    }

    private List<Seen> settled(final Card card, final Canvas canvas, final Shaded shadows,
                               final Laid laid, final Daylight light, final Formed boxes, final Looked glowing,
                               final Shaped cube, final Drawn drawn) {
        return settled(card, canvas, shadows, laid, light, boxes, glowing, cube, drawn, true);
    }

    /**
     * The scene drawn {@link #FRAMES} times a thirtieth of a second apart, brightness {@code truly} and the exposure
     * following the view: a ground, a further wall, a nearer box hiding the sign's left half, and the sign as said.
     */
    private List<Seen> settled(final Card card, final Canvas canvas, final Shaded shadows,
                               final Laid laid, final Daylight light, final Formed boxes, final Looked glowing,
                               final Shaped cube, final Drawn drawn, final boolean truly) {
        final Asked.Brightness brightness = new Asked.Brightness(true, truly, 0, 0.02, true);
        final Consumer<Pass> scene = pass -> {
            boxes.drawn(pass, new Mat4(new Vec3(0, -50, 0)).times(new Sized(4_000, 100, 4_000).matrix()), camera, 1);
            boxes.drawn(pass, new Mat4(new Vec3(0, 150, 800)).times(new Sized(2_000, 1_000, 20).matrix()), camera,
                    1);
            boxes.drawn(pass, new Mat4(new Vec3(-100, 150, 0)).times(new Sized(200, 200, 20).matrix()), camera, 1);
        };
        final List<Seen> seen = new ArrayList<>();
        // a developing of its own, so no run begins where another left the exposure
        try (Developing developing = new Developing(card)) {
            for (int frame = 0; frame < FRAMES; frame++) {
                developing.told(canvas, brightness, light.light(), FRAME);
                final double ev = developing.ev();
                drawn(canvas, shadows, laid, light, scene, glowing, cube, drawn, truly);
                seen.add(new Seen(new Picture(WIDTH, canvas.pixels()), ev));
            }
            developing.told(canvas, new Asked.Brightness(), light.light());
        }
        return seen;
    }

    private void drawn(final Canvas canvas, final Shaded shadows, final Laid laid, final Daylight light,
                       final Consumer<Pass> scene, final Looked glowing, final Shaped cube, final Drawn drawn,
                       final boolean truly) {
        final Consumer<Pass> sign = pass -> glowing.drawn(pass, cube, signed, camera, 1, RED);
        final Consumer<Pass> standing = drawn == Drawn.AMONG ? scene.andThen(sign) : scene;
        final Consumer<Pass> all = pass -> {
            standing.accept(pass);
            pass.laidOver();
            if (drawn == Drawn.OVER) {
                sign.accept(pass);
            }
        };
        final Framed framed = new Framed(laid, camera, light.light()).brightened(truly).mirroring(true);
        shadows.drawn(canvas, light.sky(), framed, Shadowing.RAYS, new Beam(new Vec3(0, 0, 0),
                light.light().sunTowards(), 2_000, 2_000), standing, all);
    }

    /**
     * A mirror facing the eye with a sign behind the eye, where only the mirror could show it, and another high
     * over the view, whose shadow would fall on the ground in it: drawn at noon with true brightness.
     */
    private Picture mirrored(final Canvas canvas, final Developing developing, final Shaded shadows,
                             final Laid laid, final Daylight light, final Formed boxes, final Formed glass,
                             final Looked glowing, final Shaped cube, final Drawn drawn) {
        final Asked.Brightness brightness = new Asked.Brightness(true, true, 0, 0.02);
        final Mat4 behind = new Mat4(new Vec3(-150, 150, -700)).times(new Sized(600, 600, 4).matrix());
        final Mat4 over = new Mat4(new Vec3(100, 1_000, 300)).times(new Sized(400, 4, 400).matrix());
        final Consumer<Pass> sign = pass -> {
            glowing.drawn(pass, cube, behind, camera, 1, RED);
            glowing.drawn(pass, cube, over, camera, 1, RED);
        };
        final Consumer<Pass> scene = pass -> {
            boxes.drawn(pass, new Mat4(new Vec3(0, -50, 0)).times(new Sized(4_000, 100, 4_000).matrix()), camera, 1);
            glass.drawn(pass, new Mat4(new Vec3(-150, 150, 600)).times(new Sized(300, 300, 10).matrix()), camera, 1);
        };
        final Consumer<Pass> standing = drawn == Drawn.AMONG ? scene.andThen(sign) : scene;
        final Consumer<Pass> all = pass -> {
            standing.accept(pass);
            pass.laidOver();
        };
        developing.told(canvas, brightness, light.light());
        final Framed framed = new Framed(laid, camera, light.light()).brightened(true).mirroring(true);
        shadows.drawn(canvas, light.sky(), framed, Shadowing.RAYS, new Beam(new Vec3(0, 0, 0),
                light.light().sunTowards(), 2_000, 2_000), standing, drawn == Drawn.OVER ? all.andThen(sign) : all);
        shadows.drawn(canvas, light.sky(), framed, Shadowing.RAYS, new Beam(new Vec3(0, 0, 0),
                light.light().sunTowards(), 2_000, 2_000), standing, drawn == Drawn.OVER ? all.andThen(sign) : all);
        final Picture picture = new Picture(WIDTH, canvas.pixels());
        developing.told(canvas, new Asked.Brightness(), light.light());
        return picture;
    }
}
