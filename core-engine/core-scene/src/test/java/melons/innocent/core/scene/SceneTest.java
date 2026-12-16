package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.SubWorlds;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A table with a cup on it, in one of two rooms that stand side by side in a house turned by 30 degrees on a piece of
 * ground. What is on a thing goes with it and is not itself changed; a thing given another parent is where it was; what
 * a thing that is gone held goes to what that was attached to; and one who stands in the doorway between the rooms is
 * not in the one and the other by turns.
 */
class SceneTest {

    private static final double NEAR = 1e-9;

    private final Path house = new Path("the house");
    private final Path left = house.down("left room");
    private final Path right = house.down("right room");
    private final Path table = new Path("the table");
    private final Path cup = new Path("the cup");
    private Scene scene;

    private Bounds box(final double wide, final double high, final double deep) {
        return new Bounds(new Spot(-wide / 2, 0, -deep / 2), new Spot(wide / 2, high, deep / 2));
    }

    @BeforeEach
    void stood() {
        final Umbrella room = new Plain(box(400, 260, 400), new SubWorlds.GenericBuilding());
        final Umbrella rooms = new Made(Map.of("left room", new Umbrella.Fitted(new Frame(new Spot(-200, 0, 0)), room),
                "right room", new Umbrella.Fitted(new Frame(new Spot(200, 0, 0)), room)));
        scene = new Scene().changes()
                .rooted("the ground", new Plain(box(10_000, 5_000, 10_000), new SubWorlds.GenericOpenGround()),
                        new Frame())
                .rooted("the house", rooms, new Frame(new Spot(1_000, 0, 500), 30))
                .set("the table", new Plain(box(120, 75, 80)), left, new Frame(new Spot(50, 0, 60), 10))
                .set("the cup", new Plain(box(8, 10, 8)), table, new Frame(new Spot(40, 75, 0)))
                .scene();
    }

    private void same(final Spot told, final Spot wanted) {
        assertEquals(0, told.minus(wanted).length(), 1e-9, told + " and not " + wanted);
    }

    private Spot where(final Scene scene, final Path path) {
        return scene.frame(path).at();
    }

    @Test
    void theCupIsWhereEveryFrameAboveItPutsIt() {
        final Frame all = new Frame(new Spot(1_000, 0, 500), 30).with(new Frame(new Spot(-200, 0, 0)))
                .with(new Frame(new Spot(50, 0, 60), 10)).with(new Frame(new Spot(40, 75, 0)));
        same(where(scene, cup), all.at());
        assertEquals(List.of("the ground", "the house"), List.copyOf(scene.roots()));
        assertEquals(Optional.of(left), scene.thing("the cup").attached().in());
    }

    @Test
    void whatATableCarriesGoesWithItAndIsNotChanged() {
        final Scene since = scene.changes().moved("the table", new Frame(new Spot(-50, 0, 60), 100)).scene();
        assertEquals(scene.thing("the cup"), since.thing("the cup"));
        assertEquals(40, where(since, cup).minus(where(since, table)).minus(new Spot(0, 75, 0)).length(), NEAR);
        assertTrue(where(since, cup).minus(where(scene, cup)).length() > 50);
        // and the scene it was changed from is as it was
        same(where(scene, table), scene.frame(left).outward(new Spot(50, 0, 60)));
    }

    @Test
    void theHouseMovedMovesNothingInIt() {
        final Scene since = scene.changes().moved("the house", new Frame(new Spot(-2_000, 300, 0), 75)).scene();
        assertEquals(scene.thing("the table"), since.thing("the table"));
        assertEquals(scene.thing("the cup"), since.thing("the cup"));
        same(scene.frame(house).inward(where(scene, cup)), since.frame(house).inward(where(since, cup)));
        assertTrue(since.since(scene).isEmpty());
    }

    @Test
    void givenAnotherParentAThingIsWhereItWasAndTurnedAsItWas() {
        final Frame before = scene.frame(cup);
        final Scene held = scene.changes().rooted("a hand", new Plain(box(10, 10, 10)),
                new Frame(new Spot(700, 120, 300), 210)).held("the cup", new Path("a hand")).scene();
        same(where(held, cup), before.at());
        final Spot ahead = new Spot(0, 0, 1);
        same(held.frame(cup).turned().turned(ahead), before.turned().turned(ahead));
        assertEquals(List.of(new Handed("the cup", Optional.of(table), Optional.of(new Path("a hand")))),
                held.since(scene));
        // the hand goes, and the cup with it; let go and off the table it is in the room
        final Scene gone = held.changes().moved("a hand", new Frame(new Spot(710, 150, 300), 210)).scene();
        assertEquals(Math.hypot(10, 30), where(gone, cup).minus(before.at()).length(), NEAR);
        final Scene free = gone.changes().let("the cup").off("the cup").scene();
        assertEquals(Optional.of(left), free.thing("the cup").attached().parent());
        same(where(free, cup), where(gone, cup));
    }

    @Test
    void theTableGoneTheCupIsOfTheRoomWhereItWas() {
        final Scene since = scene.changes().gone("the table").scene();
        assertFalse(since.things().containsKey("the table"));
        assertEquals(Optional.of(left), since.thing("the cup").attached().parent());
        same(where(since, cup), where(scene, cup));
        assertEquals(List.of("the cup"), since.attached(left));
    }

    @Test
    void theHouseGoneWhatWasInItIsOfTheGround() {
        final Scene since = scene.changes().gone("the house").scene();
        assertEquals(Optional.of(new Path("the ground")), since.thing("the table").attached().parent());
        assertEquals(Optional.of(table), since.thing("the cup").attached().parent());
        assertEquals(Optional.of(new Path("the ground")), since.thing("the cup").attached().in());
        same(where(since, cup), where(scene, cup));
    }

    @Test
    void oneInTheDoorwayIsNotInTheOneRoomAndTheOtherByTurns() {
        Scene now = scene.changes().set("someone", new Plain(box(60, 180, 60)), house, new Frame(new Spot(-100, 0, 0)))
                .scene();
        int changes = 0;
        // along to the line between the rooms, then to and fro over it, then on
        final double[] across = {-60, -30, -5, 5, -5, 5, -5, 5, 19, -19, 19, -5, 30, 5, -5, -15, 10, 60, 100};
        for (final double at : across) {
            final Optional<Path> before = now.thing("someone").attached().in();
            now = now.changes().moved("someone", new Frame(new Spot(at, 0, 0))).settled("someone").scene();
            changes += now.thing("someone").attached().in().equals(before) ? 0 : 1;
        }
        assertEquals(1, changes);
        assertEquals(Optional.of(right), now.thing("someone").attached().in());
    }

    @Test
    void theSpaceASpotIsInIsTheSmallestThatHoldsIt() {
        assertEquals(Optional.of(left), scene.space(scene.frame(left).outward(new Spot(0, 100, 0))));
        assertEquals(Optional.of(new Path("the ground")), scene.space(new Spot(-900, 100, 0)));
        assertEquals(Optional.empty(), scene.space(new Spot(0, 9_000, 0)));
    }

    @Test
    void nothingComesToBeBeneathItself() {
        assertThrows(IllegalArgumentException.class, () -> scene.changes().on("the table", cup));
        assertThrows(IllegalArgumentException.class, () -> scene.changes().on("the cup", cup));
        assertThrows(IllegalArgumentException.class, () -> scene.changes().held("the house", cup));
    }

    @Test
    void whatLeansOutOfTheHouseIsStillFoundByWayOfIt() {
        // in the left room, and reaching two metres out through its far wall
        final Scene since = scene.changes().set("a plank", new Plain(box(20, 5, 600)), left,
                new Frame(new Spot(0, 100, 100))).scene();
        final Place out = new Place(since.frame(left).outward(new Spot(0, 102, 390)));
        assertTrue(since.far(out, house) > 100);
        assertTrue(since.near(out, 0).contains(new Path("a plank")));
        assertFalse(since.changes().gone("a plank").scene().near(out, 0).contains(new Path("a plank")));
        assertEquals(scene.full(house), since.changes().gone("a plank").scene().full(house));
    }
}
