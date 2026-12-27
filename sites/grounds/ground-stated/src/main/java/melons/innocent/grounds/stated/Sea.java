package melons.innocent.grounds.stated;

import java.util.PriorityQueue;
import java.util.function.DoubleBinaryOperator;

/**
 * Where a sea standing at any height would reach on a land: it comes in from the land's edge and covers whatever it can
 * get to, so a hollow lower than it with higher ground all round stays dry. For each of many points of the land it is
 * worked out once how high the sea must stand to reach it, which is as high as the highest ground on the lowest way
 * there; after that any height of the sea is only compared with it. All in centimetres, as the land's heights are.
 */
public final class Sea {

    private static final int WAYS = 9;
    /** So many low bits of a waiting point's key are which point it is, those over them how high the sea reaches it. */
    private static final int WHICH = 24;

    private final int columns;
    private final int rows;
    private final double apart;
    private final double wide;
    private final double deep;
    private final float[] high;
    private final float[] reached;

    /** Of a land so {@code wide} and {@code deep} round its middle, looked at each {@code apart}. */
    public Sea(final DoubleBinaryOperator land, final double wide, final double deep, final double apart) {
        this.columns = (int) Math.round(wide / apart) + 1;
        this.rows = (int) Math.round(deep / apart) + 1;
        if ((long) columns * rows >= 1L << WHICH) {
            throw new IllegalArgumentException("too many points to look for the sea at: " + columns + " by " + rows);
        }
        this.apart = apart;
        this.wide = wide;
        this.deep = deep;
        this.high = new float[columns * rows];
        for (int at = 0; at < high.length; at++) {
            high[at] = (float) land.applyAsDouble(across(at % columns), along(at / columns));
        }
        this.reached = new float[high.length];
        come();
    }

    /** The sea let come in from the edge, over the lowest ground first. */
    private void come() {
        final boolean[] met = new boolean[high.length];
        final PriorityQueue<Long> next = new PriorityQueue<>();
        for (int at = 0; at < high.length; at++) {
            final int column = at % columns;
            final int row = at / columns;
            if (column == 0 || row == 0 || column == columns - 1 || row == rows - 1) {
                met[at] = true;
                reached[at] = high[at];
                next.add(key(at));
            }
        }
        while (!next.isEmpty()) {
            final int from = (int) (next.poll() & (1L << WHICH) - 1);
            for (int way = 0; way < WAYS; way++) {
                final int column = from % columns + way % 3 - 1;
                final int row = from / columns + way / 3 - 1;
                final int to = row * columns + column;
                if (column >= 0 && row >= 0 && column < columns && row < rows && !met[to]) {
                    met[to] = true;
                    reached[to] = Math.max(reached[from], high[to]);
                    next.add(key(to));
                }
            }
        }
    }

    /** What a point waits by: how high the sea reaches it, to the centimetre, and which it is. */
    private long key(final int at) {
        return ((long) Math.floor(reached[at]) << WHICH) + at;
    }

    int columns() {
        return columns;
    }

    int rows() {
        return rows;
    }

    double across(final int column) {
        return column * apart - wide / 2;
    }

    double along(final int row) {
        return row * apart - deep / 2;
    }

    /** Whether a sea standing at {@code level} reaches a point. */
    boolean covers(final int column, final int row, final double level) {
        return reached[row * columns + column] < level;
    }

    /** How deep it stands over a point it reaches: less than nothing, where that is ground over it. */
    double depth(final int column, final int row, final double level) {
        return level - high[row * columns + column];
    }

    /**
     * Whether a sea standing at {@code level} covers ground so {@code high} at a spot: it is lower, and one of the
     * points round it is reached.
     */
    public boolean covers(final double across, final double along, final double ground, final double level) {
        if (ground >= level) {
            return false;
        }
        final int column = (int) Math.clamp(Math.floor((across + wide / 2) / apart), 0, columns - 2);
        final int row = (int) Math.clamp(Math.floor((along + deep / 2) / apart), 0, rows - 2);
        return covers(column, row, level) || covers(column + 1, row, level) || covers(column, row + 1, level) || covers(
                column + 1, row + 1, level);
    }
}
