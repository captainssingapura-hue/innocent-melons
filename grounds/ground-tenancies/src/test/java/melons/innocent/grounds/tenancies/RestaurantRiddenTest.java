package melons.innocent.grounds.tenancies;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Machinery;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.OnTheRide;
import melons.innocent.testkit.umbrella.AtWork;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A two-storey restaurant let in a plain shell on the turntable on the shuttle, ridden with no window: what it is in
 * and where it is are the scene's alone, it is drawn where the scene has it, and whoever walks in at its front and up
 * its stair is carried with it, moved and turned.
 */
@Tag("slow")
class RestaurantRiddenTest {

    private static final double TICK = 1.0 / 120;
    private static final Path FIGURE = new Path("the figure");
    private static final Path TENANCY = new Path(RestaurantRide.TENANCY);
    /**
     * Where the bot is set down, just before the restaurant's way in, in the middle of its front; and how it is walked
     * in, turned to its left, walked along to its stair at its left side, turned back and walked up.
     */
    private static final String BEFORE = "0,-6.6,0,1";
    private static final String UP = "CONTROL:0.3;SHIFT+W:0.6;@-90:0.5;SHIFT+W:1.85;@90:0.5;SHIFT+W:3.2;:1";
    /** The robot dog, which stops its propellers to come down and goes more slowly. */
    private static final String DOG = "F;:0.8;SHIFT+W:2;@-90:1;SHIFT+W:4.6;@90:1;SHIFT+W:9;:1";

    private final RestaurantRide restaurant = new RestaurantRide();
    private final OnTheRide ride = restaurant.ride();

    /** The scene after each second of {@code script}, begun {@code at}. */
    private List<Scene> rode(final int figure, final String at, final String script) {
        final InScene setting = new InScene(ride.scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        engines.chosen(figure);
        final Roaming going = new AtWork(setting, engines, scene -> { }, ride::movers).told(new Flying((x, z) -> 0,
                at, new KeptOut(setting), engines)).roaming(new Scripted(script), Optional.empty(),
                new Skies(new Asked(0)));
        final List<Scene> each = new ArrayList<>();
        for (int tick = 1; !going.over(); tick++) {
            going.stepped(TICK);
            if (tick % 120 == 0) {
                each.add(setting.scene());
            }
        }
        return each;
    }

    /** Where the figure is in the restaurant's own frame. */
    private Spot within(final Scene scene) {
        return scene.frame(TENANCY).inward(scene.frame(FIGURE).at());
    }

    @Test
    void theRestaurantIsLetInTheShellOnTheTurntableOnTheShuttleAndASpotUpstairsIsInTheRestaurant() {
        Scene scene = ride.scene();
        final Machinery machinery = new Machinery(ride.movers());
        for (int tick = 0; tick <= 120 * 12; tick++) {
            if (tick % (120 * 4) == 0) {
                final Spot upstairs = scene.frame(TENANCY).outward(new Spot(300, 550, 300));
                assertEquals(Optional.of(TENANCY), scene.space(upstairs), "at " + tick / 120 + " s");
                final Spot below = scene.frame(TENANCY).outward(new Spot(-450, 150, 300));
                assertEquals(Optional.of(TENANCY), scene.space(below), "downstairs too");
                assertEquals(Optional.of(new Path(RestaurantRide.SHELL)), scene.thing(RestaurantRide.TENANCY)
                        .attached().in(), "let in the shell");
                assertEquals(Optional.of(ride.table()), scene.thing(RestaurantRide.SHELL).attached().on());
                assertEquals(Optional.of(ride.shuttle()), scene.thing(ride.table().thing()).attached().on());
                assertTrue(scene.roots().contains(ride.shuttle().thing()) && !scene.roots().contains(TENANCY
                        .thing()), "only the shuttle stands in the world itself");
            }
            scene = machinery.ticked(scene, TICK);
        }
        final Spot gone = scene.frame(TENANCY).at().minus(ride.scene().frame(TENANCY).at());
        assertTrue(gone.length() > 1_000, "and all the while it has gone some way: " + gone);
    }

    @Test
    void theRestaurantIsDrawnWhereTheSceneHasItAsItIsMovedAndTurned() {
        Scene scene = ride.scene();
        final Machinery machinery = new Machinery(ride.movers());
        final List<Spot> corners = List.of(new Spot(-675, 0, -600), new Spot(675, 780, 600), new Spot(0, 420, 164));
        for (int tick = 0; tick <= 120 * 16; tick++) {
            if (tick % (120 * 4) == 0) {
                final Mat4 drawn = ride.drawn(scene, TENANCY);
                final Frame frame = scene.frame(TENANCY);
                for (final Spot corner : corners) {
                    assertEquals(0, drawn(drawn, corner).minus(frame.outward(corner)).length(), 1e-6,
                            "at " + tick / 120 + " s, " + corner);
                }
            }
            scene = machinery.ticked(scene, TICK);
        }
        final Spot ahead = scene.frame(TENANCY).outward(new Spot(0, 0, 100)).minus(scene.frame(TENANCY).at());
        assertTrue(Math.abs(ahead.across()) > 5, "it has turned: " + ahead);
    }

    private Spot drawn(final Mat4 matrix, final Spot own) {
        return new Spot(matrix.at(0, 0) * own.across() + matrix.at(0, 1) * own.up() + matrix.at(0, 2) * own.along()
                + matrix.at(0, 3), matrix.at(1, 0) * own.across() + matrix.at(1, 1) * own.up() + matrix.at(1, 2)
                * own.along() + matrix.at(1, 3), matrix.at(2, 0) * own.across() + matrix.at(2, 1) * own.up()
                + matrix.at(2, 2) * own.along() + matrix.at(2, 3));
    }

    @Test
    void eitherFigureWalksInAtTheFrontAndUpTheStairOntoTheUpperFloorWhileTheTableTurns() {
        for (int figure = 0; figure < 2; figure++) {
            walkedUp(rode(figure, BEFORE, figure == 0 ? UP : DOG));
        }
    }

    private void walkedUp(final List<Scene> each) {
        final List<Spot> went = each.stream().map(this::within).toList();
        assertTrue(went.getFirst().along() < -592 && went.getFirst().up() < 10, "it began before the front: "
                + went.getFirst());
        final Scene last = each.getLast();
        final Spot is = within(last);
        assertEquals(420, is.up(), 3, "on the upper floor: " + went);
        assertTrue(is.along() > 164, "past the head of the stair: " + is);
        assertTrue(last.thing("the figure").attached().parent().orElseThrow().thing().equals(RestaurantRide.TENANCY),
                "standing on the restaurant's own floor: " + last.thing("the figure").attached());
        final Spot turned = last.frame(TENANCY).outward(new Spot(0, 0, 100)).minus(last.frame(TENANCY).at());
        assertTrue(Math.abs(turned.across()) > 5, "while the table turned: " + turned);
    }

    @Test
    void aFigureUpstairsIsCarriedAndStaysOnTheUpperFloorWhileTheShuttleGoes() {
        final List<Scene> each = rode(0, BEFORE, UP + ";:14");
        final Scene up = each.get(7);
        final Scene last = each.getLast();
        final Spot was = within(up);
        final Spot is = within(last);
        assertEquals(420, was.up(), 3, "upstairs: " + was);
        assertTrue(is.minus(was).length() < 3, "where it stood, in the restaurant's frame: " + was + " and " + is);
        final Spot carried = last.frame(FIGURE).at().minus(up.frame(FIGURE).at());
        assertTrue(carried.length() > 1_500, "carried far over the ground: " + carried);
    }
}
