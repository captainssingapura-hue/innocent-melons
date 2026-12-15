package melons.innocent.core.subworld;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Index;
import melons.innocent.core.index.Mesh;
import melons.innocent.core.index.While;
import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;

/**
 * A thing's pieces, kept to be asked: put once into a small index of the thing's own, and then answering the two
 * questions everything else is worked out from. Whether a box is clear of every piece, which is what bars a thing
 * from going into it; and what the highest top of any piece is under a spot, at or under a height, which is what
 * there is to stand on. Both are answers of the same pieces, so what bars and what bears can never disagree.
 */
public final class Pieces {

    private final List<Bounds> parts;
    private final Index index;
    /** The box round all of them, if there are any: what is outside it meets none, told before the index is asked. */
    private final Optional<Bounds> round;

    /** {@code parts} in an index of {@code mesh}'s levels. */
    public Pieces(final List<Bounds> parts, final Mesh mesh) {
        this.parts = List.copyOf(parts);
        this.index = new Index(mesh);
        this.round = this.parts.stream().reduce((one, other) -> one.and(other));
        for (int part = 0; part < this.parts.size(); part++) {
            index.entered(String.valueOf(part), this.parts.get(part));
        }
    }

    /** {@code parts} in an index of a kilometre at the top and steps of ten down to ten centimetres. */
    public Pieces(final List<Bounds> parts) {
        this(parts, new Mesh(100_000, 4, 10));
    }

    private boolean outside(final Bounds box) {
        return round.isEmpty() || !round.get().overlaps(box);
    }

    /** The pieces that reach into {@code box}. */
    public List<Bounds> in(final Bounds box) {
        if (outside(box)) {
            return List.of();
        }
        return index.within(box, new While(true)).stream().map(part -> parts.get(Integer.parseInt(part))).toList();
    }

    /** Whether {@code box} is clear of every piece. */
    public boolean clear(final Bounds box) {
        return outside(box) || index.within(box, new While(true)).isEmpty();
    }

    /**
     * The highest top of any piece under the spot so far across and along, no higher than {@code from} and no more
     * than {@code reach} under it; nothing, where no piece's top is there.
     */
    public Optional<Double> top(final double across, final double along, final double from, final double reach) {
        if (reach < 0) {
            return Optional.empty();
        }
        final Bounds column = new Bounds(new Spot(across, from - reach, along), new Spot(across, from, along));
        if (outside(column)) {
            return Optional.empty();
        }
        double top = Double.NEGATIVE_INFINITY;
        for (final String part : index.within(column, new While(true))) {
            final double high = parts.get(Integer.parseInt(part)).most().up();
            if (high <= from && high >= from - reach) {
                top = Math.max(top, high);
            }
        }
        return top == Double.NEGATIVE_INFINITY ? Optional.empty() : Optional.of(top);
    }
}
