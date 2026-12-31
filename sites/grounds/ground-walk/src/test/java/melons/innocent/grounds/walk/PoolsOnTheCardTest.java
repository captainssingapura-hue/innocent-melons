package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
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
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Pool;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Bowl;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A pool's water on the card, in a frame that keeps what was drawn before it: a red post standing in the pool is
 * seen through the water as deep as it truly stands under it, though nothing of the water's mesh knows of the post.
 */
class PoolsOnTheCardTest {

    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;
    private static final double VIEW = 48;

    /** Level land 60 m up. */
    private record Level() implements Heights {
        @Override
        public double high(final double across, final double along) {
            return 6_000;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Camera camera = new Camera(new Vec3(1_000, 6_500, -500), new Vec3(1, 0, 0), new Vec3(0, 0.8, 0.6),
            new Vec3(0, -0.6, 0.8), VIEW, 10);
    private final Light noon = new Light(new Vec3(0.2, -0.95, 0.24), new Vec3(32_000, 32_000, 32_000),
            new Vec3(4_000, 4_000, 4_000));

    @Test
    void aPostStandingInAPoolIsSeenThroughItsWaterAndTheValidationLayerSaysNothing() throws IOException {
        final Relief land = new Relief(new Level(), 400_000, 400_000, 100_000, 3_125).with(List.of(new Pool(
                new Bowl(1_000, 2_000, 10_000, 6_000, 90, 5_000, 2_000).dug(), 5_000)));
        final Laid laid = new Laid();
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Developing developing = new Developing(card); PoolsDrawn pools = new PoolsDrawn(card, laid, land);
             Looked plain = new Looked(card, new Look(laid, new Surface(new Tint().colour(), List.of(),
                     new Colour(0, 0, 0), 1)));
             Shaped box = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
            assertEquals(1, pools.pools());
            developing.told(canvas, new Asked.Brightness(true, true, 0, 0), noon);
            canvas.drawn(new Vec3(0.5, 0.7, 0.9), new Framed(laid, camera, noon).brightened(true)
                    .filling((double) WIDTH / HEIGHT), pass -> {
                        plain.drawn(pass, box, new Mat4(new Vec3(1_000, 4_100, 1_500)).times(new Sized(40, 2_200, 40)
                                .matrix()), camera, 1, new Vec3(0.9, 0.05, 0.05));
                        pools.seenThrough(pass, camera);
                        pass.laidOver();
                    });
            final int[] seen = canvas.pixels();
            final Path folder = Path.of("target", "card");
            Files.createDirectories(folder);
            ImageIO.write(new Picture(WIDTH, seen).image(), "png", folder.resolve("pool-and-post.png").toFile());
            final int post = seen[at(new Vec3(1_000, 4_960, 1_480))] >> 16 & 0xff;
            final int beside = seen[at(new Vec3(700, 5_000, 1_500))] >> 16 & 0xff;
            assertTrue(post > beside + 12, "the post under the water is seen through it: " + post + " against "
                    + beside + " beside it");
            assertEquals(List.of(), card.heard());
        }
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
}
