package com.example.fxsuite.vulkan.bench.card;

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
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Assumptions;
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
 * What glows is seen at its glow in a mirror, where the card answers rays: a lantern box, glowing in the colour it is
 * told, shows in a mirror by night as bright as its glow, where a box of the same paint that does not glow is nearly
 * black there; and by day the lantern shows in the mirror as the box that does not glow does and its glow besides.
 */
class GlowInMirrorsOnTheCardTest {

    private static final int WIDTH = 480;
    private static final int HEIGHT = 320;
    private static final int PIXELS = 1024;
    /** How much of the colour told the lanterns' paper shows under the light, and how much they give of their own. */
    private static final double PAPER = 0.35;
    private static final double GLOWS = 0.5;
    /** How near a colour of the picture comes to what is reckoned, of 255. */
    private static final int NEAR = 14;

    private final Daylight day = new Daylight();
    private final Surface mirror = new Surface(new Colour("#000000"), List.of(), new Colour(0, 0, 0), 1)
            .mirroring(new Colour(1, 1, 1));
    private final Surface paper = new Surface(new Tint().colour().scaled(new Real(PAPER)), List.of(),
            new Colour(0, 0, 0), 1);
    private final Surface lantern = paper.glowing(new Tint().colour().scaled(new Real(GLOWS)));
    private final Surface grey = new Surface(new Colour("#b0b0b0"), List.of(), new Colour(0, 0, 0), 1);
    private final Vec3 told = new Vec3(1, 0.3, 0.1);
    private final Camera camera = new Camera(new Vec3(-300, 150, -300), new Vec3(0.8575, 0, -0.5145), new Vec3(0, 1,
            0), new Vec3(0.5145, 0, 0.8575), 48, 10);
    private final Vec3 middle = new Vec3(0, 150, 195);

    @Test
    void aLanternInAMirrorShowsAtItsGlowByNightAndByDayAtItsLitColourAndItsGlow() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            Assumptions.assumeTrue(card.rays(), "the card answers no rays");
            final Laid asking = new Laid().asking(true);
            try (Shaded shadows = new Shaded(card, asking, PIXELS);
                 Formed glass = new Formed(card, new Look(asking, mirror), new Cuboid(1, 1, 1).formed());
                 Looked glowing = new Looked(card, new Look(asking, lantern));
                 Looked dull = new Looked(card, new Look(asking, paper));
                 Shaped cube = new Shaped(card, asking, new Cuboid(1, 1, 1).formed());
                 Formed ground = new Formed(card, new Look(asking, grey), new Cuboid(1, 1, 1).formed())) {
                final Daylight night = day.night();
                final int[] darkLantern = seen(canvas, shadows, asking, night, glass, glowing, cube, ground, folder,
                        "glow-in-a-mirror-by-night.png");
                final int[] darkPaper = seen(canvas, shadows, asking, night, glass, dull, cube, ground, folder,
                        "paper-in-a-mirror-by-night.png");
                final int[] lightLantern = seen(canvas, shadows, asking, day, glass, glowing, cube, ground, folder,
                        "glow-in-a-mirror-by-day.png");
                final int[] lightPaper = seen(canvas, shadows, asking, day, glass, dull, cube, ground, folder,
                        "paper-in-a-mirror-by-day.png");
                for (int part = 0; part < 3; part++) {
                    final double glow = GLOWS * new double[] {told.x(), told.y(), told.z()}[part] * 255;
                    assertTrue(darkPaper[part] < 30, "the paper is nearly black in the mirror by night: "
                            + darkPaper[part]);
                    assertEquals(glow, darkLantern[part] - darkPaper[part], NEAR, "by night, its glow: part " + part);
                    assertEquals(glow, lightLantern[part] - lightPaper[part], NEAR, "by day, its glow too: part "
                            + part);
                }
                assertTrue(lightPaper[0] > darkPaper[0] + 40, "by day the paper is lit in the mirror");
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** The colours where the mirror's middle is seen, with {@code box} before it under {@code light}. */
    private int[] seen(final Canvas canvas, final Shaded shadows, final Laid asking,
                       final Daylight light, final Formed glass, final Looked box, final Shaped cube,
                       final Formed ground,
                       final Path folder, final String name) throws IOException {
        final Framed framed = new Framed(asking, camera, light.light());
        final Beam beam = new Beam(new Vec3(0, 0, 0), light.light().sunTowards(), 1_600, 1_600);
        final Consumer<Pass> all = pass -> {
            ground.drawn(pass, new Mat4(new Vec3(0, -50, 0)).times(new Sized(4000, 100, 4000).matrix()), camera, 1);
            glass.drawn(pass, new Mat4(new Vec3(0, 150, 200)).times(new Sized(400, 300, 10).matrix()), camera, 1);
            box.drawn(pass, cube, new Mat4(new Vec3(150, 150, -50)).times(new Sized(150, 150, 150).matrix()), camera,
                    1, told);
        };
        shadows.drawn(canvas, light.sky(), framed, Shadowing.RAYS, beam, all, all);
        final Picture picture = new Picture(canvas.width(), canvas.pixels());
        ImageIO.write(picture.image(), "png", folder.resolve(name).toFile());
        final Vec3 shown = camera.seen((double) WIDTH / HEIGHT).clip(camera.from(middle)).shown();
        final int x = (int) ((shown.x() + 1) / 2 * WIDTH);
        final int y = (int) ((shown.y() + 1) / 2 * HEIGHT);
        return new int[] {picture.part(x, y, 0), picture.part(x, y, 1), picture.part(x, y, 2)};
    }
}
