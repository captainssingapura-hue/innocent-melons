package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.develop.Exposure;
import com.example.fxsuite.vulkan.develop.Film;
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
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Truly;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The exposure that follows the view, on the card, by night: a view filled by a sign's face of 2,000 candelas a
 * square metre settles within its bounds with the face short of white; a view of nothing but moonlit ground settles
 * where the light's meter alone puts it; turned from the one to the other, it comes round to the darker view
 * steadily the one way, in about two seconds, and back to the bright one in about half a second.
 */
class FollowingTheViewOnTheCardTest {

    private static final int WIDTH = 320;
    private static final int HEIGHT = 240;
    private static final double FRAME = 1.0 / 30;
    private static final int FRAMES = 90;

    private final Laid laid = new Laid();
    private final Camera camera = new Camera(new Vec3(0, 0, -500), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
            new Vec3(0, 0, 1), 48, 10);
    /** The moon, full, square onto what faces the camera, and the night sky's little light. */
    private final Light night;
    private final Asked.Brightness following = new Asked.Brightness(true, true, 0, 0, true);

    FollowingTheViewOnTheCardTest() {
        final Light moon = new Truly().set(40, 180, true).light();
        this.night = new Light(new Vec3(0, 0, 1), moon.sun(), moon.ambient());
    }

    @Test
    void aSignFillingTheViewSettlesShortOfWhiteAndMoonlitGroundWhereTheLightsMeterPutsIt() {
        final Surface face = new Surface(new Colour(0, 0, 0), List.of(), new Colour(0, 0, 0), 1)
                .glowing(new Colour(1, 1, 1), 2_000);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT); Developing developing =
                new Developing(card); Formed sign = new Formed(card, new Look(laid, face), new Cuboid(1, 1, 1)
                .formed()); Formed ground = grey(card)) {
            final double lit = new Exposure().metered(night);
            List<Double> evs = seen(canvas, developing, sign, FRAMES);
            final double signed = evs.getLast();
            final Picture shown = new Picture(WIDTH, canvas.pixels());
            assertTrue(signed > lit && signed <= lit + 10 + 1e-9, "within its bounds: " + signed + " against " + lit);
            assertTrue(shown.part(WIDTH / 2, HEIGHT / 2, 1) < 255 && shown.part(WIDTH / 2, HEIGHT / 2, 1) > 120,
                    "the face short of white: " + shown.part(WIDTH / 2, HEIGHT / 2, 1));
            developing.told(canvas, new Asked.Brightness(), night);
            evs = seen(canvas, developing, ground, FRAMES);
            assertEquals(lit, evs.getLast(), 1.0 / 3, "moonlit ground, where the light's meter puts it");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void turnedFromTheSignToTheDarkItComesRoundSteadilyInTwoSecondsAndBackInHalfOne() {
        final Surface face = new Surface(new Colour(0, 0, 0), List.of(), new Colour(0, 0, 0), 1)
                .glowing(new Colour(1, 1, 1), 2_000);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT); Developing developing =
                new Developing(card); Formed sign = new Formed(card, new Look(laid, face), new Cuboid(1, 1, 1)
                .formed()); Formed ground = grey(card)) {
            final double bright = seen(canvas, developing, sign, FRAMES).getLast();
            final List<Double> lighter = seen(canvas, developing, ground, FRAMES);
            final double dark = lighter.getLast();
            for (int frame = 1; frame < lighter.size(); frame++) {
                assertTrue(lighter.get(frame) <= lighter.get(frame - 1) + 1e-9, "steadily the one way");
            }
            // a frame late, as the meter reads the frame before
            assertTrue(done(lighter, 61, bright, dark) >= 0.95, "nearly round in two seconds");
            assertTrue(done(lighter, 16, bright, dark) < 0.95, "not round in half a second");
            final List<Double> darker = seen(canvas, developing, sign, FRAMES);
            assertTrue(done(darker, 16, dark, bright) >= 0.95, "back nearly round in half a second: "
                    + done(darker, 16, dark, bright));
            assertTrue(done(darker, 4, dark, bright) < 0.95, "not at once");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** How much of the way from {@code from} to {@code to} the exposure came by frame {@code at}. */
    private double done(final List<Double> evs, final int at, final double from, final double to) {
        return (evs.get(at) - from) / (to - from);
    }

    private Formed grey(final Card card) {
        final double said = new Film().encoded(0.18);
        return new Formed(card, new Look(laid, new Surface(new Colour(said, said, said), List.of(),
                new Colour(0, 0, 0), 1)), new Cuboid(1, 1, 1).formed());
    }

    /** {@code filling} filling the view, drawn {@code frames} times a thirtieth of a second apart: each exposure. */
    private List<Double> seen(final Canvas canvas, final Developing developing, final Formed filling,
                              final int frames) {
        final List<Double> evs = new ArrayList<>();
        for (int frame = 0; frame < frames; frame++) {
            developing.told(canvas, following, night, FRAME);
            evs.add(developing.ev());
            canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, night).brightened(true)
                    .filling((double) WIDTH / HEIGHT), pass -> filling.drawn(pass, new Mat4(new Vec3(0, 0, 0))
                    .times(new Sized(4000, 4000, 10).matrix()), camera, 1));
        }
        return evs;
    }
}
