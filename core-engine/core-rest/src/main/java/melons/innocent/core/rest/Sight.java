package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.sheet.Lift;

/**
 * What stands between two spots of a world, for whoever looks from one to the other: a camera, kept this side of
 * what would hide the figure it follows; and whatever else asks whether one spot can be seen from another. It is
 * worked out from the world's things as they stand, at rest and in motion alike, each as the shape it is: a box
 * and a slab by their faces, a round thing by its roundness, a shell by its sheet and how thick it is. The ground
 * is never looked for.
 *
 * @param state the world's things, as they stand
 */
public record Sight(State state) {

    /** How long a step along the way to a shell is at most, in centimetres; and how many steps at most. */
    private static final double STEP = 5;
    private static final int MOST = 600;

    /**
     * How much of the straight way from {@code from} to {@code to} is clear, of one: all of it, where nothing
     * stands between; none, where {@code from} is itself inside something.
     */
    public double clear(final Spot from, final Spot to) {
        double clear = 1;
        for (final Rigid rigid : state.things().values()) {
            final Placed placed = state.placed(rigid.name()).orElseThrow();
            clear = Math.min(clear, switch (rigid.shape()) {
                case Box box -> boxed(box, placed, from, to);
                case Slab slab -> boxed(slab.box(), placed, from, to);
                case Ellipsoid round -> rounded(round, placed, from, to);
                case Shell shell -> shelled(shell, placed, from, to);
            });
        }
        return clear;
    }

    /** How far along the way a box placed so is first met: the whole way, where it is not met. */
    private double boxed(final Box box, final Placed placed, final Spot from, final Spot to) {
        final Spot at = placed.within(from);
        final Spot way = placed.lying(to.minus(from));
        final double[] starts = {at.across(), at.up(), at.along()};
        final double[] goes = {way.across(), way.up(), way.along()};
        final double[] halves = {box.half().across(), box.half().up(), box.half().along()};
        double enters = 0;
        double leaves = 1;
        for (int axis = 0; axis < 3; axis++) {
            if (Math.abs(goes[axis]) < 1e-12) {
                if (Math.abs(starts[axis]) > halves[axis]) {
                    return 1;
                }
                continue;
            }
            final double one = (-halves[axis] - starts[axis]) / goes[axis];
            final double other = (halves[axis] - starts[axis]) / goes[axis];
            enters = Math.max(enters, Math.min(one, other));
            leaves = Math.min(leaves, Math.max(one, other));
        }
        return enters <= leaves ? enters : 1;
    }

    /** How far along the way a round thing placed so is first met: the whole way, where it is not met. */
    private double rounded(final Ellipsoid round, final Placed placed, final Spot from, final Spot to) {
        // in the round thing's own frame, measured in its own half-widths, it is a ball one across
        final Spot at = shrunk(round, placed.within(from));
        final Spot way = shrunk(round, placed.lying(to.minus(from)));
        final double outside = at.dot(at) - 1;
        if (outside <= 0) {
            return 0;
        }
        final double along = way.dot(way);
        final double toward = at.dot(way);
        final double seen = toward * toward - along * outside;
        if (along < 1e-12 || seen < 0) {
            return 1;
        }
        final double met = (-toward - Math.sqrt(seen)) / along;
        return met >= 0 && met <= 1 ? met : 1;
    }

    /**
     * How far along the way a shell placed so is first met: the whole way, where it is not met. The way is gone
     * along in short steps, none longer than half the shell is thick, and at each the shell is asked whether the
     * spot is within it: at or under its top, and no deeper under than it is thick.
     */
    private double shelled(final Shell shell, final Placed placed, final Spot from, final Spot to) {
        final Spot at = placed.within(from);
        final Spot way = placed.lying(to.minus(from));
        final int steps = (int) Math.min(MOST, Math.ceil(way.length() / Math.min(STEP, shell.thick() / 2)) + 1);
        for (int step = 0; step <= steps; step++) {
            final Spot spot = at.plus(way.times((double) step / steps));
            for (final Lift lift : shell.sheet().over(spot.across(), spot.along())) {
                if (spot.up() <= lift.high() && spot.up() >= lift.high() - shell.thick()) {
                    return (double) Math.max(0, step - 1) / steps;
                }
            }
        }
        return 1;
    }

    /** A spot or a way in a round thing's own frame, measured in its half-widths. */
    private Spot shrunk(final Ellipsoid round, final Spot in) {
        return new Spot(in.across() / (round.across() / 2), in.up() / (round.up() / 2),
                in.along() / (round.along() / 2));
    }
}
