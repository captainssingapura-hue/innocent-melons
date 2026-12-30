package melons.innocent.plants.walk;

import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Formed;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.plants.leaf.Leaves;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.tree.Tree;
import melons.innocent.plants.tree.Wooded;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * One oak in leaf on the card, every leaf: pictured whole, among its boughs and close to a twig, with nothing said
 * by the validation layer, and far more of it drawn against the sky than the bare oak is. The pictures are written
 * to {@code target/card/oak-in-leaf-<from>.png}, for the eye to judge it by.
 */
class OakInLeafOnTheCardTest {

    private static final int WIDTH = 960;
    private static final int HEIGHT = 720;
    private static final int SKY = 0xffc9dbe8;

    @Test
    void theOakIsDrawnWithEveryLeafAndHidesFarMoreOfTheSkyThanBare() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        final Daylight day = new Daylight();
        final Laid laid = new Laid();
        final Tree oak = Kind.OAK.tree(1);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Formed wood = new Formed(card, new Look(laid, new Shades().of(new Barks().of(Kind.OAK))),
                     new Wooded(oak).formed());
             LeafageDrawn leaves = new LeafageDrawn(card, laid, oak, new Leaves().oak());
             TwigCardsDrawn cards = new TwigCardsDrawn(card, laid, oak, new Leaves().oak())) {
            System.out.println("the oak by cards: " + cards.said());
            System.out.println("the oak in leaf: " + leaves.said());
            final Map<String, Camera> shots = new LinkedHashMap<>();
            shots.put("whole", new Orbit(new Vec3(0, oak.height() / 2, 0), 205, 4, oak.height() * 1.5).camera(48, 10));
            shots.put("boughs", new Orbit(new Vec3(150, 700, 0), 205, -8, 520).camera(48, 10));
            shots.put("twig", new Orbit(new Vec3(430, 760, 120), 215, 10, 130).camera(48, 5));
            int bare = 0;
            for (final Map.Entry<String, Camera> shot : shots.entrySet()) {
                final Camera camera = shot.getValue();
                for (final boolean leafed : new boolean[] {false, true}) {
                    canvas.drawn(day.sky(), new Framed(laid, camera, day.light()).filling((double) WIDTH / HEIGHT),
                            pass -> {
                                wood.drawn(pass, new Vec3(0, 0, 0), camera);
                                if (leafed) {
                                    leaves.drawn(pass, camera, new Mat4());
                                }
                            });
                    final Picture picture = new Picture(canvas.width(), canvas.pixels());
                    int drawn = 0;
                    for (int y = 0; y < HEIGHT; y += 4) {
                        for (int x = 0; x < WIDTH; x += 4) {
                            drawn += picture.at(x, y) == SKY ? 0 : 1;
                        }
                    }
                    if (leafed) {
                        canvas.drawn(day.sky(), new Framed(laid, camera, day.light()).filling((double) WIDTH
                                / HEIGHT), pass -> {
                                    wood.drawn(pass, new Vec3(0, 0, 0), camera);
                                    cards.drawn(pass, camera, new Mat4());
                                });
                        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                                folder.resolve("oak-by-cards-" + shot.getKey() + ".png").toFile());
                        ImageIO.write(picture.image(), "png",
                                folder.resolve("oak-in-leaf-" + shot.getKey() + ".png").toFile());
                        assertTrue(!shot.getKey().equals("whole") || drawn > bare * 2,
                                "in leaf it hides far more of the sky: " + drawn + " against " + bare);
                    } else {
                        bare = drawn;
                    }
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
