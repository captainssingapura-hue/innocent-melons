package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * A solid box.
 *
 * @param box the box
 */
public record Boxed(Bounds box) implements Form {

    @Override
    public boolean bulges() {
        return true;
    }

    @Override
    public Off off(final Spot spot) {
        final Spot from = spot.minus(box.middle());
        final Spot half = box.most().minus(box.least()).times(0.5);
        final Spot past = new Spot(Math.abs(from.across()) - half.across(), Math.abs(from.up()) - half.up(),
                Math.abs(from.along()) - half.along());
        final Spot beyond = new Spot(Math.max(0, past.across()), Math.max(0, past.up()), Math.max(0, past.along()));
        final double outside = beyond.length();
        if (outside > 1e-9) {
            return new Off(outside, signed(beyond.times(1 / outside), from));
        }
        // within it, or on its surface: the nearest face is the one it is least deep under
        final double least = Math.max(past.across(), Math.max(past.up(), past.along()));
        final Spot way = least == past.up() ? new Spot(0, 1, 0)
                : least == past.across() ? new Spot(1, 0, 0) : new Spot(0, 0, 1);
        return new Off(least, signed(way, from));
    }

    /** {@code way}, toward the side of the middle that {@code from} is on. */
    private Spot signed(final Spot way, final Spot from) {
        return new Spot(from.across() < 0 ? -way.across() : way.across(), from.up() < 0 ? -way.up() : way.up(),
                from.along() < 0 ? -way.along() : way.along());
    }
}
