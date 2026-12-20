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
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Truly;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Frames of true brightness on the card, held to what is worked out for them: a white card and a grey card of 18%
 * facing the noon sun come out nearly white and at the screen's middle grey, as the film's curve says of the light
 * the meter exposes them by; in shade, some three stops darker; a sign's face of 2,000 candelas a square metre by
 * night at the top of what the screen shows, lightening the dark beside it where glow is asked and not where it is
 * not, and by day far from it; a stop more exposure twice the light before the curve; and with brightness as it
 * always was, the very picture drawn before it was ever true.
 */
class BrightnessOnTheCardTest {

    private static final int WIDTH = 320;
    private static final int HEIGHT = 240;
    /** How near a colour of the picture comes to what is reckoned, of 255. */
    private static final int NEAR = 2;
    private static final double NOON_SUN = 32_000;
    private static final double SKY = 4_000;
    private static final double GREY = 0.18;

    private final Laid laid = new Laid();
    private final Camera camera = new Camera(new Vec3(0, 0, -500), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
            new Vec3(0, 0, 1), 48, 10);
    /** The noon sun shining from behind the camera, square onto the cards, and a clear sky's light. */
    private final Light noon = new Light(new Vec3(0, 0, 1), new Vec3(NOON_SUN, NOON_SUN, NOON_SUN),
            new Vec3(SKY, SKY, SKY));
    private final Film film = new Film();
    /** The grey card of 18% as a screen shows it: what a material says for it. */
    private final double said = film.encoded(GREY);

    @Test
    void cardsInTheNoonSunComeOutNearlyWhiteAndMiddleGreyAndInShadeSomeThreeStopsDarker() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT); Developing developing =
                new Developing(card); Formed white = formed(card, 1); Formed grey = formed(card, said)) {
            final Asked.Brightness truly = new Asked.Brightness(true, true, 0, 0);
            final double exposed = new Exposure().scale(noon);
            final Picture lit = cards(canvas, developing, truly, noon, white, grey, "bright-cards-in-the-sun.png");
            assertEquals(film.shown(36_000 * exposed), lit.part(WIDTH / 4, HEIGHT / 2, 0), NEAR, "the white card");
            assertEquals(film.shown(GREY * 36_000 * exposed), lit.part(3 * WIDTH / 4, HEIGHT / 2, 0), NEAR,
                    "the grey card");
            assertTrue(lit.part(WIDTH / 4, HEIGHT / 2, 1) > 200 && lit.part(WIDTH / 4, HEIGHT / 2, 1) < 255,
                    "white, and not cut off: " + lit.part(WIDTH / 4, HEIGHT / 2, 1));
            assertEquals(118, lit.part(3 * WIDTH / 4, HEIGHT / 2, 1), 4, "the screen's middle grey");
            // the sun behind the cards: only the sky's light falls on their faces
            final Light shade = new Light(new Vec3(0, 0, -1), noon.sun(), noon.ambient());
            final Picture shaded = cards(canvas, developing, truly, noon, shade, white, grey,
                    "bright-cards-in-shade.png");
            assertEquals(film.shown(GREY * SKY * exposed), shaded.part(3 * WIDTH / 4, HEIGHT / 2, 0), NEAR,
                    "the grey card in shade, exposed for the sun");
            final double stops = Math.log((NOON_SUN + SKY) / SKY) / Math.log(2);
            assertTrue(stops > 2 && stops < 3.5, "shade is some three stops darker: " + stops);
            assertTrue(shaded.part(3 * WIDTH / 4, HEIGHT / 2, 0) < lit.part(3 * WIDTH / 4, HEIGHT / 2, 0) - 50);
            final Picture opened = cards(canvas, developing, new Asked.Brightness(true, true, 1, 0), noon, white,
                    grey, "bright-cards-a-stop-more.png");
            assertEquals(film.shown(2 * GREY * 36_000 * exposed), opened.part(3 * WIDTH / 4, HEIGHT / 2, 0), NEAR,
                    "a stop more is twice the light before the curve");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void withBrightnessAsItWasTheFrameIsTheVeryFrameDrawnBefore() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT); Developing developing =
                new Developing(card); Formed white = formed(card, 1); Formed grey = formed(card, said)) {
            final Light plain = new Daylight().light().sunAt(80, 180);
            final int[] before = plainly(canvas, plain, white, grey);
            cards(canvas, developing, new Asked.Brightness(true, true, 0, 0.1), noon, white, grey,
                    "bright-before-the-switch.png");
            cards(canvas, developing, new Asked.Brightness(true, false, 0, 0), plain, white, grey,
                    "bright-switched-off.png");
            assertArrayEquals(before, canvas.pixels(), "switched off, nothing of true brightness is left");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aSignByNightIsAtTheTopAndGlowsWhereGlowIsAskedAndByDayIsFarFromIt() throws IOException {
        final Surface sign = new Surface(new Colour(0, 0, 0), List.of(), new Colour(0, 0, 0), 1)
                .glowing(new Colour(1, 1, 1), 2_000);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT); Developing developing =
                new Developing(card); Formed face = new Formed(card, new Look(laid, sign),
                new Cuboid(1, 1, 1).formed()); Formed wall = formed(card, said)) {
            final Light night = new Truly().set(40, 0, true).light();
            final Picture dark = signed(canvas, developing, night, 0, face, wall, "bright-sign-by-night.png");
            final Picture glowing = signed(canvas, developing, night, 0.2, face, wall,
                    "bright-sign-by-night-glowing.png");
            final Picture day = signed(canvas, developing, noon, 0, face, wall, "bright-sign-by-day.png");
            final int middle = WIDTH / 2;
            final int beside = WIDTH / 2 + 40;
            assertTrue(dark.part(middle, HEIGHT / 2, 1) >= 250, "at the top by night: " + dark.part(middle,
                    HEIGHT / 2, 1));
            assertTrue(glowing.part(beside, HEIGHT / 2, 1) > dark.part(beside, HEIGHT / 2, 1) + 3,
                    "its glow lightens the dark beside it: " + glowing.part(beside, HEIGHT / 2, 1) + " against "
                            + dark.part(beside, HEIGHT / 2, 1));
            assertTrue(dark.part(beside, HEIGHT / 2, 1) < 30, "beside it, dark with no glow asked");
            assertTrue(day.part(middle, HEIGHT / 2, 1) < 200, "far from the top by day: " + day.part(middle,
                    HEIGHT / 2, 1));
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aGreySaidAsAHalfReflectsAFifthAndTurfComesOutGreenerNotPaler() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT); Developing developing =
                new Developing(card); Formed half = formed(card, 128 / 255.0); Formed turf = new Formed(card,
                new Look(laid, new Surface(new Colour("#6f8f4a"), List.of(), new Colour(0, 0, 0), 1)),
                new Cuboid(1, 1, 1).formed())) {
            final double exposed = new Exposure().scale(noon);
            final Picture lit = cards(canvas, developing, new Asked.Brightness(true, true, 0, 0), noon, half, turf,
                    "bright-half-grey-and-turf.png");
            final double share = Math.pow((128 / 255.0 + 0.055) / 1.055, 2.4);
            assertEquals(0.216, share, 0.001, "a grey said as a half reflects about a fifth");
            assertEquals(film.shown(share * 36_000 * exposed), lit.part(WIDTH / 4, HEIGHT / 2, 1), NEAR);
            assertEquals(127, lit.part(WIDTH / 4, HEIGHT / 2, 1), 4, "close to the grey card, not near white");
            final int[] green = {lit.part(3 * WIDTH / 4, HEIGHT / 2, 0), lit.part(3 * WIDTH / 4, HEIGHT / 2, 1),
                lit.part(3 * WIDTH / 4, HEIGHT / 2, 2)};
            final Light day = new Daylight().light();
            plainly(canvas, new Light(new Vec3(0, 0, 1), day.sun(), day.ambient()), half, turf);
            final Picture old = written(canvas, "bright-half-grey-and-turf-as-it-was.png");
            final int[] was = {old.part(3 * WIDTH / 4, HEIGHT / 2, 0), old.part(3 * WIDTH / 4, HEIGHT / 2, 1),
                old.part(3 * WIDTH / 4, HEIGHT / 2, 2)};
            assertTrue(green[1] > green[0] && green[1] > green[2], "green: " + java.util.Arrays.toString(green));
            assertTrue(green[1] <= was[1] + 4, "not paler than it was: " + green[1] + " against " + was[1]);
            assertTrue(saturation(green) >= saturation(was), "as rich or richer: " + java.util.Arrays.toString(green)
                    + " against " + java.util.Arrays.toString(was));
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private double saturation(final int[] colour) {
        final int most = Math.max(colour[0], Math.max(colour[1], colour[2]));
        return most == 0 ? 0 : (most - Math.min(colour[0], Math.min(colour[1], colour[2]))) / (double) most;
    }

    private Formed formed(final Card card, final double share) {
        return new Formed(card, new Look(laid, new Surface(new Colour(share, share, share), List.of(),
                new Colour(0, 0, 0), 1)), new Cuboid(1, 1, 1).formed());
    }

    /** The two cards, white on the left and grey on the right, as {@code brightness} asks, lit by {@code light}. */
    private Picture cards(final Canvas canvas, final Developing developing, final Asked.Brightness brightness,
                          final Light light, final Formed white, final Formed grey, final String name)
            throws IOException {
        return cards(canvas, developing, brightness, light, light, white, grey, name);
    }

    /** The same, exposed by {@code metered} and lit by {@code light}. */
    private Picture cards(final Canvas canvas, final Developing developing, final Asked.Brightness brightness,
                          final Light metered, final Light light, final Formed white, final Formed grey,
                          final String name) throws IOException {
        developing.told(canvas, brightness, metered);
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, light).brightened(brightness.truly())
                .filling((double) WIDTH / HEIGHT), pass -> {
                    white.drawn(pass, card(-120), camera, 1);
                    grey.drawn(pass, card(120), camera, 1);
                    pass.laidOver();
                });
        return written(canvas, name);
    }

    /** The cards drawn as frames always were, with no true brightness asked of the canvas at all. */
    private int[] plainly(final Canvas canvas, final Light light, final Formed white, final Formed grey) {
        canvas.widened(java.util.Optional.empty());
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, light).filling((double) WIDTH / HEIGHT), pass -> {
            white.drawn(pass, card(-120), camera, 1);
            grey.drawn(pass, card(120), camera, 1);
        });
        return canvas.pixels();
    }

    /** A sign's face, 60 cm square, before a grey wall, exposed by {@code light} and with {@code glow}. */
    private Picture signed(final Canvas canvas, final Developing developing, final Light light, final double glow,
                           final Formed face, final Formed wall, final String name) throws IOException {
        developing.told(canvas, new Asked.Brightness(true, true, 0, glow), light);
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, light).brightened(true)
                .filling((double) WIDTH / HEIGHT), pass -> {
                    face.drawn(pass, new Mat4(new Vec3(0, 0, -10)).times(new Sized(60, 60, 10).matrix()), camera,
                            1);
                    wall.drawn(pass, new Mat4(new Vec3(0, 0, 20)).times(new Sized(2000, 2000, 10).matrix()), camera,
                            1);
                    pass.laidOver();
                });
        return written(canvas, name);
    }

    private Mat4 card(final double across) {
        return new Mat4(new Vec3(across, 0, 0)).times(new Sized(200, 200, 10).matrix());
    }

    private Picture written(final Canvas canvas, final String name) throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        final Picture picture = new Picture(canvas.width(), canvas.pixels());
        ImageIO.write(picture.image(), "png", folder.resolve(name).toFile());
        return picture;
    }
}
