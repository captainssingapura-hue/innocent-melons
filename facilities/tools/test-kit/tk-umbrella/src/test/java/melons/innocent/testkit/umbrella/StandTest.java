package melons.innocent.testkit.umbrella;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The bench with no window. Every subject holds to the laws of an umbrella object, the one that is mathematics among
 * them; and whatever is stood there may be turned and moved, have things put on it and taken away, and be asked what is
 * attached to what, by the very same means.
 */
class StandTest {

    @Test
    void everySubjectHoldsToTheLaws() {
        new Subjects().all().forEach(subject -> assertEquals(List.of(),
                new Laws(subject.umbrella(), 400).problems(), subject.name()));
    }

    @Test
    void whatIsPutOnAnyOfThemGoesWithItAndIsTakenAway() {
        for (final Subject subject : new Subjects().all()) {
            final Stand stand = new Stand(subject);
            final int before = stand.scene().things().size();
            final Spot by = stand.scene().place(new Path(subject.put().getLast().name())).middle()
                    .plus(new Spot(0, 70, 0));
            final String crate = stand.put(by).orElseThrow();
            assertEquals(subject.name(), root(stand, crate), "it is put on the subject or on what is on that");
            final Frame its = stand.scene().thing(crate).attached().stands();
            stand.standing(new Frame(new Spot(700, 200, -300), 130));
            assertEquals(its, stand.scene().thing(crate).attached().stands());
            final Spot moved = new Frame(new Spot(700, 200, -300), 130).outward(by);
            assertEquals(0, stand.scene().frame(new Path(crate)).at().minus(moved).length(), 1e-6);
            assertEquals(Optional.of(crate), stand.taken(new Place(moved)));
            assertEquals(before, stand.scene().things().size());
            stand.stood(subject);
            assertEquals(before, stand.scene().things().size());
        }
    }

    private String root(final Stand stand, final String name) {
        return stand.scene().thing(name).attached().parent().map(path -> root(stand, path.thing())).orElse(name);
    }

    @Test
    void theRoomsSayWhatIsInThem() {
        final Stand stand = new Stand(new Subjects().all().get(1));
        assertEquals(List.of("the ground", "the rooms",
                "    the table, on its left room / floor   (in the rooms / left room)",
                "        the cup, on its top   (in the rooms / left room)"), stand.tree());
        assertEquals(List.of(new Path("the rooms", "left room"), new Path("the rooms", "right room")),
                stand.spaces());
        // in the doorway's middle the walls are half its width off, and beside it one is within the wall
        assertEquals(List.of(), stand.asked(new Spot(0, 100, 0), 49));
        assertEquals(List.of(new Path("the rooms", "wall between, by the back"),
                        new Path("the rooms", "wall between, by the front")),
                stand.asked(new Spot(0, 100, 0), 51).stream().map(Stand.Asked::path).sorted().toList());
        final Stand.Asked wall = stand.asked(new Spot(2, 100, 90), 0).getFirst();
        assertEquals(new Path("the rooms", "wall between, by the back"), wall.path());
        assertEquals(-3, wall.off().far(), 1e-9);
        assertEquals(0, wall.near().minus(new Spot(5, 100, 90)).length(), 1e-9);
    }

    /** Turned and raised, the ramp answers as it did, turned and raised; and the ball on it is asked as a ball. */
    @Test
    void theRampAnswersAsOneSmoothSolid() {
        final Stand stand = new Stand(new Subjects().all().get(2));
        final Spot spot = new Spot(0, 700, 705);
        final Stand.Asked still = stand.asked(spot, 2_000).getFirst();
        final Frame frame = new Frame(new Spot(300, 150, -80), 77);
        stand.standing(frame);
        final Stand.Asked turned = stand.asked(frame.outward(spot), 2_000).getFirst();
        assertEquals(still.path(), turned.path());
        assertEquals(still.off().far(), turned.off().far(), 1e-6);
        assertEquals(0, frame.outward(still.near()).minus(turned.near()).length(), 1e-4);
        final Place ball = stand.scene().place(new Path("the ball"));
        assertEquals(new Path("the ball"), stand.asked(ball.middle(), 0).getFirst().path());
        assertEquals(-25, stand.asked(ball.middle(), 0).getFirst().off().far(), 1e-9);
    }
}
