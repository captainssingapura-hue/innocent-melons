package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The matrix of towers drawn, and a flight among them kept out of their boxes. */
class TowersOnTheCardTest {

    private static final int WIDTH = 1_600;
    private static final int HEIGHT = 900;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();

    @Test
    void everyTowerOfTheMatrixIsDrawnFromItsFacesAlone() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Place place = new TowersPlace(card, laid, new Stand())) {
            System.out.println(place.said());
            assertTrue(place.said().startsWith("13 towers of one skeleton, as 13 meshes"), place.said());
            pictured(canvas, place, new Orbit(new Vec3(0, 3_000, 7_500), 200, 22, 34_000), "towers-all");
            pictured(canvas, place, new Orbit(new Vec3(0, 3_500, 0), 185, 10, 20_000), "towers-being-built");
            pictured(canvas, place, new Orbit(new Vec3(-3_750, 3_500, 7_500), 185, 10, 17_000), "towers-envelopes");
            pictured(canvas, place, new Orbit(new Vec3(-3_750, 3_500, 15_000), 185, 10, 17_000), "towers-abandoned");
            pictured(canvas, place, new Orbit(new Vec3(0, 3_000, 0), 215, 8, 6_000), "tower-half-built-close");
            pictured(canvas, place, new Orbit(new Vec3(3_750, 4_000, 15_000), 215, 5, 5_000), "tower-abandoned-close");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aFlightIsKeptOutOfATowersBoxesAndSlidesAlongThem() {
        final CoarseLook look = new Stand().look();
        assertEquals(13 + 5 * 2, look.boxes(), "a box a tower, and two more for each crane");
        final Vec3 before = new Vec3(0, 1_000, 7_500 - 1_700);
        final Vec3 into = look.allowed(before, new Vec3(30, 1_000, 7_500 - 1_500));
        assertEquals(30, into.x(), 1e-9, "it slides across the face");
        assertEquals(before.z(), into.z(), 1e-9, "and goes no nearer");
        final Vec3 over = new Vec3(0, 9_000, 7_500);
        assertEquals(over, look.allowed(new Vec3(0, 9_000, 7_400), over), "over the roof nothing bars it");
    }

    private void pictured(final Canvas canvas, final Place place, final Orbit from, final String name)
            throws IOException {
        final Camera seen = from.camera(48, 10);
        canvas.drawn(day.sky(), new Framed(laid, seen, day.light()).filling((double) WIDTH / HEIGHT), pass -> {
            place.drawn(pass, seen);
            place.seenThrough(pass, seen);
        });
        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                Path.of("target", "card", name + ".png").toFile());
    }
}
