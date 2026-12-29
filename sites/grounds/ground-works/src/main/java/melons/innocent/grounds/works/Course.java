package melons.innocent.grounds.works;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.OptionalDouble;

/**
 * A course marked on a map to be gone round: gates across its way, to be gone through one after another. It begins and
 * ends at the first; the others are there so that nobody comes back to that by a shorter way.
 *
 * @param name  what it is called
 * @param gates its gates, one at least
 */
public record Course(String name, List<Gate> gates) {

    public Course {
        gates = List.copyOf(gates);
        if (gates.isEmpty()) {
            throw new IllegalArgumentException("a course begins somewhere: " + name);
        }
    }

    /**
     * A line across the way, in the land's frame, in centimetres, however high whoever goes through it is.
     *
     * @param left  its end on the left of whoever goes through it as the course goes
     * @param right and its end on the right
     */
    public record Gate(Spot left, Spot right) {

        /**
         * How much of the way straight from one spot to another is gone where that goes through it, as the course goes;
         * nothing, where it does not, or goes back through it.
         */
        public OptionalDouble crossed(final Spot from, final Spot to) {
            final double before = ahead(from);
            final double after = ahead(to);
            if (before >= 0 || after < 0) {
                return OptionalDouble.empty();
            }
            final double share = before / (before - after);
            final Spot over = right.minus(left);
            final Spot at = from.plus(to.minus(from).times(share)).minus(left);
            final double beside = at.across() * over.across() + at.along() * over.along();
            return beside >= 0 && beside <= over.across() * over.across() + over.along() * over.along()
                    ? OptionalDouble.of(share) : OptionalDouble.empty();
        }

        /** On which side of its line a spot is: beyond it more than nothing, before it less. */
        private double ahead(final Spot spot) {
            final Spot over = right.minus(left);
            final Spot at = spot.minus(left);
            return at.along() * over.across() - at.across() * over.along();
        }
    }
}
