package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * A piece of ground said piecewise: the box it is, and the pieces that say what is in it, each one thing throughout, no
 * two overlapping; whatever of the box no piece takes holds nothing. It keeps no grid: whoever asks says a cell, of
 * whatever size serves, and is told what that cell holds.
 */
public record Pieces(Bounds box, List<Piece> all) implements Scalar {

    /** How far two pieces may run into each other and still be taken as only touching, in centimetres. */
    private static final double TOUCH = 1e-6;

    public Pieces {
        all = List.copyOf(all);
    }

    /** What is at {@code spot}. */
    public Ground at(final Spot spot) {
        return all.stream().filter(piece -> within(piece.shape(), spot) && piece.top().stream().allMatch(
                top -> spot.up() < top.high(spot.across(), spot.along()))).map(Piece::of).findFirst()
                .orElse(Ground.NOTHING);
    }

    /** What {@code cell} holds. */
    public Held held(final Bounds cell) {
        final Set<Ground> held = EnumSet.noneOf(Ground.class);
        double filled = 0;
        for (final Piece piece : all) {
            final double shared = shared(piece.shape(), cell);
            if (shared > 0 && piece.top().isEmpty()) {
                held.add(piece.of());
                filled += shared;
            } else if (shared > 0) {
                // under a surface: all of what is shared, none of it, or a part, by where the surface is over the cell
                final Bounds reach = piece.top().getFirst().reach(cell);
                final double foot = Math.max(cell.least().up(), piece.shape().least().up());
                final double head = Math.min(cell.most().up(), piece.shape().most().up());
                if (reach.most().up() > foot + TOUCH) {
                    held.add(piece.of());
                    filled += reach.least().up() >= head ? shared : 0;
                }
            }
        }
        if (filled < volume(cell) * (1 - TOUCH)) {
            held.add(Ground.NOTHING);
        }
        return new Held(held);
    }

    /**
     * The cell of {@code size} that {@code spot} is in, of the grid of that size counted from the box's least corner.
     */
    public Bounds cell(final double size, final Spot spot) {
        final Spot from = spot.minus(box.least());
        final Spot least = box.least().plus(new Spot(Math.floor(from.across() / size) * size,
                Math.floor(from.up() / size) * size, Math.floor(from.along() / size) * size));
        return new Bounds(least, least.plus(new Spot(size, size, size)));
    }

    private boolean within(final Bounds shape, final Spot spot) {
        return shape.least().across() <= spot.across() && spot.across() < shape.most().across()
                && shape.least().up() <= spot.up() && spot.up() < shape.most().up()
                && shape.least().along() <= spot.along() && spot.along() < shape.most().along();
    }

    /** How much room two boxes share. */
    private double shared(final Bounds one, final Bounds other) {
        final double across = Math.min(one.most().across(), other.most().across())
                - Math.max(one.least().across(), other.least().across());
        final double up = Math.min(one.most().up(), other.most().up()) - Math.max(one.least().up(), other.least().up());
        final double along = Math.min(one.most().along(), other.most().along())
                - Math.max(one.least().along(), other.least().along());
        return across > TOUCH && up > TOUCH && along > TOUCH ? across * up * along : 0;
    }

    private double volume(final Bounds box) {
        final Spot size = box.most().minus(box.least());
        return size.across() * size.up() * size.along();
    }
}
