package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.plants.leaf.Leaves;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every leaf designed, on the card in the lab's leaf blade: as made from its upper side and from its underside,
 * made plainer, and as its proxy, pictured from the front, from one side and from behind, with nothing said by the
 * validation layer and something of them drawn against the sky. The pictures are written to
 * {@code target/card/leaves-<from>.png}, for the eye to judge the leaves by.
 */
class LeavesOnTheCardTest {

    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int SKY = 0xffc9dbe8;

    @Test
    void everyLeafIsDrawnAsMadePlainerAndAsItsProxy() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        final Daylight day = new Daylight();
        final Laid laid = new Laid();
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             LeavesDrawn leaves = new LeavesDrawn(card, laid, new Leaves().all())) {
            final Vec3 middle = new Vec3(0, leaves.reach().y() / 2, 0);
            for (final Map.Entry<String, Double> from : Map.of("front", 180.0, "side", 125.0, "behind", 0.0)
                    .entrySet()) {
                final Camera camera = new Orbit(middle, from.getValue(), 4, leaves.reach().x() * 1.25).camera(40, 2);
                canvas.drawn(day.sky(), new Framed(laid, camera, day.light()).filling((double) WIDTH / HEIGHT),
                        pass -> leaves.drawn(pass, camera));
                final Picture picture = new Picture(canvas.width(), canvas.pixels());
                ImageIO.write(picture.image(), "png", folder.resolve("leaves-" + from.getKey() + ".png").toFile());
                int drawn = 0;
                for (int y = 0; y < HEIGHT; y += 4) {
                    for (int x = 0; x < WIDTH; x += 4) {
                        drawn += picture.at(x, y) == SKY ? 0 : 1;
                    }
                }
                assertTrue(drawn > 2_000, "something of the leaves drawn against the sky: " + drawn);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
