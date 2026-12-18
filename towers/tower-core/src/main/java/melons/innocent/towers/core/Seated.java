package melons.innocent.towers.core;

import melons.innocent.core.index.Bounds;

import java.util.List;

/** Where a tower's panel lies in the tower: what a panel says in its own frame, said in the tower's. */
public record Seated(Skeleton skeleton, Where where) {

    /** Where it is seated, as a value that needs the skeleton no more. */
    public Seat seat() {
        final Side side = where.side();
        return new Seat(side, (side.across() ? skeleton.across() : skeleton.along()).get(where.bay()),
                skeleton.levels().get(where.storey()), side.across() ? skeleton.deep() : skeleton.wide());
    }

    /** {@code own}, a box in the panel's frame, in the tower's. */
    public Bounds out(final Bounds own) {
        final Side side = where.side();
        final double from = (side.across() ? skeleton.across() : skeleton.along()).get(where.bay());
        final double foot = skeleton.levels().get(where.storey());
        return side.box(skeleton, from + own.least().across(), from + own.most().across(), foot + own.least().up(),
                foot + own.most().up(), own.least().along(), own.most().along());
    }

    /** The opening it fills, in {@code envelope}. */
    public Cell cell(final Envelope envelope) {
        final List<Double> lines = where.side().across() ? skeleton.across() : skeleton.along();
        return new Cell(lines.get(where.bay() + 1) - lines.get(where.bay()), skeleton.levels().get(where.storey() + 1)
                - skeleton.levels().get(where.storey()), envelope);
    }
}
