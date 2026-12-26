package melons.innocent.figures.walked;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.hand.HandPose;
import com.example.fxsuite.life.body.hand.HandRig;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.vulkan.bench.Cast;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.figures.drawn.Eyes;
import melons.innocent.figures.drawn.FigureDrawn;
import melons.innocent.figures.drawn.Gilt;
import melons.innocent.figures.posed.Built;
import melons.innocent.figures.posed.Footwear;
import melons.innocent.figures.posed.Strolling;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Both of the Life unit's robots' heads close on the card, by day with shadows, nothing said by the validation
 * layer: in sunglasses and with their lit eye bar, from the front, three-quarter, the side and a little above.
 * Pictures of each kept in {@code target/card}, for the eye.
 */
@Tag("slow")
class SunglassesOnTheCardTest {

    private static final int SIZE = 640;

    private final Path folder = Path.of("target", "card");
    private final Daylight day = new Daylight();

    /** A view of the head: what it is called, how far round and how far down it looks. */
    private record View(String name, double round, double down) {
    }

    @Test
    void eachRobotsHeadIsDrawnInSunglassesAndWithItsBarWithNothingSaid() throws IOException {
        Files.createDirectories(folder);
        final List<View> views = List.of(new View("front", 180, 4), new View("three-quarter", 145, 6),
                new View("side", 90, 4), new View("above", 170, 30));
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Cast cast = new Cast(card, laid); Shaded shadows = new Shaded(card, laid, 2048);
                 FigureDrawn drawn = new FigureDrawn(card, laid)) {
                final Shadowing by = shadows.offered().getLast();
                drawn.painted(new Gilt().suit());
                for (final String kind : List.of("shelled", "framed")) {
                    final Avatar avatar = new Made(kind).avatar();
                    final int glasses = drawn.add(avatar, new HandRig(new HandPose().gripping()));
                    new Eyes("glasses").given(drawn, glasses, avatar);
                    final int bar = drawn.add(avatar, new HandRig(new HandPose().gripping()));
                    final Rig rig = new Strolling(new Built(avatar.bound().proportions(),
                            new Footwear(avatar.raised(), avatar.tread()))).of(0, 0, 0, 0);
                    final V3 eyes = rig.place(Part.HEAD, new V3(0, 7, 8));
                    for (final View view : views) {
                        final Camera camera = new Orbit(new Vec3(eyes.x(), eyes.y(), eyes.z()), view.round(),
                                view.down(), 60).camera(30, 2);
                        for (final int figure : new int[] {glasses, bar}) {
                            final java.util.function.Consumer<com.example.fxsuite.vulkan.device.Pass> drawing =
                                    pass -> drawn.drawn(pass, camera, figure, rig, new Mat4(), Set.of());
                            shadows.drawn(canvas, day.sky(), new Framed(laid, camera, day.light()), by,
                                    new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 300, 300), drawing,
                                    pass -> {
                                        cast.ground(pass, camera);
                                        drawing.accept(pass);
                                    });
                            ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                                    folder.resolve("head-" + kind + "-" + view.name()
                                            + (figure == glasses ? "-glasses.png" : "-bar.png")).toFile());
                        }
                    }
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
