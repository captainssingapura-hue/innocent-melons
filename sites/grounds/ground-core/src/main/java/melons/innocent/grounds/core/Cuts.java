package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * All that is dug in a land, in the order it was dug, found by where it is: a road is thousands of cuts, and a spot is
 * in two or three of them at most. The land is taken in squares, and each knows what is over or under any of it, so
 * whoever asks about a spot is told of what is dug by it and of nothing else. It never changes.
 */
final class Cuts extends AbstractList<Dug> {

    /** How large a square is, in centimetres. */
    private static final double SQUARE = 5_000;
    /** How much further than its box a cut is taken to go: a turned pit's edge is a rounding out of its box. */
    private static final double OVER = 1;

    private final List<Dug> all;
    /** What is dug in each square where anything is, by the square's column and row. */
    private final Map<Long, List<Dug>> squares = new HashMap<>();

    Cuts(final List<Dug> all) {
        this.all = List.copyOf(all);
        for (final Dug cut : this.all) {
            final Bounds round = cut.round();
            final long lastColumn = square(round.most().across() + OVER);
            final long lastRow = square(round.most().along() + OVER);
            for (long column = square(round.least().across() - OVER); column <= lastColumn; column++) {
                for (long row = square(round.least().along() - OVER); row <= lastRow; row++) {
                    squares.computeIfAbsent(key(column, row), key -> new ArrayList<>()).add(cut);
                }
            }
        }
    }

    private long square(final double at) {
        return (long) Math.floor(at / SQUARE);
    }

    private long key(final long column, final long row) {
        return column << 32 ^ row & 0xffffffffL;
    }

    /** Every cut that may be over or under a spot, and few besides, in their order. */
    List<Dug> by(final double across, final double along) {
        return all.isEmpty() ? all : squares.getOrDefault(key(square(across), square(along)), List.of());
    }

    @Override
    public Dug get(final int index) {
        return all.get(index);
    }

    @Override
    public int size() {
        return all.size();
    }
}
