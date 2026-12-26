package melons.innocent.demos.town;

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
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Melon town on the card: every street, the elevated road and every building drawn with the validation layer silent,
 * pictured from high over it, from over a corner, along the elevated road and from a street, written to
 * {@code target/card}.
 */
@Tag("slow")
class TownOnTheCardTest {

    private static final int WIDTH = 1_280;
    private static final int HEIGHT = 720;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();

    @Test
    void theWholeTownIsDrawn() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Place place = new TownPlace(card, laid)) {
            assertTrue(place.said().contains(" buildings, "), place.said());
            System.out.println(place.said());
            pictured(canvas, place, new Orbit(new Vec3(0, 0, 0), 30, 55, 140_000), "town-from-high");
            pictured(canvas, place, new Orbit(new Vec3(-20_000, 2_000, -20_000), 225, 25, 60_000), "town-a-corner");
            pictured(canvas, place, new Orbit(new Vec3(0, 900, -20_000), 180, 6, 3_000), "town-on-the-viaduct");
            pictured(canvas, place, new Orbit(new Vec3(-30_000, 170, -15_000), 270, 4, 2_500), "town-a-street");
            pictured(canvas, place, new Orbit(new Vec3(-20_000, 3_000, -26_000), 200, 10, 9_000), "town-blocks-close");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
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
