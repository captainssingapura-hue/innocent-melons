package melons.innocent.testkit.curved;

import com.example.fxsuite.texture.materials.Grounds;
import com.example.fxsuite.vulkan.bench.Cast;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.onfoot.OnThings;
import com.example.fxsuite.vulkan.onfoot.Stage;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.Outline;
import melons.innocent.testkit.TestKit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The trial of tops that are not level, on the card: each thing drawn as the shape it is, with nothing said by the
 * validation layer; and the bot stood by the core across the mound's flank, each foot on its own ground. Its
 * pictures are written to {@code target/card/curved-*.png}, for the eye.
 */
@Tag("slow")
class CurvedPlaceOnTheCardTest {

    private static final int WIDTH = 1_280;
    private static final int HEIGHT = 720;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();
    private final Curves curves = new Curves();

    @Test
    void eachThingIsDrawnAsTheShapeItIsAndTheBotStandsAcrossTheMoundEachFootOnItsOwnGround() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        final TestKit kit = new TestKit("tried", new BaseMap(Outline.CIRCLE, 100, Grounds.TURF))
                .with((card, laying) -> new CurvedPlace(card, laying));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Place place = kit.placing().apply(card, laid); Cast cast = new Cast(card, laid)) {
            pictured(canvas, place, cast, List.of(), new Orbit(new Vec3(-300, 150, 1_000), 0, 20, 4_600), "curved-all");
            pictured(canvas, place, cast, List.of(), new Orbit(new Vec3(-2_000, 100, 1_000), -20, 18, 2_200),
                    "curved-mound");
            pictured(canvas, place, cast, List.of(), new Orbit(new Vec3(-500, 100, 900), 30, 14, 900),
                    "curved-boulder");
            pictured(canvas, place, cast, List.of(), new Orbit(new Vec3(800, 150, 950), 60, 14, 1_900),
                    "curved-slopes");
            pictured(canvas, place, cast, stood(-2_000 + 480, 1_000), new Orbit(new Vec3(-1_520, 210, 1_000), 180, 6,
                    520), "curved-bot-on-the-mound");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** The bot stood by the core at a spot of the mound's flank, facing along it, as its parts in the world. */
    private List<Courier.Placed> stood(final double across, final double along) {
        final Bot bot = new Bot();
        final Stage stage = new OnThings(curves.world().core(), curves.world().state(), curves);
        stage.sized(bot.sizes());
        stage.set(new Spot(across, 400, along), 0);
        Standing standing = stage.standing();
        for (int tick = 0; tick < 240; tick++) {
            standing = stage.ticked(new Wish());
        }
        assertEquals(Curves.MOUND, standing.on().orElseThrow(), "come down onto the mound");
        final OnFeet on = assertInstanceOf(OnFeet.class, standing.posture());
        assertTrue(on.left().rise() - on.right().rise() > 5,
                "its left foot, nearer the mound's top, well above its right: " + on.left().rise() + ", "
                        + on.right().rise());
        final Mat4 stands = new Mat4(new Vec3(standing.feet().across(), standing.feet().up(), standing.feet().along()))
                .times(new Turned(new Vec3(0, 1, 0), standing.yaw()).matrix());
        return bot.held(standing.posture(), standing.hands()).stream()
                .map(part -> new Courier.Placed(part.tone(), stands.times(part.stands()), part.round(), part.tint()))
                .toList();
    }

    private void pictured(final Canvas canvas, final Place place, final Cast cast, final List<Courier.Placed> figure,
                          final Orbit from, final String name) throws IOException {
        final Camera seen = from.camera(48, 10);
        canvas.drawn(day.sky(), new Framed(laid, seen, day.light()).filling((double) WIDTH / HEIGHT), pass -> {
            place.drawn(pass, seen);
            if (!figure.isEmpty()) {
                cast.figure(pass, figure, seen);
            }
        });
        final BufferedImage image = new com.example.fxsuite.vulkan.worked.Picture(canvas.width(), canvas.pixels())
                .image();
        ImageIO.write(image, "png", Path.of("target", "card", name + ".png").toFile());
    }
}
