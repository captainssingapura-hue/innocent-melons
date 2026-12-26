package melons.innocent.grounds.roofs;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.List;

/**
 * The installing of a fixture into a place that is offered for one: the fixture is a box of a size, in its own frame;
 * the place is a clear room on something, in that thing's frame, whose floor the fixture is to stand on. Whether the
 * box fits the room is known from the two alone, before anything is set down; fitting, the fixture is attached there in
 * the scene and what it stands on knows no more of it.
 *
 * @param name    what the fixture is called in the scene
 * @param fixture it, as an umbrella object
 * @param box     the box it is, with whatever holds it, in its own frame
 * @param on      what offers the place
 * @param room    the clear room offered, in the frame of what offers it
 */
public record Install(String name, Umbrella fixture, Bounds box, Path on, Bounds room) {

    /**
     * Where the fixture's own frame comes to lie in the frame of what holds it, so that it stands on the room's
     * floor.
     */
    public Spot seat(final double across, final double along) {
        return new Spot(across, room.least().up() - box.least().up(), along);
    }

    /**
     * What is wrong with setting it down with its middle so far across and along the room's frame: nothing, if it
     * fits.
     */
    public List<String> problems(final double across, final double along) {
        final List<String> problems = new ArrayList<>();
        final Spot at = seat(across, along);
        final Bounds stands = new Bounds(box.least().plus(at), box.most().plus(at));
        final Spot needs = box.most().minus(box.least());
        final Spot has = room.most().minus(room.least());
        if (needs.across() > has.across() || needs.along() > has.along() || needs.up() > has.up()) {
            problems.add(String.format("%s is %.1f m by %.1f m and %.1f m high, and %s has room"
                    + " for %.1f m by %.1f m and %.1f m high", name, needs.across() / 100, needs.along() / 100,
                    needs.up() / 100, on,
                    has.across() / 100, has.along() / 100, has.up() / 100));
        } else if (stands.least().across() < room.least().across() || stands.most().across() > room.most().across()
                || stands.least().along() < room.least().along() || stands.most().along() > room.most().along()) {
            problems.add(String.format("%s would stand out of the room on %s, set down %.1f m across and %.1f m along",
                    name, on, across / 100, along / 100));
        }
        return problems;
    }

    /** {@code scene} with it installed there; refused, in words, where it does not fit. */
    public Scene into(final Scene scene, final double across, final double along) {
        final List<String> problems = problems(across, along);
        if (!problems.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", problems));
        }
        return scene.changes().set(name, fixture, on, new Frame(seat(across, along))).scene();
    }
}
