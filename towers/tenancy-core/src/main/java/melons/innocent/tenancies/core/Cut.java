package melons.innocent.tenancies.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * Boxes as renovation cuts them: a box with the room of others taken out of it, as the fewest boxes that are the
 * rest; and whether two boxes truly run into each other, more than a hair, where only touching is not counting.
 */
public record Cut() {

    /** How far two boxes must run into each other before it counts, in centimetres. */
    private static final double HAIR = 0.01;

    /** Whether {@code one} and {@code other} run into each other more than a hair every way. */
    public boolean into(final Bounds one, final Bounds other) {
        return Math.min(one.most().across(), other.most().across()) - Math.max(one.least().across(),
                other.least().across()) > HAIR
                && Math.min(one.most().up(), other.most().up()) - Math.max(one.least().up(), other.least().up()) > HAIR
                && Math.min(one.most().along(), other.most().along()) - Math.max(one.least().along(),
                other.least().along()) > HAIR;
    }

    /** Whether {@code inner} lies within {@code outer}, to a hair. */
    public boolean within(final Bounds inner, final Bounds outer) {
        return inner.least().across() >= outer.least().across() - HAIR
                && inner.least().up() >= outer.least().up() - HAIR
                && inner.least().along() >= outer.least().along() - HAIR
                && inner.most().across() <= outer.most().across() + HAIR
                && inner.most().up() <= outer.most().up() + HAIR
                && inner.most().along() <= outer.most().along() + HAIR;
    }

    /** What is left of {@code box} once each of {@code holes} is taken out of it. */
    public List<Bounds> without(final Bounds box, final List<Bounds> holes) {
        List<Bounds> left = List.of(box);
        for (final Bounds hole : holes) {
            final List<Bounds> next = new ArrayList<>();
            for (final Bounds piece : left) {
                next.addAll(into(piece, hole) ? without(piece, hole) : List.of(piece));
            }
            left = next;
        }
        return left;
    }

    /** What is left of {@code piece} once {@code hole}, which runs into it, is taken out: under, over, then beside. */
    private List<Bounds> without(final Bounds piece, final Bounds hole) {
        final Spot low = piece.least();
        final Spot high = piece.most();
        final double x0 = Math.max(low.across(), hole.least().across());
        final double x1 = Math.min(high.across(), hole.most().across());
        final double y0 = Math.max(low.up(), hole.least().up());
        final double y1 = Math.min(high.up(), hole.most().up());
        final double z0 = Math.max(low.along(), hole.least().along());
        final double z1 = Math.min(high.along(), hole.most().along());
        final List<Bounds> left = new ArrayList<>();
        kept(left, low.across(), high.across(), low.up(), y0, low.along(), high.along());
        kept(left, low.across(), high.across(), y1, high.up(), low.along(), high.along());
        kept(left, low.across(), x0, y0, y1, low.along(), high.along());
        kept(left, x1, high.across(), y0, y1, low.along(), high.along());
        kept(left, x0, x1, y0, y1, low.along(), z0);
        kept(left, x0, x1, y0, y1, z1, high.along());
        return left;
    }

    /** The box so far each way, where it is more than a hair every way. */
    private void kept(final List<Bounds> left, final double x0, final double x1, final double y0, final double y1,
                      final double z0, final double z1) {
        if (x1 - x0 > HAIR && y1 - y0 > HAIR && z1 - z0 > HAIR) {
            left.add(new Bounds(new Spot(x0, y0, z0), new Spot(x1, y1, z1)));
        }
    }
}
