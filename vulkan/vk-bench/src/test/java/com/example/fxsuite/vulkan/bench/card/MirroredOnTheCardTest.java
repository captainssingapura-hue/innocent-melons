package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.render.Formed;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.render.Shadows;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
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
 * What mirrors shows what stands across from it, where the card answers rays: a red box before an upright mirror is
 * seen in it, red, where a ray sent the mirror's way meets the box; with no rays asked the mirror shows the sky and
 * the ground as it always did; and the validation layer has nothing to say of either.
 */
class MirroredOnTheCardTest {

    private static final int WIDTH = 480;
    private static final int HEIGHT = 320;
    private static final int PIXELS = 1024;

    private final Daylight day = new Daylight();
    private final Surface mirror = new Surface(new Colour("#000000"), List.of(), new Colour(0, 0, 0), 1)
            .mirroring(new Colour(1, 1, 1));
    private final Surface red = new Surface(new Colour("#d01010"), List.of(), new Colour(0, 0, 0), 1);
    private final Surface grey = new Surface(new Colour("#b0b0b0"), List.of(), new Colour(0, 0, 0), 1);
    /** The eye, off to one side of the mirror, looking at its middle: a mirror there sends it to the box. */
    private final Camera camera = new Camera(new Vec3(-300, 150, -300), new Vec3(0.8575, 0, -0.5145), new Vec3(0, 1,
            0), new Vec3(0.5145, 0, 0.8575), 48, 10);
    private final Vec3 middle = new Vec3(0, 150, 195);

    @Test
    void aRedBoxBeforeAMirrorIsSeenInItByRaysAndWithNoneTheMirrorShowsTheSkyAndTheGround() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            Assumptions.assumeTrue(card.rays(), "the card answers no rays");
            final Laid asking = new Laid().asking(true);
            try (Shaded shadows = new Shaded(card, asking, PIXELS);
                 Formed glass = new Formed(card, new Look(asking, mirror), new Cuboid(1, 1, 1).formed());
                 Formed box = new Formed(card, new Look(asking, red), new Cuboid(1, 1, 1).formed());
                 Formed ground = new Formed(card, new Look(asking, grey), new Cuboid(1, 1, 1).formed())) {
                final Framed framed = new Framed(asking, camera, day.light());
                final Beam beam = new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 1_600, 1_600);
                final Consumer<Pass> all = pass -> {
                    ground.drawn(pass, new Mat4(new Vec3(0, -50, 0)).times(new Sized(4000, 100, 4000).matrix()),
                            camera, 1);
                    glass.drawn(pass, new Mat4(new Vec3(0, 150, 200)).times(new Sized(400, 300, 10).matrix()),
                            camera, 1);
                    box.drawn(pass, new Mat4(new Vec3(150, 150, -50)).times(new Sized(150, 150, 150).matrix()),
                            camera, 1);
                };
                shadows.drawn(canvas, day.sky(), framed, Shadowing.RAYS, beam, all, all);
                final Picture rayed = new Picture(canvas.width(), canvas.pixels());
                ImageIO.write(rayed.image(), "png", folder.resolve("mirror-by-rays.png").toFile());
                shadows.drawn(canvas, day.sky(), framed, Shadowing.PICTURE, beam, all, all);
                final Picture plain = new Picture(canvas.width(), canvas.pixels());
                ImageIO.write(plain.image(), "png", folder.resolve("mirror-with-none.png").toFile());
                assertTrue(part(rayed, 0) > part(rayed, 2) + 60, "by rays the mirror's middle is red: "
                        + part(rayed, 0) + ", " + part(rayed, 1) + ", " + part(rayed, 2));
                assertTrue(Math.abs(part(plain, 2) - part(plain, 0)) < 60, "with none it is the sky or the ground: "
                        + part(plain, 0) + ", " + part(plain, 1) + ", " + part(plain, 2));
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** One of the three colours of the picture where the mirror's middle is seen: 0 the red, 2 the blue. */
    private int part(final Picture picture, final int which) {
        final Vec3 shown = camera.seen((double) WIDTH / HEIGHT).clip(camera.from(middle)).shown();
        return picture.part((int) ((shown.x() + 1) / 2 * WIDTH), (int) ((shown.y() + 1) / 2 * HEIGHT), which);
    }
}
