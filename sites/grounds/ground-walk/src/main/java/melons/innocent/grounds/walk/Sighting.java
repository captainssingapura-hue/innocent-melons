package melons.innocent.grounds.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;

/**
 * Whether one spot over a land is in sight of another: whether a straight ray between the two clears the land all
 * the way, looked for every {@code apart} centimetres along it by asking the land its height there. What is beyond
 * the land's edge is in nobody's way.
 */
public record Sighting(Relief relief, double apart) {

    public Sighting(final Relief relief) {
        this(relief, 2 * relief.apart());
    }

    public boolean clear(final Spot from, final Spot to) {
        final double far = Math.hypot(to.across() - from.across(), to.along() - from.along());
        final int steps = Math.max(2, (int) Math.ceil(far / apart));
        for (int step = 1; step < steps; step++) {
            final double share = (double) step / steps;
            final double across = from.across() + (to.across() - from.across()) * share;
            final double along = from.along() + (to.along() - from.along()) * share;
            if (Math.abs(across) <= relief.side() / 2 && Math.abs(along) <= relief.deep() / 2 && relief.high(across,
                    along) > from.up() + (to.up() - from.up()) * share) {
                return false;
            }
        }
        return true;
    }
}
