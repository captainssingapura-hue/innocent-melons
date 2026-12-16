package melons.innocent.building.scenes;

import com.example.fxsuite.avatar.build.Solid;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.doors.swing.Design;
import melons.innocent.doors.swing.DoorInScene;
import melons.innocent.doors.swing.Hung;
import melons.innocent.doors.swing.Opens;
import melons.innocent.doors.swing.Size;
import melons.innocent.doors.swing.Swing;
import melons.innocent.doors.swing.SwingDoor;

import java.util.Optional;
import java.util.function.Function;

/**
 * A swing door of one design hung in each doorway of a building: as wide and as high as the board the building fills
 * the doorway with, in the middle of the wall, opening away from its front.
 *
 * @param design how the doors are designed
 * @param middle the middle of the building
 * @param out    whether the doors' fronts are away from that, as a house's is toward its street, or toward it, as those
 *               of flats round a lobby are
 */
public record HungDoors(Design design, Spot middle, boolean out) implements Function<Solid, Optional<Umbrella.Fitted>> {

    private static final double THICK = 4.4;
    /** A leaf of some size, by which how much a doorway is wider and higher than its leaf is found. */
    private static final double SOME = 100;

    private SwingDoor<?> door(final double wide, final double high) {
        return new SwingDoor<>(design, new Size(wide, high, THICK), new Swing(Hung.LEFT, Opens.AWAY));
    }

    @Override
    public Optional<Umbrella.Fitted> apply(final Solid board) {
        final Bounds round = board.corners().stream()
                .map(corner -> new Spot(corner.across(), corner.up(), corner.along()))
                .map(corner -> new Bounds(corner, corner)).reduce(Bounds::and).orElseThrow();
        final Spot span = round.most().minus(round.least());
        final boolean across = span.across() > span.along();
        final double wide = Math.max(span.across(), span.along()) - door(SOME, 2 * SOME).holeWide() + SOME;
        final double high = span.up() - door(SOME, 2 * SOME).holeHigh() + 2 * SOME;
        if (wide < 50 || wide > 200 || high < 150 || high > 400) {
            return Optional.empty();
        }
        final SwingDoor<?> door = door(wide, high);
        final Spot from = round.middle().minus(middle).times(out ? 1 : -1);
        // a door's front is toward what is behind its own frame, which is turned till that is where it is to be
        final double turned = across ? (from.along() > 0 ? 180 : 0) : from.across() > 0 ? -90 : 90;
        final Frame stands = new Frame(new Spot(round.middle().across(), round.least().up(), round.middle().along()),
                turned);
        return Optional.of(new Umbrella.Fitted(new Frame(stands.outward(new Spot(0, 0, door.set())),
                stands.turned()), new DoorInScene(door)));
    }
}
