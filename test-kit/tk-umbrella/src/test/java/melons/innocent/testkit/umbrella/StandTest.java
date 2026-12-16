package melons.innocent.testkit.umbrella;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        // through the doorway nothing is met, and through the wall beside it the wall is
        final Place through = new Place(new Bounds(new Spot(-40, 5, -20), new Spot(40, 185, 20)));
        assertEquals(List.of(), stand.solid(through, 0));
        assertTrue(stand.solid(new Place(through.box(), new Frame(new Spot(0, 0, 60))), 0)
                .contains(new Path("the rooms", "wall between, by the back")));
    }
}
