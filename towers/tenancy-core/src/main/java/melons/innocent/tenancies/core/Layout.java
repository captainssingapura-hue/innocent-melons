package melons.innocent.tenancies.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A room as a standard lays it out: how wide and deep it is, where its face and its back are, how high the floor or
 * ceiling over each of its levels is, and whether a box may stand there, clear of what is kept and within the room
 * less the partitions along its sides.
 */
record Layout(Room room, Kept kept, Levels levels) {

    double x0() {
        return room.box().least().across();
    }

    double x1() {
        return room.box().most().across();
    }

    double face() {
        return room.box().least().along();
    }

    double back() {
        return room.box().most().along();
    }

    double wide() {
        return x1() - x0();
    }

    double deep() {
        return back() - face();
    }

    /** How high the floor or ceiling over level {@code level} is underneath. */
    double over(final int level) {
        return level + 1 < levels.tops().size() ? levels.tops().get(level + 1) - Renovation.SLAB
                : room.box().most().up();
    }

    /** Whether {@code box} is in the room less its side partitions, clear of what is kept and of {@code others}. */
    boolean clear(final Bounds box, final List<Bounds> others) {
        final Cut cut = new Cut();
        final Bounds inner = new Bounds(new Spot(x0() + Sides.THICK, room.box().least().up(), face()),
                new Spot(x1() - Sides.THICK, room.box().most().up(), back()));
        return cut.within(box, inner) && kept.all().stream().noneMatch(one -> cut.into(box, one))
                && others.stream().noneMatch(one -> cut.into(box, one));
    }

    /** {@code box} with what is kept taken out of it, in pieces. */
    List<Bounds> without(final Bounds box) {
        return new Cut().without(box, kept.all());
    }

    /** {@code box} grown so far every way across and along. */
    Bounds grown(final Bounds box, final double by) {
        return new Bounds(new Spot(box.least().across() - by, box.least().up(), box.least().along() - by),
                new Spot(box.most().across() + by, box.most().up(), box.most().along() + by));
    }

    /** A box so far each way. */
    Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0, final double z1) {
        return new Bounds(new Spot(x0, y0, z0), new Spot(x1, y1, z1));
    }

    /** Problems for a room narrower than {@code least}, said of {@code what}. */
    List<String> narrow(final String what, final double least) {
        final List<String> problems = new ArrayList<>();
        if (wide() < least) {
            problems.add(String.format("%s wants a room %.1f m wide at the least, and this one is %.1f m", what,
                    least / 100, wide() / 100));
        }
        return problems;
    }
}
