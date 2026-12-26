package melons.innocent.glm.rider;

import com.example.fxsuite.existence.Figures;
import com.example.fxsuite.life.body.BoundPose;
import com.example.fxsuite.life.body.Detail;
import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.RobotDesign;
import com.example.fxsuite.life.body.RobotParts;
import com.example.fxsuite.life.body.robot.RobotPieces;
import com.example.fxsuite.life.body.vulkan.Sheet;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Shadowing;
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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The bench's view on the card: the motorcycle alone, then a framed robot riding it, by day with shadows, nothing
 * said by the validation layer; the rider covering more of the picture than the bike alone; the bars turned and the
 * bike leaned drawn otherwise. Pictures of each kept in {@code target/card}, for the eye.
 */
@Tag("slow")
class RiderViewOnTheCardTest {

    private static final int WIDTH = 640;
    private static final int HEIGHT = 480;

    private final Daylight day = new Daylight();
    private final Path folder = Path.of("target", "card");
    private final BikeRidden bike = new BikeRidden();
    private final Seated seated = new Seated();

    @Test
    void aFramedRobotRidesTheBikeWithNothingSaidTheBarsTurnedAndTheBikeLeanedDrawnOtherwise() throws IOException {
        Files.createDirectories(folder);
        final Camera camera = new Orbit(new Vec3(-20, 90, bike.centre()), -60, 8, 420).camera(40, 5);
        try (Card card = new Card();
             Canvas canvas = card.canvas(WIDTH, HEIGHT);
             RiderView view = new RiderView(card, new Laid().asking(card.rays()), bike)) {
            final Shadowing by = view.offered().getFirst();
            view.drawn(canvas, ride(0, 0), camera, day, true, by);
            final Picture alone = kept(canvas, "rider-bike-alone.png");
            view.add(framed());
            view.drawn(canvas, ride(0, 0), camera, day, true, by);
            final Picture riding = kept(canvas, "rider-framed-robot.png");
            view.drawn(canvas, ride(20, -25), camera, day, true, by);
            final Picture leaned = kept(canvas, "rider-turned-and-leaned.png");
            final Camera side = new Orbit(new Vec3(-20, 90, bike.centre()), -90, 2, 380).camera(40, 5);
            view.drawn(canvas, ride(0, 0), side, day, true, by);
            kept(canvas, "rider-from-the-side.png");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
            final int rider = changed(alone, riding);
            assertTrue(rider > WIDTH * HEIGHT / 100, "the rider covers some of the picture: " + rider);
            assertTrue(changed(riding, leaned) > rider / 2, "turned and leaned, drawn otherwise");
        }
    }

    /** The bike ridden by the first figure, 188 cm tall, its bars turned {@code steer} and leaned {@code lean}. */
    private Ride ride(final double steer, final double lean) {
        final Places places = bike.places(steer);
        final Seating seating = new Seating(places.seat(), 188);
        return new Ride(bike, steer, lean, 0, seated.sat(seating, places), seating);
    }

    /** A framed robot, its frame bare and coarse, as the card draws it. */
    private Avatar framed() {
        final RobotPieces pieces = new RobotPieces();
        final List<Avatar.Piece> drawn = new ArrayList<>();
        for (final RobotParts.Piece p : RobotParts.INSTANCE.of(pieces.bound(), RobotDesign.DEFAULT, Paint.FRAME,
                new Detail(1.0))) {
            final var mesh = new Sheet(p.mesh().points(), p.mesh().triangles()).mesh();
            if (!mesh.corners().isEmpty()) {
                drawn.add(new Avatar.Piece(p.part(), p.paint(), mesh));
            }
        }
        return new Avatar(new Figures.FramedRobot(), new Rig(Proportions.MODEL, BoundPose.INSTANCE.pose(), false),
                drawn);
    }

    /** What {@code canvas} shows, written to {@code name} in the pictures' folder. */
    private Picture kept(final Canvas canvas, final String name) throws IOException {
        final Picture p = new Picture(canvas.width(), canvas.pixels());
        ImageIO.write(p.image(), "png", folder.resolve(name).toFile());
        return p;
    }

    /** How many pixels of {@code b} are not as they are in {@code a}. */
    private int changed(final Picture a, final Picture b) {
        int n = 0;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                n += a.at(x, y) != b.at(x, y) ? 1 : 0;
            }
        }
        return n;
    }
}
