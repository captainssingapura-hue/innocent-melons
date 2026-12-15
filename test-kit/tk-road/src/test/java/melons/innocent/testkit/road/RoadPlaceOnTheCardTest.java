package melons.innocent.testkit.road;

import com.example.fxsuite.texture.materials.Grounds;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.onfoot.OnThings;
import com.example.fxsuite.vulkan.onfoot.Stage;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.Outline;
import melons.innocent.testkit.TestKit;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The elevated road on the card and under a walk's figure. Every piece is drawn as the shape it keeps with the
 * validation layer silent, pictured whole, at the ramp's foot, along the viaduct and at the spiral, written to
 * {@code target/card}. And the walk's own stage, begun where the walk begins, carries its figure up the ramp on
 * the road.
 */
class RoadPlaceOnTheCardTest {

    private static final int WIDTH = 1_280;
    private static final int HEIGHT = 720;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();

    @Test
    void everyPieceIsDrawnAsTheShapeItKeeps() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        final TestKit kit = new TestKit("tried", new BaseMap(Outline.CIRCLE, 400, Grounds.TURF))
                .with((card, laying) -> new RoadPlace(card, laying));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Place place = kit.placing().apply(card, laid)) {
            pictured(canvas, place, new Orbit(new Vec3(0, 500, -6_000), 70, 18, 30_000), "road-whole");
            pictured(canvas, place, new Orbit(new Vec3(0, 100, -24_000), 20, 8, 2_500), "road-ramp-foot");
            pictured(canvas, place, new Orbit(new Vec3(0, 1_200, 0), 10, 10, 2_400), "road-on-the-viaduct");
            pictured(canvas, place, new Orbit(new Vec3(0, 600, 6_000), 120, 16, 7_500), "road-spiral");
            pictured(canvas, place, new Orbit(new Vec3(0, 300, 200), 80, 4, 2_200), "road-under-the-viaduct");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void theWalksOwnStageCarriesItsFigureUpTheRampOnTheRoad() {
        final Roads roads = new Roads();
        final String[] start = roads.start().split(",");
        final Stage stage = new OnThings(roads.core(), roads.state(), roads);
        stage.sized(new Biped());
        stage.set(new Spot(Double.parseDouble(start[0]) * 100, 0, Double.parseDouble(start[1]) * 100), 0);
        Standing standing = stage.standing();
        for (int tick = 0; tick < 1_200; tick++) {
            standing = stage.ticked(new Wish(1, 0, 0, true, false));
        }
        assertEquals(Optional.of("the ramp road"), standing.on(), "on the ramp's road: " + standing.feet());
        assertTrue(standing.feet().up() > 350, "some metres up it: " + standing.feet());
    }

    private void pictured(final Canvas canvas, final Place place, final Orbit from, final String name)
            throws IOException {
        final Camera seen = from.camera(48, 10);
        canvas.drawn(day.sky(), new Framed(laid, seen, day.light()).filling((double) WIDTH / HEIGHT),
                pass -> place.drawn(pass, seen));
        final BufferedImage image = new com.example.fxsuite.vulkan.worked.Picture(canvas.width(), canvas.pixels())
                .image();
        ImageIO.write(image, "png", Path.of("target", "card", name + ".png").toFile());
    }
}
