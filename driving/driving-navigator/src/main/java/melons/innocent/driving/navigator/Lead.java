package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Optional;

/**
 * The line a route takes over the ground, in the lanes it is to be driven in and through its junctions, from where it
 * sets out to where it ends; and the turns on it. In centimetres.
 *
 * @param steps the places the line goes through, in order, near each other
 * @param turns where a driver is to turn off from going on as they were, in order
 */
public record Lead(List<Step> steps, List<Turn> turns) implements Scalar {

    /** How far off the line, to its side and over or under it, something is still on it. */
    private static final double ASIDE = 1_500;
    private static final double OVER = 300;
    /** How far back along the line something on it may be found to have gone. */
    private static final double BACK = 3_000;

    /**
     * A place the line goes through.
     *
     * @param along how far along it
     * @param x     how far east
     * @param z     how far north
     * @param up    how high the road is there
     */
    public record Step(double along, double x, double z, double up) implements Scalar {
    }

    /**
     * Where a driver is to turn, and where what says so stands: ahead of them as they come to it.
     *
     * @param along   how far along the line the turn is
     * @param x       how far east what says so stands
     * @param z       how far north
     * @param up      how high the road is there
     * @param heading which way a driver who is to see it goes, in degrees as a road heads
     * @param right   whether they are to turn to the right; or to the left
     */
    public record Turn(double along, double x, double z, double up, double heading, boolean right) implements Scalar {
    }

    public Lead {
        steps = List.copyOf(steps);
        turns = List.copyOf(turns);
        if (steps.size() < 2) {
            throw new IllegalArgumentException("a line goes from one place to another: " + steps);
        }
    }

    /** How long the line is. */
    public double length() {
        return steps.getLast().along();
    }

    /** Where the line is {@code along} it: its ends, before it begins and past its end. */
    public Step at(final double along) {
        final int k = after(along);
        final Step one = steps.get(k - 1);
        final Step other = steps.get(k);
        final double far = other.along() - one.along();
        final double on = far > 0 ? Math.clamp((along - one.along()) / far, 0, 1) : 0;
        return new Step(one.along() + on * far, one.x() + on * (other.x() - one.x()), one.z() + on * (other.z()
                - one.z()), one.up() + on * (other.up() - one.up()));
    }

    /**
     * How far along the line something at {@code fix} is, that was {@code before} along it: on the first stretch of it,
     * from a little before that on, that it is near; nothing, if it is near none.
     */
    public Optional<Double> along(final Fix fix, final double before) {
        Optional<Double> found = Optional.empty();
        double nearest = ASIDE;
        for (int k = after(before - BACK); k < steps.size(); k++) {
            final Step one = steps.get(k - 1);
            final Step other = steps.get(k);
            final double dx = other.x() - one.x();
            final double dz = other.z() - one.z();
            final double far = dx * dx + dz * dz;
            final double on = far > 0 ? Math.clamp(((fix.x() - one.x()) * dx + (fix.z() - one.z()) * dz) / far, 0, 1)
                    : 0;
            final double off = Math.hypot(one.x() + on * dx - fix.x(), one.z() + on * dz - fix.z());
            final boolean level = Math.abs(one.up() + on * (other.up() - one.up()) - fix.up()) < OVER;
            if (level && off < nearest) {
                nearest = off;
                found = Optional.of(one.along() + on * (other.along() - one.along()));
            } else if (found.isPresent() && off > ASIDE) {
                // it has gone by: whatever of the line comes near again is driven later
                return found;
            }
        }
        return found;
    }

    /** The first turn still to come {@code along} the line, if there is one. */
    public Optional<Turn> next(final double along) {
        return turns.stream().filter(turn -> turn.along() > along).findFirst();
    }

    /** The first place past {@code along}, but never the first of all, nor past the last. */
    private int after(final double along) {
        int low = 1;
        int high = steps.size() - 1;
        while (low < high) {
            final int middle = (low + high) / 2;
            if (steps.get(middle).along() > along) {
                high = middle;
            } else {
                low = middle + 1;
            }
        }
        return low;
    }
}
