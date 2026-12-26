package melons.innocent.grounds.houses;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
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
import melons.innocent.core.moving.Machinery;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.OnTheRide;
import melons.innocent.grounds.walk.RidePlace;
import melons.innocent.houses.walk.Roofed;
import melons.innocent.testkit.umbrella.AtWork;
import melons.innocent.towers.walk.StoodAt;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A village house on the turntable on the shuttle, ridden with no window: what it is in and where it is are the
 * scene's alone; it and its tiles are drawn where the scene has it; and whoever walks in at its front is carried with
 * it, moved and turned.
 */
@Tag("slow")
class HouseRiddenTest {

    private static final double TICK = 1.0 / 120;
    private static final Path FIGURE = new Path("the figure");
    private static final Path HOUSE = new Path(HouseRide.HOUSE);

    private final HouseRide house = new HouseRide();
    private final OnTheRide ride = house.ride();

    private Scene after(final double seconds) {
        Scene scene = ride.scene();
        final Machinery machinery = new Machinery(ride.movers());
        for (int tick = 0; tick < 120 * seconds; tick++) {
            scene = machinery.ticked(scene, TICK);
        }
        return scene;
    }

    @Test
    void aSpotInTheRoomIsInTheHouseOnTheTurntableOnTheShuttleWhereverTheyHaveGone() {
        for (final double seconds : new double[] {0, 5, 11}) {
            final Scene scene = after(seconds);
            final Spot within = scene.frame(HOUSE).outward(new Spot(250, 150, -100));
            assertEquals(Optional.of(new Path(HouseRide.HOUSE, "room 1 of storey 1")), scene.space(within), "at "
                    + seconds + " s");
            assertEquals(Optional.of(ride.table()), scene.thing(HouseRide.HOUSE).attached().on());
            assertEquals(Optional.of(ride.shuttle()), scene.thing(ride.table().thing()).attached().on());
            assertTrue(scene.roots().contains(ride.shuttle().thing()) && !scene.roots().contains(HouseRide.HOUSE),
                    "only the shuttle stands in the world itself");
        }
        assertTrue(after(11).frame(HOUSE).at().minus(ride.scene().frame(HOUSE).at()).length() > 1_000, "having gone"
                + " some way");
    }

    @Test
    void theHouseAndItsTilesAreDrawnWhereTheSceneHasItMovedAndTurned() {
        final List<Spot> corners = List.of(new Spot(-535, 268, 392), new Spot(495, 0, -325), new Spot(0, 480, 0));
        for (final double seconds : new double[] {0, 4, 9, 15}) {
            final Scene scene = after(seconds);
            final Frame frame = scene.frame(HOUSE);
            for (final Mat4 drawn : List.of(ride.drawn(scene, HOUSE), new StoodAt(frame).matrix())) {
                for (final Spot corner : corners) {
                    assertEquals(0, put(drawn, corner).minus(frame.outward(corner)).length(), 1e-6, "at "
                            + seconds + " s, " + corner);
                }
            }
        }
        final Scene last = after(15);
        final Spot ahead = last.frame(HOUSE).outward(new Spot(0, 0, 100)).minus(last.frame(HOUSE).at());
        assertTrue(Math.abs(ahead.across()) > 5, "it has turned: " + ahead);
    }

    private Spot put(final Mat4 matrix, final Spot own) {
        final double[] at = new double[3];
        for (int row = 0; row < at.length; row++) {
            at[row] = matrix.at(row, 0) * own.across() + matrix.at(row, 1) * own.up() + matrix.at(row, 2)
                    * own.along() + matrix.at(row, 3);
        }
        return new Spot(at[0], at[1], at[2]);
    }

    /**
     * The bot walks in from before the house, up onto its floor, which is the 30 cm of its slab over the table; that is
     * more than the dog steps up, so the dog is set down within.
     */
    @Test
    void whoeverWalksInAndStandsWithinIsCarriedAndStaysWhereTheyStand() {
        for (int figure = 0; figure < 2; figure++) {
            final InScene setting = new InScene(ride.scene());
            final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
            engines.chosen(figure);
            final Roaming going = new AtWork(setting, engines, scene -> { }, ride::movers).told(new Flying((x, z) -> 0,
                    figure == 0 ? "0,6,180,1.5" : "0,2,180,1.5", new KeptOut(setting), engines)).roaming(new Scripted(
                            figure == 0
                            ? "CONTROL:0.6;SHIFT+W:1.9;:14" : "F;:0.8;SHIFT+W:1.5;:16"), Optional.empty(), new Skies(
                                    new Asked(0)));
            Scene stood = null;
            double took = 0;
            double worst = 0;
            int steps = 0;
            for (int tick = 1; !going.over(); tick++) {
                final long began = System.nanoTime();
                going.stepped(TICK);
                final double one = (System.nanoTime() - began) / 1e6;
                if (tick > 240) {
                    took += one;
                    worst = Math.max(worst, one);
                    steps++;
                }
                stood = tick == 120 * 7 ? setting.scene() : stood;
            }
            final Scene last = setting.scene();
            final Spot was = stood.frame(HOUSE).inward(stood.frame(FIGURE).at());
            final Spot is = last.frame(HOUSE).inward(last.frame(FIGURE).at());
            System.out.println(String.format(Locale.ENGLISH, "RIDE figure %d stands at %s in the house; a step %.3f ms,"
                    + " %.3f at worst", figure, is, took / steps, worst));
            assertTrue(is.along() < 250 && is.along() > -300 && Math.abs(is.up()) < 2, "within: " + is);
            assertTrue(is.minus(was).length() < 3, "where it stood: " + was + ", " + is);
            final Spot carried = last.frame(FIGURE).at().minus(stood.frame(FIGURE).at());
            assertTrue(carried.length() > 1_500, "carried far over the ground: " + carried);
        }
    }

    @Test
    void theHouseRidesUnderItsTilesOnTheCard() throws IOException {
        Files.createDirectories(java.nio.file.Path.of("target", "card"));
        final Scene scene = after(9);
        try (Card card = new Card(); Canvas canvas = card.canvas(1_600, 900)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Roofed place = new Roofed(card, laid, new RidePlace(card, laid, ride, () -> scene, Optional.empty()),
                    house.roofs(), () -> scene); Shaded shadows = new Shaded(card, laid, 4_096)) {
                final Spot at = scene.frame(HOUSE).at();
                final Vec3 middle = new Vec3(at.across(), at.up() + 200, at.along());
                final Camera seen = new Orbit(middle, 215, 16, 2_600).camera(48, 10);
                place.readied(seen);
                final Daylight day = new Daylight();
                final Consumer<Pass> all = pass -> place.drawn(pass, seen);
                shadows.drawn(canvas, day.sky(), new Framed(laid, seen, day.light()), card.rays() ? Shadowing.RAYS
                        : Shadowing.PICTURE, new Beam(middle, day.light().sunTowards(), 6_000, 6_000), all, pass -> {
                            place.drawn(pass, seen);
                            place.seenThrough(pass, seen);
                        });
                ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png", java.nio.file.Path.of(
                        "target", "card", "house-on-the-ride.png").toFile());
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
