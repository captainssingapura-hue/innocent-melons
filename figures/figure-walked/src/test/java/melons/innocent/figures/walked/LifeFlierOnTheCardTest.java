package melons.innocent.figures.walked;

import com.example.fxsuite.vulkan.bench.Cast;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Chasing;
import com.example.fxsuite.vulkan.flight.Flier;
import com.example.fxsuite.vulkan.flight.Grounding;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shelled robot as a flight's figure on the card, by day with shadows, nothing said by the validation layer:
 * standing, walking and running by the simple gait, on a step, in the air, on its jets, and seen from its own eyes
 * without its head. Pictures of each kept in {@code target/card}; and how long a frame takes with it, and with the
 * walks' bot of boxes in its place, said.
 */
@Tag("slow")
class LifeFlierOnTheCardTest {

    private static final int WIDTH = 960;
    private static final int HEIGHT = 540;
    private static final double TICK = 1.0 / 120;

    private final Path folder = Path.of("target", "card");
    private final Daylight day = new Daylight();

    /** What grounds a flight's figure for the test: on its feet or not, gone so far, the ground so high. */
    private record Ground(boolean afoot, double strode, double step) implements Grounding {
        @Override
        public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
            return Optional.empty();
        }

        @Override
        public double rise(final double across, final double along) {
            return across > 0 ? step : 0;
        }
    }

    @Test
    void theShelledRobotIsDrawnAsAFlightHasItWithNothingSaid() throws IOException {
        Files.createDirectories(folder);
        final LifeFlier flier = new LifeFlier("shelled");
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Cast cast = new Cast(card, laid); Shaded shadows = new Shaded(card, laid, 4096)) {
                flier.carded(card, laid);
                final Shadowing by = shadows.offered().getLast();
                final Camera side = new Orbit(new Vec3(0, 95, 0), -90, 6, 420).camera(40, 5);
                kept(canvas, laid, cast, shadows, by, side, flier, flown(0, 0, true, 0, 0), "flier-standing.png");
                walked(canvas, laid, cast, shadows, by, side, flier, 320, "flier-walking.png");
                walked(canvas, laid, cast, shadows, by, side, flier, 760, "flier-running.png");
                kept(canvas, laid, cast, shadows, by, new Orbit(new Vec3(0, 95, 0), 0, 6, 420).camera(40, 5),
                        flier, flown(0, 0, true, 0, 18), "flier-on-a-step.png");
                kept(canvas, laid, cast, shadows, by, side, flier, new Flier(new Aloft(new Vec3(0, 60, 0), 0,
                        new Vec3(0, 200, 300), 2, 0), new Ground(false, 0, 0), 1, false), "flier-in-the-air.png");
                kept(canvas, laid, cast, shadows, by, side, flier, new Flier(new Aloft(new Vec3(0, 80, 0), 0,
                        new Vec3(0, 0, 1_200), 2, 0.8), new Ground(false, 0, 0), 1, false), "flier-on-its-jets.png");
                final Flier still = flown(0, 0, true, 0, 0);
                final Vec3 eye = flier.eyes(new Flier(still.shown(), still.ground(), 1, true));
                final Camera own = new Chasing().own(eye, 0);
                kept(canvas, laid, cast, shadows, by, own, flier, new Flier(still.shown(), still.ground(), 1, true),
                        "flier-own-eyes.png");
                timed(canvas, laid, cast, shadows, by, side, flier);
                flier.uncarded();
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
        assertTrue(Files.size(folder.resolve("flier-own-eyes.png")) > 0);
    }

    /** A flight's figure where the test has it: going {@code speed} ahead, gone {@code strode}, the step so high. */
    private Flier flown(final double speed, final double strode, final boolean afoot, final double thrust,
                        final double step) {
        return new Flier(new Aloft(new Vec3(0, 0, 0), 0, new Vec3(0, 0, speed), 2, thrust),
                new Ground(afoot, strode, step), 1, false);
    }

    /** The figure walked on at {@code speed} for a second and a third, then drawn and kept as {@code name}. */
    private void walked(final Canvas canvas, final Laid laid, final Cast cast, final Shaded shadows,
                        final Shadowing by, final Camera camera, final LifeFlier flier, final double speed,
                        final String name) throws IOException {
        for (int tick = 0; tick < 160; tick++) {
            flier.rig(flown(speed, tick * speed * TICK, true, 0, 0));
        }
        kept(canvas, laid, cast, shadows, by, camera, flier, flown(speed, 160 * speed * TICK, true, 0, 0), name);
    }

    /** One frame of the figure as {@code flown} has it, kept as {@code name}. */
    private void kept(final Canvas canvas, final Laid laid, final Cast cast, final Shaded shadows,
                      final Shadowing by, final Camera camera, final LifeFlier flier, final Flier flown,
                      final String name) throws IOException {
        drawn(canvas, laid, cast, shadows, by, camera, pass -> flier.drawn(pass, camera, flown));
        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png", folder.resolve(name).toFile());
    }

    /** One frame on {@code canvas}: the ground and whatever {@code drawing} draws, by day, with shadows. */
    private void drawn(final Canvas canvas, final Laid laid, final Cast cast, final Shaded shadows,
                       final Shadowing by, final Camera camera, final Consumer<Pass> drawing) {
        shadows.drawn(canvas, day.sky(), new Framed(laid, camera, day.light()), by,
                new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 600, 600), drawing, pass -> {
                    cast.ground(pass, camera);
                    drawing.accept(pass);
                });
    }

    /** How long a frame takes with the robot walking, and with the walks' bot of boxes in its place, said. */
    private void timed(final Canvas canvas, final Laid laid, final Cast cast, final Shaded shadows,
                       final Shadowing by, final Camera camera, final LifeFlier flier) {
        final Bot bot = new Bot();
        final Spot nowhere = new Spot(0, 0, 0);
        final OnFeet standing = new OnFeet(new Foot(-10), new Foot(10), nowhere, 0, 0, 0, Leg.LEFT);
        final double[] took = new double[2];
        for (int way = 0; way < 2; way++) {
            final int which = way;
            final Consumer<Pass> drawing = pass -> {
                if (which == 0) {
                    flier.drawn(pass, camera, flown(320, 1_000, true, 0, 0));
                } else {
                    cast.figure(pass, bot.held(standing, new Hands()), camera);
                }
            };
            for (int warm = 0; warm < 10; warm++) {
                drawn(canvas, laid, cast, shadows, by, camera, drawing);
            }
            final long began = System.nanoTime();
            for (int frame = 0; frame < 40; frame++) {
                drawn(canvas, laid, cast, shadows, by, camera, drawing);
            }
            took[way] = (System.nanoTime() - began) / 1e6 / 40;
        }
        System.out.printf(Locale.ROOT, "a frame of %d by %d with shadows by %s: %.2f ms with the robot, %.2f ms with"
                + " the bot of boxes%n", WIDTH, HEIGHT, by, took[0], took[1]);
    }
}
