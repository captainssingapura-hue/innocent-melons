package melons.innocent.testkit.playground;

import com.example.fxsuite.texture.materials.Grounds;
import com.example.fxsuite.vulkan.bench.Cast;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.worked.Daylight;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The robot on four legs caught as it goes over planks, a gap, a stair and a ramp, on the card: its pictures are
 * written to {@code target/card/robot-*.png}, for the eye. None of its legs is ever asked further than it reaches.
 */
class RobotOnTheCardTest {

    private static final int WIDTH = 1_280;
    private static final int HEIGHT = 720;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();
    private final Playground playground = new Playground();

    /** The robot gone so many centimetres along a lane, as it is then drawn, and where it is. */
    private Flown gone(final String name, final double far) {
        final Lane lane = playground.lanes().stream().filter(one -> one.name().startsWith(name)).findFirst()
                .orElseThrow();
        final Engines engines = playground.engines();
        engines.chosen(Trying.FOUR);
        final Vec3 start = new Vec3(lane.start().across(), lane.start().up() + 2, lane.start().along());
        engines.sent(start, lane.yaw());
        final Flown flown = new Flown(new Steered(lane, true, 0.4), Optional.empty(), Optional.empty(), (x, z) -> 0,
                new Bot(), new Aloft(start, lane.yaw(), 3), new KeptOut(playground), engines);
        while (!flown.over() && Math.abs(flown.shown(1).feet().z() - start.z()) < far) {
            flown.stepped(1.0 / 120);
        }
        assertTrue(!flown.over(), name + ": it got that far");
        return flown;
    }

    @Test
    void itIsDrawnWithItsFeetOnWhatItGoesOver() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        final TestKit kit = new TestKit("tried", new BaseMap(Outline.CIRCLE, 400, Grounds.TURF))
                .with((card, laying) -> new PlaygroundPlace(card, laying, playground, playground.engines()));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Place place = kit.placing().apply(card, laid); Cast cast = new Cast(card, laid)) {
            pictured(canvas, place, cast, gone("22 twin planks 20 cm wide, 20 cm apart", 600), "planks");
            pictured(canvas, place, cast, gone("8 gap 30", 400), "gap");
            pictured(canvas, place, cast, gone("6 stair up, ordinary", 560), "stair");
            pictured(canvas, place, cast, gone("1 slope up 30", 700), "slope");
            pictured(canvas, place, cast, gone("4 riser up 15", 385), "riser");
            pictured(canvas, place, cast, gone("5 riser down 200", 360), "edge");
            pictured(canvas, place, cast, gone("5 riser down 200", 440), "tipping");
            pictured(canvas, place, cast, gone("5 riser down 45", 440), "ledge");
            pictured(canvas, place, cast, flying(":0.3;F;:0.15"), "spreading");
            pictured(canvas, place, cast, flying(":0.3;F;:2"), "hovering");
            pictured(canvas, place, cast, flying(":0.3;F;:2;W:0.7"), "leaning");
            pictured(canvas, place, cast, flying(":0.3;F;:2;CONTROL:0.55"), "landing");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** The robot after {@code script}, begun on a level lane. */
    private Flown flying(final String script) {
        final Engines engines = playground.engines();
        engines.chosen(Trying.FOUR);
        final Lane lane = playground.lanes().getFirst();
        final Vec3 start = new Vec3(lane.start().across(), lane.start().up() + 2, lane.start().along());
        engines.sent(start, lane.yaw());
        final Flown flown = new Flown(new Scripted(script), Optional.empty(), Optional.empty(), (x, z) -> 0,
                new Bot(), new Aloft(start, lane.yaw(), 3), new KeptOut(playground), engines);
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        return flown;
    }

    private void pictured(final Canvas canvas, final Place place, final Cast cast, final Flown flown,
                          final String name) throws IOException {
        final List<Courier.Placed> figure = flown.figures(1);
        final Vec3 feet = flown.shown(1).feet();
        final Camera seen = new Orbit(feet.plus(new Vec3(0, 25, 0)), flown.yaw(1) + 50, 16, 260).camera(48, 10);
        canvas.drawn(day.sky(), new Framed(laid, seen, day.light()).filling((double) WIDTH / HEIGHT), pass -> {
            place.drawn(pass, seen);
            cast.figure(pass, figure, seen);
        });
        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                Path.of("target", "card", "robot-" + name + ".png").toFile());
    }
}
