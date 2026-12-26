package melons.innocent.figures.walked;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.bench.Cast;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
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
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Upright;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;
import melons.innocent.physics.existences.Movements;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shelled robot on the card holding what the core's walker does, by day with shadows, nothing said by the
 * validation layer: standing, walking, running, marching, carrying a melon, in the air and on its jets, each seen
 * from its side and its front. Pictures of each kept in {@code target/card}, for the eye; and how long it takes to
 * draw, said.
 */
@Tag("slow")
class LifeFigureOnTheCardTest {

    private static final int WIDTH = 960;
    private static final int HEIGHT = 540;
    private static final int PIXELS = 4096;
    private static final double SHADED = 600;

    private final Path folder = Path.of("target", "card");
    private final Daylight day = new Daylight();
    private final Leaf<?> walk = new Movements.GenericWalk();

    /** What is drawn: a posture held with its hands so, going as a gait does, called so in its picture's name. */
    private record Held(String name, Upright posture, Hands hands, Leaf<?> going) {
    }

    @Test
    void theShelledRobotHoldsWhatTheWalkerDoesOnTheCardWithNothingSaid() throws IOException {
        Files.createDirectories(folder);
        final LifeFigure figure = new LifeFigure("shelled");
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Cast cast = new Cast(card, laid); Shaded shadows = new Shaded(card, laid, PIXELS)) {
                figure.carded(card, laid);
                final Shadowing by = shadows.offered().getFirst();
                for (final Held held : held(figure)) {
                    for (final double round : new double[] {-90, 0}) {
                        final Camera camera = new Orbit(new Vec3(0, 95, 0), round, 6, 420).camera(40, 5);
                        drawn(canvas, laid, cast, shadows, by, camera, pass -> figure.drawn(pass, camera, new Mat4(),
                                held.posture(), held.hands(), held.going(), false));
                        kept(canvas, held.name() + (round == 0 ? "-front.png" : "-side.png"));
                    }
                }
                final Held running = held(figure).get(2);
                final Camera camera = new Orbit(new Vec3(0, 95, 0), -60, 6, 420).camera(40, 5);
                for (final Shadowing way : shadows.offered()) {
                    final double with = timed(canvas, laid, cast, shadows, way, camera, pass -> figure.drawn(pass,
                            camera, new Mat4(), running.posture(), running.hands(), running.going(), false));
                    final double without = timed(canvas, laid, cast, shadows, way, camera, pass -> { });
                    System.out.printf(Locale.ROOT, "a frame of %d by %d with shadows by %s: %.2f ms with the robot,"
                            + " %.2f ms without%n", WIDTH, HEIGHT, way, with, without);
                }
                figure.uncarded();
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** Each thing it is drawn doing. */
    private List<Held> held(final LifeFigure figure) {
        final Stepped walker = new Stepped(figure.sizes(), walk, List.of());
        final Standing standing = walker.after(30, new Wish());
        final Standing walking = walker.after(250, new Wish(1, 0, 0, false, false));
        final Standing running = walker.after(250, new Wish(1, 0, 0, true, false));
        final Standing parade = new Stepped(figure.sizes(), new Movements.ParadeStep(), List.of()).after(300,
                new Wish(1, 0, 0, false, false));
        final Standing melon = new Stepped(figure.sizes(), walk, List.of(new Movements.GenericCarry())).after(250,
                new Wish(1, 0, 0, false, false));
        return List.of(new Held("standing", standing.posture(), standing.hands(), walk),
                new Held("walking", walking.posture(), walking.hands(), walk),
                new Held("running", running.posture(), running.hands(), walk),
                new Held("parade-step", parade.posture(), parade.hands(), new Movements.ParadeStep()),
                new Held("carrying", melon.posture(), melon.hands(), walk),
                new Held("in-the-air", new InTheAir(new Spot(0, 200, 400), new Spot(0, 0, 0), 0, Leg.RIGHT),
                        new Hands(), walk),
                new Held("on-its-jets", new OnJets(new Spot(0, 100, 1_200), 0.8, 0, Leg.LEFT), new Hands(), walk));
    }

    /** One frame on {@code canvas}: the ground and whatever {@code drawing} draws, by day, with shadows. */
    private void drawn(final Canvas canvas, final Laid laid, final Cast cast, final Shaded shadows,
                       final Shadowing by, final Camera camera, final Consumer<Pass> drawing) {
        final Consumer<Pass> all = pass -> {
            cast.ground(pass, camera);
            drawing.accept(pass);
        };
        shadows.drawn(canvas, day.sky(), new Framed(laid, camera, day.light()), by,
                new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), SHADED, SHADED), drawing, all);
    }

    /** How long a frame so takes to draw, in milliseconds, over many. */
    private double timed(final Canvas canvas, final Laid laid, final Cast cast, final Shaded shadows,
                         final Shadowing by, final Camera camera, final Consumer<Pass> drawing) {
        for (int warm = 0; warm < 10; warm++) {
            drawn(canvas, laid, cast, shadows, by, camera, drawing);
        }
        final long began = System.nanoTime();
        final int frames = 40;
        for (int frame = 0; frame < frames; frame++) {
            drawn(canvas, laid, cast, shadows, by, camera, drawing);
        }
        final double each = (System.nanoTime() - began) / 1e6 / frames;
        assertTrue(each > 0, "frames take some time");
        return each;
    }

    /** What {@code canvas} shows, written to {@code name} in the pictures' folder. */
    private void kept(final Canvas canvas, final String name) throws IOException {
        final Picture p = new Picture(canvas.width(), canvas.pixels());
        ImageIO.write(p.image(), "png", folder.resolve(name).toFile());
    }
}
