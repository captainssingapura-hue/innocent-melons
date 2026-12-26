package melons.innocent.testkit.playground;

import com.example.fxsuite.texture.materials.Grounds;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.Outline;
import melons.innocent.testkit.TestKit;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The playground on the card, with nothing said by the validation layer, and what its console offers: the engine, the
 * lane, the figure's size and its jump. Its pictures are written to {@code target/card/playground-*.png}, for the eye.
 */
class PlaygroundOnTheCardTest {

    private static final int WIDTH = 1_280;
    private static final int HEIGHT = 720;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();

    @Test
    void everyStationIsDrawnAndTheConsoleOffersTheEnginesAndTheLanes() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        final Playground playground = new Playground();
        final TestKit kit = new TestKit("tried", new BaseMap(Outline.CIRCLE, 400, Grounds.TURF))
                .with((card, laying) -> new PlaygroundPlace(card, laying, playground, playground.engines()));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Place place = kit.placing().apply(card, laid)) {
            final Camera all = new Orbit(new Vec3(0, 0, 10_000), 30, 30, 24_000).camera(48, 10);
            pictured(canvas, place, all, "all");
            pictured(canvas, place, new Orbit(new Vec3(0, 150, 800), 40, 22, 4_200).camera(48, 10), "slopes");
            pictured(canvas, place, new Orbit(new Vec3(0, 100, 3_600), 40, 22, 4_200).camera(48, 10), "risers");
            pictured(canvas, place, new Orbit(new Vec3(0, 100, 6_700), 40, 18, 2_800).camera(48, 10), "stairs");
            pictured(canvas, place, new Orbit(new Vec3(0, 250, 9_600), 40, 22, 3_600).camera(48, 10), "gaps");
            pictured(canvas, place, new Orbit(new Vec3(0, 500, 15_500), 40, 22, 4_200).camera(48, 10), "roofs");
            pictured(canvas, place, new Orbit(new Vec3(0, 250, 24_700), 40, 22, 3_600).camera(48, 10), "planks");
            pictured(canvas, place, new Orbit(new Vec3(0, 150, 28_000), 25, 24, 4_200).camera(48, 10), "parapets");
            pictured(canvas, place, new Orbit(new Vec3(0, 350, 33_500), 35, 26, 4_600).camera(48, 10), "spiral");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
            final List<Dial> dials = place.dials();
            assertEquals(playground.engines().names().subList(0, 3), dials.get(1).steps());
            assertEquals(playground.lanes().stream().map(Lane::name).toList(), dials.get(2).steps());
            dials.get(1).set(1);
            dials.get(2).chosen(7);
            place.readied(all);
            assertTrue(place.said().contains("Last sent to: " + playground.lanes().get(7).name()), place.said());
            assertTrue(place.said().contains("By " + playground.engines().names().get(1)), place.said());
        }
    }

    private void pictured(final Canvas canvas, final Place place, final Camera seen, final String name)
            throws IOException {
        place.readied(seen);
        canvas.drawn(day.sky(), new Framed(laid, seen, day.light()).filling((double) WIDTH / HEIGHT),
                pass -> place.drawn(pass, seen));
        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                Path.of("target", "card", "playground-" + name + ".png").toFile());
    }
}
