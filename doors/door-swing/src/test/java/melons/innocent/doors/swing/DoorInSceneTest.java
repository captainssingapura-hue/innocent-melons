package melons.innocent.doors.swing;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.interaction.Handled;
import melons.innocent.core.interaction.Hands;
import melons.innocent.core.mechanism.Swung;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.working.AtHand;
import melons.innocent.core.working.Working;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A swing door as an umbrella object, of each design, hung on each side and opening each way: it holds to the laws of
 * one however far open it is, its leaf is where the door's own drawing has it, and in a scene it is at hand, is opened
 * and shut by the operation model, and waits for whoever stands in its way.
 */
class DoorInSceneTest {

    private static final double TICK = 1.0 / 120;

    private final Working working = new Working(new Handled().bindings());
    private final Path path = new Path("the door");

    private SwingDoor<?> door(final Design design, final Hung hung, final Opens opens) {
        return new SwingDoor<>(design, new Size(86, 210, 4.4), new Swing(hung, opens));
    }

    private final List<Design> designs = List.of(new Design.Solid(new Wood.Varnished(), Fittings.STEEL, 2, 3),
            new Design.Frameless(Fittings.STEEL));

    private Scene stood(final SwingDoor<?> door) {
        return new Scene().changes().rooted("the door", new DoorInScene(door), new Frame()).scene();
    }

    @Test
    void howeverFarOpenItHoldsToTheLawsAndItsLeafIsWhereItIsDrawn() {
        for (final Design design : designs) {
            for (final Hung hung : Hung.values()) {
                for (final Opens opens : Opens.values()) {
                    final SwingDoor<?> door = door(design, hung, opens);
                    final DoorInScene shut = new DoorInScene(door);
                    for (double degrees = 0; degrees <= 95; degrees += 9.5) {
                        final var open = shut.as(new Ajar(new Swung(degrees, 0), true));
                        assertEquals(List.of(), new Laws(open, 6).problems(), door + " open " + degrees);
                        final Mat4 drawn = door.stood(new Vec3(0, 0, 0), 0).leaf(new Swung(degrees, 0));
                        final Vec3 edge = door.hanging().at(86, 100, 0);
                        final Spot told = open.part("leaf").stands().outward(new Spot(edge.x(), edge.y(), edge.z()));
                        assertEquals(drawn.at(0, 0) * edge.x() + drawn.at(0, 2) * edge.z() + drawn.at(0, 3),
                                told.across(), 1e-9);
                        assertEquals(drawn.at(2, 0) * edge.x() + drawn.at(2, 2) * edge.z() + drawn.at(2, 3),
                                told.along(), 1e-9);
                    }
                }
            }
        }
    }

    private Scene ticked(final Scene scene, final List<Bounds> bodies, final double seconds) {
        Scene now = scene;
        for (int tick = 0; tick < Math.round(seconds / TICK); tick++) {
            now = working.ticked(now, bodies, TICK);
        }
        return now;
    }

    private Swung swung(final Scene scene) {
        return scene.state(path).map(state -> ((Ajar) state).swung()).orElse(new Swung());
    }

    @Test
    void itIsOpenedAndShutByTheOperationModelAndShutItHasNoState() {
        final Scene shut = stood(door(designs.getFirst(), Hung.LEFT, Opens.AWAY));
        assertSame(shut, working.ticked(shut, List.of(), TICK), "nothing goes on in a scene of shut doors");
        final AtHand hand = working.atHand(shut, new Hands(new Spot(0, 105, -90), 0)).orElseThrow();
        assertEquals(path, hand.path());
        assertEquals(Action.OPEN, hand.offered().getFirst().action());
        assertEquals(Optional.empty(), working.atHand(shut, new Hands(new Spot(0, 105, -90), 180)), "behind one");
        assertEquals(Optional.empty(), working.atHand(shut, new Hands(new Spot(0, 105, -300), 0)), "too far off");
        final Scene open = ticked(working.worked(shut, path, Action.OPEN), List.of(), 2);
        assertEquals(new Swung(95, 0), swung(open));
        assertSame(open, working.ticked(open, List.of(), TICK), "nor where they stand open");
        assertEquals(path, working.atHand(open, new Hands(new Spot(0, 105, 110), 180)).orElseThrow().path(),
                "to one who has gone through and turns round");
        final Scene again = ticked(working.worked(open, path, Action.OPEN), List.of(), 2);
        assertTrue(again.stated().isEmpty(), "shut and still, it is as it was designed");
        assertSame(shut, working.worked(shut, path, Action.EAT));
    }

    @Test
    void itWaitsForWhoeverStandsInItsWayAndSwingsAwayFromThem() {
        final Scene shut = stood(door(designs.getFirst(), Hung.LEFT, Opens.AWAY));
        final Bounds body = new Bounds(new Spot(-32, 0, 38), new Spot(32, 188, 102));
        final Scene held = ticked(working.worked(shut, path, Action.OPEN), List.of(body), 3);
        final double degrees = swung(held).degrees();
        assertTrue(degrees > 5 && degrees < 60, "open as far as them: " + degrees);
        assertTrue(!held.standing(path.down("leaf")).meets(body));
        assertEquals(95, swung(ticked(held, List.of(), 2)).degrees(), 1e-9, "and on, once they are gone");
        assertTrue(ticked(working.worked(held, path, Action.OPEN), List.of(body), 2).stated().isEmpty(),
                "shut again, away from them");
    }

    @Test
    void itWaitsForACrateInItsWayAndGoesOnOnceThatIsGone() {
        final Scene with = stood(door(designs.getFirst(), Hung.LEFT, Opens.AWAY)).changes().rooted("the crate",
                new Plain(new Bounds(new Spot(-20, 0, -20), new Spot(20, 40, 20))), new Frame(new Spot(10, 0, 70), 30))
                .scene();
        final Scene held = ticked(working.worked(with, path, Action.OPEN), List.of(), 3);
        final double degrees = swung(held).degrees();
        assertTrue(degrees > 20 && degrees < 80, "open as far as the crate: " + degrees);
        assertTrue(!held.standing(path.down("leaf")).touches(held.standing(new Path("the crate"))));
        assertEquals(95, swung(ticked(held.changes().gone("the crate").scene(), List.of(), 2)).degrees(), 1e-9);
        assertTrue(ticked(working.worked(held, path, Action.OPEN), List.of(), 2).stated().isEmpty(), "or shut again");
    }

    @Test
    void nobodyReachesItThroughAWall() {
        final Scene shut = stood(door(designs.getFirst(), Hung.LEFT, Opens.AWAY));
        final Hands hands = new Hands(new Spot(0, 105, -90), 0);
        final Scene walled = shut.changes().rooted("the wall", new Plain(new Bounds(new Spot(-200, 0, -60),
                new Spot(200, 250, -40))), new Frame()).scene();
        assertTrue(working.atHand(shut, hands).isPresent() && working.atHand(walled, hands).isEmpty());
    }

    @Test
    void whatHangsOnItsLeafSwingsWithIt() {
        final Scene with = stood(door(designs.getFirst(), Hung.LEFT, Opens.AWAY)).changes().set("the wreath",
                new Plain(new Bounds(new Spot(0, 0, 0), 12)), path.down("leaf"), new Frame(new Spot(20, 150, -15)))
                .scene();
        final Scene open = ticked(working.worked(with, path, Action.OPEN), List.of(), 2);
        final Spot was = with.place(new Path("the wreath")).middle();
        final Spot is = open.place(new Path("the wreath")).middle();
        assertTrue(is.along() > 50 && is.minus(was).length() > 60, "from " + was + " to " + is);
    }
}
