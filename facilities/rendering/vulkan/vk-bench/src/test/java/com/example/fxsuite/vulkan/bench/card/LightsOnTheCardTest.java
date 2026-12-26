package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.develop.Exposure;
import com.example.fxsuite.vulkan.develop.Film;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Lamps;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.render.Formed;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Lighting;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.shade.Lamping;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lights said by things, lighting a white floor in the dark on the card, held to arithmetic: an oblong of so many
 * candelas a square metre and so many square centimetres, square on at a distance, lights the floor under it as its
 * brightness times its area over the square of the distance, by the cosines where it is slanted; and behind its face
 * not at all. And the two ways agree where nothing stands between: each point by the lights nearest it, worked out
 * whole, and by rays to spots picked by chance, made many times over and gathered.
 */
class LightsOnTheCardTest {

    private static final int WIDTH = 160;
    private static final int HEIGHT = 120;
    /** How near a colour of the picture comes to what is reckoned, of 255. */
    private static final int NEAR = 3;
    private static final double BRIGHT = 20_000;
    private static final Vec3 DOWN = new Vec3(0, -1, 0);

    private final Film film = new Film();
    private final Camera camera = new Camera(new Vec3(0, 1_000, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1),
            DOWN, 48, 10);
    /** No sun, no sky: dark, but for the lights. */
    private final Light dark = new Light(DOWN, new Vec3(0, 0, 0), new Vec3(0, 0, 0));

    /** An oblong {@code wide} centimetres square, its middle at {@code at}, facing {@code facing} up or down. */
    private Lamp lamp(final Vec3 at, final double wide, final double nits, final boolean down) {
        final Vec3 across = new Vec3(wide / 2, 0, 0);
        final Vec3 along = new Vec3(0, 0, wide / 2);
        return new Lamp(at, down ? across : along, down ? along : across, new Vec3(nits, nits, nits));
    }

    @Test
    void anOblongLightsTheFloorAsItsBrightnessTimesItsAreaOverTheSquareOfTheDistance() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT); Developing developing =
                new Developing(card); Lamps lamps = card.lamps()) {
            final Laid laid = new Laid().asking(card.rays());
            try (Formed floor = floor(card, laid); Shaded shadows = new Shaded(card, laid, 64)) {
                final Vec3 under = new Vec3(0, 0, 0);
                final List<Lamp> cases = List.of(lamp(new Vec3(0, 300, 0), 20, BRIGHT, true),
                        lamp(new Vec3(0, 600, 0), 20, BRIGHT, true), lamp(new Vec3(-400, 300, 0), 20, BRIGHT, true));
                final double[] reckoned = {BRIGHT * 0.04 / (Math.PI * 9), BRIGHT * 0.04 / (Math.PI * 36),
                    BRIGHT * 0.04 * 0.36 / (Math.PI * 25)};
                for (int one = 0; one < cases.size(); one++) {
                    final Lamp lamp = cases.get(one);
                    final double given = lamp.gives(under, new Vec3(0, 1, 0)).y();
                    assertEquals(reckoned[one], given, reckoned[one] * 0.01, "worked out whole, case " + one);
                    final double scale = exposure(given);
                    final Picture lit = drawn(shadows, canvas, developing, lamps, laid, floor, List.of(lamp), scale,
                            Lighting.NEAREST, 1, "lights-case-" + one + ".png");
                    final long shown = film.shown(reckoned[one] * scale);
                    assertTrue(shown > 30 && shown < 230, "exposed to be told apart: " + shown);
                    assertEquals(shown, lit.part(WIDTH / 2, HEIGHT / 2, 1), NEAR, "case " + one + ": E = L A / d"
                            + " squared, by the cosines");
                }
                final Lamp up = lamp(new Vec3(0, 300, 0), 20, BRIGHT, false);
                final Picture behind = drawn(shadows, canvas, developing, lamps, laid, floor, List.of(up),
                        exposure(reckoned[0]), Lighting.NEAREST, 1, "lights-behind.png");
                assertEquals(0, behind.part(WIDTH / 2, HEIGHT / 2, 1), "behind its face, nothing");
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void theNearestWorkedOutWholeAndRaysMadeManyTimesOverAgreeWhereNothingStandsBetween() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT); Developing developing =
                new Developing(card); Lamps lamps = card.lamps()) {
            if (!card.rays()) {
                return;
            }
            final Laid laid = new Laid().asking(true);
            double largest = 0;
            String where = "";
            try (Formed floor = floor(card, laid); Shaded shadows = new Shaded(card, laid, 64)) {
                for (final Lamp lamp : List.of(lamp(new Vec3(0, 40, 0), 100, 2_000, true),
                        lamp(new Vec3(60, 80, 30), 100, 2_000, true), lamp(new Vec3(0, 150, 0), 100, 2_000, true),
                        new Lamp(new Vec3(0, 20, 120), new Vec3(50, 0, 0), new Vec3(0, 50, 0),
                                new Vec3(2_000, 2_000, 2_000)))) {
                    final double scale = exposure(Math.max(lamp.gives(new Vec3(0, 0, 0), new Vec3(0, 1, 0)).y(),
                            lamp.gives(new Vec3(0, 0, 200), new Vec3(0, 1, 0)).y()));
                    final Picture live = drawn(shadows, canvas, developing, lamps, laid, floor, List.of(lamp), scale,
                            Lighting.NEAREST, 1, "lights-agree-live-" + lamp.middle().y() + ".png");
                    final Picture film = drawn(shadows, canvas, developing, lamps, laid, floor, List.of(lamp), scale,
                            Lighting.RAYS, 64, "lights-agree-film-" + lamp.middle().y() + ".png");
                    for (int x = WIDTH / 10; x < WIDTH; x += WIDTH / 10) {
                        for (int y = HEIGHT / 10; y < HEIGHT; y += HEIGHT / 10) {
                            final double apart = Math.abs(mean(live, x, y) - mean(film, x, y));
                            if (apart > largest) {
                                largest = apart;
                                where = lamp.middle() + " at pixel " + x + ", " + y;
                            }
                        }
                    }
                }
            }
            System.out.printf("the nearest and rays many times over: %.2f of 255 apart at the most, %s%n", largest,
                    where);
            assertTrue(largest <= 4, "agree within a few of 255: " + largest + " at " + where);
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** The mean of green over the nine by nine pixels round {@code x} and {@code y}. */
    private double mean(final Picture picture, final int x, final int y) {
        double sum = 0;
        for (int i = -4; i <= 4; i++) {
            for (int j = -4; j <= 4; j++) {
                sum += picture.part(x + i, y + j, 1);
            }
        }
        return sum / 81;
    }

    /** An exposure that puts a white floor giving {@code light} near the middle of what the screen shows. */
    private double exposure(final double light) {
        return 0.3 / light;
    }

    private Formed floor(final Card card, final Laid laid) {
        return new Formed(card, new Look(laid, new Surface(new Colour(1, 1, 1), List.of(), new Colour(0, 0, 0), 1)),
                new Cuboid(1, 1, 1).formed());
    }

    /**
     * The floor, its top at nothing, lit by {@code lights} the way {@code way} says, made {@code times} times and
     * gathered, its light multiplied by {@code scale} before the film's curve.
     */
    private Picture drawn(final Shaded shadows, final Canvas canvas, final Developing developing, final Lamps lamps,
                          final Laid laid, final Formed floor, final List<Lamp> lights, final double scale,
                          final Lighting way,
                          final int times, final String name) throws IOException {
        // the light's meter of a light of so much, a white thing in it, gives so much exposure: told the stops
        final double stops = Math.log(scale / new Exposure().scale(dark)) / Math.log(2);
        developing.told(canvas, new Asked.Brightness(true, true, stops, 0), dark);
        lamps.filled(new Lamping(lights).packed());
        canvas.lit(Optional.of(lamps));
        final Mat4 placed = new Mat4(new Vec3(0, -1, 0)).times(new Sized(6_000, 2, 6_000).matrix());
        for (int time = 0; time < times; time++) {
            developing.gathering(time, times);
            final Framed framed = new Framed(laid, camera, dark).brightened(true).lamped(new Framed.Lamped(way,
                    time, times, 0));
            shadows.drawn(canvas, new Vec3(0, 0, 0), framed, Shadowing.RAYS, new Beam(new Vec3(0, 0, 0),
                    dark.sunTowards(), 1_000, 1_000), pass -> floor.drawn(pass, placed, camera, 1), pass -> {
                        floor.drawn(pass, placed, camera, 1);
                        pass.laidOver();
                    });
        }
        developing.gathering(0, 1);
        canvas.lit(Optional.empty());
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        final Picture picture = new Picture(canvas.width(), canvas.pixels());
        ImageIO.write(picture.image(), "png", folder.resolve(name).toFile());
        return picture;
    }
}
