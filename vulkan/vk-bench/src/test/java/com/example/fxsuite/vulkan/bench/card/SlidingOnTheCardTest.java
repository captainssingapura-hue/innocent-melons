package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Levelled;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.shade.Sliding;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Direction;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Worked;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A rough sheet whose points slide between their own heights and a flat one, on the card: slid all the way either way it
 * is, pixel for pixel, the sheet or the flat one drawn by a look that knows nothing of sliding; between the two it is
 * what Java has it as; and in the sun's own picture it stands as it stands in the frame, so its shadows go with it. Rays
 * meet it where it was sent, however far it has slid.
 */
class SlidingOnTheCardTest {

    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;
    private static final int PIXELS = 2048;
    private static final int POINTS = 21;
    private static final double APART = 20;

    private final Daylight day = new Daylight();
    private final Surface grey = new Surface(new Colour("#a0a0a0"), List.of(), new Colour(0, 0, 0), 1);
    /** One within the band's first number of the eye, nothing past the second, straight between. */
    private final Sliding rule = given -> given.band().up().less(new Direction(given.from().node()).length()).over(given
            .band().up().less(given.band().across()));
    private final Levelled sheet = sheet();
    private final Camera camera = new Orbit(new Vec3(0, 0, 0), 30, 35, 420).camera(48, 10);
    private final Beam beam = new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 800, 800).settled(PIXELS);

    private Levelled sheet() {
        final List<Vec3> points = new ArrayList<>();
        final List<Vec3> facings = new ArrayList<>();
        final List<Double> flat = new ArrayList<>();
        final List<Integer> corners = new ArrayList<>();
        for (int at = 0; at < POINTS * POINTS; at++) {
            final int x = at % POINTS;
            final int z = at / POINTS;
            points.add(new Vec3((x - 10) * APART, 18 * Math.sin(x * 1.3) * Math.cos(z * 0.9), (z - 10) * APART));
            facings.add(new Vec3(-0.6 * Math.cos(x * 1.3), 1, 0.5 * Math.sin(z * 0.9)).unit());
            flat.add(0.0);
            if (x + 1 < POINTS && z + 1 < POINTS) {
                corners.addAll(List.of(at, at + POINTS + 1, at + 1, at, at + POINTS, at + POINTS + 1));
            }
        }
        return new Levelled(new Mesh(points, facings, corners), flat);
    }

    private Sliding.Told told(final double whole, final double none) {
        return new Sliding.Told(new Vec3(whole, none, 0), 0, 0);
    }

    @Test
    void slidAllTheWayItIsTheOneSheetOrTheOtherAndBetweenThemWhatJavaHasIt() {
        final Vec3 sky = day.sky();
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid();
            try (Looked plain = new Looked(card, new Look(laid, grey));
                 Looked sliding = new Looked(card, new Look(laid.sliding(true), grey, Optional.of(rule)));
                 Shaped slides = new Shaped(card, laid.sliding(true), sheet);
                 Shaped rough = new Shaped(card, laid, sheet.mesh());
                 Shaped flat = new Shaped(card, laid, sheet.slid(from -> 0));
                 Shaped between = new Shaped(card, laid, slid(told(300, 520)))) {
                final Picture own = drawn(canvas, sky, laid, pass -> plain.drawn(pass, rough, new Mat4(), camera, 1));
                final Picture level = drawn(canvas, sky, laid, pass -> plain.drawn(pass, flat, new Mat4(), camera, 1));
                assertEquals(0, new Apart(own, drawn(canvas, sky, laid, pass -> sliding.drawn(pass, slides, sliding
                        .told(camera, 0, told(1e6, 2e6)))), pixel(canvas, sky)).most(), "all of it at its own height");
                assertEquals(0, new Apart(level, drawn(canvas, sky, laid, pass -> sliding.drawn(pass, slides, sliding
                        .told(camera, 0, told(1, 2)))), pixel(canvas, sky)).most(), "all of it on the flat one");
                final Picture partly = drawn(canvas, sky, laid, pass -> sliding.drawn(pass, slides, sliding.told(camera,
                        0, told(300, 520))));
                assertTrue(new Apart(partly, own, pixel(canvas, sky)).mean() > 0.2 && new Apart(partly, level, pixel(
                        canvas, sky)).mean() > 0.2, "between them it is neither");
                assertTrue(new Apart(partly, drawn(canvas, sky, laid, pass -> plain.drawn(pass, between, new Mat4(),
                        camera, 1)), pixel(canvas, sky)).overTwo() < 40, "but as Java slides it, but for an edge here"
                                + " and there");
                final Apart worked = new Apart(partly, new Worked(new Look(laid, grey), slid(told(300, 520)), new Vec3(
                        0, 0, 0), camera, day.light(), sky, 1).picture(WIDTH, HEIGHT), pixel(canvas, sky));
                System.out.println("SLID, the card against Java: " + worked.said());
                assertTrue(worked.mean() < 0.5, worked.said());
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** The sheet as Java slides it, seen by the camera: a point is said from the eye. */
    private Mesh slid(final Sliding.Told told) {
        final var share = rule.worked(told);
        return sheet.slid(own -> share.applyAsDouble(own.minus(camera.eye())));
    }

    private Picture drawn(final Canvas canvas, final Vec3 sky, final Laid laid, final Consumer<Pass> drawing) {
        canvas.drawn(sky, new Framed(laid, camera, day.light()).filling((double) WIDTH / HEIGHT), drawing);
        return new Picture(canvas.width(), canvas.pixels());
    }

    private int pixel(final Canvas canvas, final Vec3 sky) {
        canvas.drawn(sky, new Framed(new Laid(), camera, day.light()).filling(1), pass -> { });
        return canvas.pixels()[0] & 0xffffff;
    }

    @Test
    void inTheSunsPictureItStandsAsItIsSlidAndRaysMeetItAsItWasSent() {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Shaded shadows = new Shaded(card, laid, PIXELS);
                 Looked plain = new Looked(card, new Look(laid, grey));
                 Looked sliding = new Looked(card, new Look(laid.sliding(true), grey, Optional.of(rule)));
                 Shaped slides = new Shaped(card, laid.sliding(true), sheet);
                 Shaped rough = new Shaped(card, laid, sheet.mesh());
                 Shaped between = new Shaped(card, laid, slid(told(300, 520)))) {
                final Consumer<Pass> it = pass -> sliding.drawn(pass, slides, sliding.told(camera, 0, told(300, 520)));
                final Consumer<Pass> same = pass -> plain.drawn(pass, between, new Mat4(), camera, 1);
                final Apart pictured = new Apart(shaded(canvas, shadows, laid, Shadowing.PICTURE, it, it), shaded(
                        canvas, shadows, laid, Shadowing.PICTURE, same, same), pixel(canvas, day.sky()));
                assertTrue(pictured.overTen() < 60, "its shadows are those of what is drawn: " + pictured.said());
                if (card.rays()) {
                    final Picture met = shaded(canvas, shadows, laid, Shadowing.RAYS, it, it);
                    assertTrue(new Apart(met, shaded(canvas, shadows, laid, Shadowing.RAYS, pass -> plain.drawn(pass,
                            rough, new Mat4(), camera, 1), same), pixel(canvas, day.sky())).overTen() < 60,
                            "rays meet the sheet that was sent");
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private Picture shaded(final Canvas canvas, final Shaded shadows, final Laid laid, final Shadowing by,
                           final Consumer<Pass> casting, final Consumer<Pass> all) {
        shadows.drawn(canvas, day.sky(), new Framed(laid, camera, day.light()), by, beam, casting, all);
        return new Picture(canvas.width(), canvas.pixels());
    }
}
