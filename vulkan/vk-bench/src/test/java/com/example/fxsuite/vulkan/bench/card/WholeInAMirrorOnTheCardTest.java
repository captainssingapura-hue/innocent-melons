package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Formed;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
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
 * A thing of several parts in several looks, one mesh on the card and one thing to the rays, seen in a mirror: each
 * part is reflected in its own colour, where before the whole was reflected in its first part's; by night only the
 * part that glows is bright in the mirror.
 */
class WholeInAMirrorOnTheCardTest {

    private static final int WIDTH = 480;
    private static final int HEIGHT = 320;
    private static final int PIXELS = 1024;
    /** Where the three parts stand across, before the mirror and behind the eye, so only their images are seen. */
    private static final double[] ACROSS = {300, 450, 600};

    private final Daylight day = new Daylight();
    private final Surface mirror = new Surface(new Colour("#000000"), List.of(), new Colour(0, 0, 0), 1)
            .mirroring(new Colour(1, 1, 1));
    private final Surface red = new Surface(new Colour("#d01010"), List.of(), new Colour(0, 0, 0), 1);
    private final Surface green = new Surface(new Colour("#10d010"), List.of(), new Colour(0, 0, 0), 1);
    private final Surface blue = new Surface(new Colour("#101060"), List.of(), new Colour(0, 0, 0), 1)
            .glowing(new Colour(0.15, 0.3, 0.9));
    private final Surface grey = new Surface(new Colour("#b0b0b0"), List.of(), new Colour(0, 0, 0), 1);
    private final Camera camera = new Camera(new Vec3(-300, 150, -300), new Vec3(0.8575, 0, -0.5145), new Vec3(0, 1,
            0), new Vec3(0.5145, 0, 0.8575), 48, 10);

    @Test
    void eachPartOfAWholeIsReflectedInItsOwnColourAndByNightOnlyTheGlowingPartIsBright() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            Assumptions.assumeTrue(card.rays(), "the card answers no rays");
            final Laid asking = new Laid().asking(true);
            try (Shaded shadows = new Shaded(card, asking, PIXELS);
                 Formed glass = new Formed(card, new Look(asking, mirror), new Cuboid(1, 1, 1).formed());
                 Formed ground = new Formed(card, new Look(asking, grey), new Cuboid(1, 1, 1).formed());
                 Looked reds = new Looked(card, new Look(asking, red));
                 Looked greens = new Looked(card, new Look(asking, green));
                 Looked blues = new Looked(card, new Look(asking, blue));
                 Whole whole = new Whole(card, asking, List.of(part(reds, 0), part(greens, 1), part(blues, 2)));
                 Copies once = card.copies(asking, 1).filled(List.of(new Filling(asking.copy()).with("copied",
                         new Mat4().columns())))) {
                final Consumer<Pass> all = pass -> {
                    ground.drawn(pass, new Mat4(new Vec3(0, -50, 0)).times(new Sized(4000, 100, 4000).matrix()),
                            camera, 1);
                    glass.drawn(pass, new Mat4(new Vec3(100, 150, 200)).times(new Sized(800, 300, 10).matrix()),
                            camera, 1);
                    whole.drawn(pass, camera, once);
                };
                final int[][] lit = seen(canvas, shadows, asking, day, all, folder.resolve("whole-in-a-mirror.png"));
                final int[][] dark = seen(canvas, shadows, asking, day.night(), all, folder.resolve(
                        "whole-in-a-mirror-by-night.png"));
                assertTrue(lit[0][0] > lit[0][1] + 60 && lit[0][0] > lit[0][2] + 60, "the red part, red");
                assertTrue(lit[1][1] > lit[1][0] + 60 && lit[1][1] > lit[1][2] + 60, "the green part, green");
                assertTrue(lit[2][2] > lit[2][0] + 60 && lit[2][2] > lit[2][1] + 60, "the blue part, blue");
                assertTrue(dark[0][0] < 40 && dark[1][1] < 40, "by night the parts that do not glow are dark: "
                        + dark[0][0] + ", " + dark[1][1]);
                assertTrue(dark[2][2] > 180, "and the one that glows is bright: " + dark[2][2]);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private Whole.Piece part(final Looked look, final int which) {
        return new Whole.Piece(look, new Vec3(1, 1, 1), new Cuboid(1, 1, 1).formed(), new Mat4(new Vec3(
                ACROSS[which], 150, -400)).times(new Sized(100, 100, 100).matrix()));
    }

    /** The colours where each part is seen in the mirror, under {@code light}; the picture written to {@code to}. */
    private int[][] seen(final Canvas canvas, final Shaded shadows, final Laid asking, final Daylight light,
                         final Consumer<Pass> all, final Path to) throws IOException {
        final Framed framed = new Framed(asking, camera, light.light());
        final Beam beam = new Beam(new Vec3(0, 0, 0), light.light().sunTowards(), 1_600, 1_600);
        shadows.drawn(canvas, light.sky(), framed, Shadowing.RAYS, beam, all, all);
        final Picture picture = new Picture(canvas.width(), canvas.pixels());
        ImageIO.write(picture.image(), "png", to.toFile());
        final int[][] colours = new int[ACROSS.length][];
        for (int which = 0; which < ACROSS.length; which++) {
            // a part's image behind the mirror, as far behind it as the part's face toward it is before it
            final Vec3 shown = camera.seen((double) WIDTH / HEIGHT).clip(camera.from(new Vec3(ACROSS[which], 150,
                    740))).shown();
            final int x = (int) ((shown.x() + 1) / 2 * WIDTH);
            final int y = (int) ((shown.y() + 1) / 2 * HEIGHT);
            colours[which] = new int[] {picture.part(x, y, 0), picture.part(x, y, 1), picture.part(x, y, 2)};
        }
        return colours;
    }
}
