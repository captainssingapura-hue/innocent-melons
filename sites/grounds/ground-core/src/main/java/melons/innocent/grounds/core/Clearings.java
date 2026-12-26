package melons.innocent.grounds.core;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Ground cleared tile by tile while a land is being looked at and gone about on: an oblong of square tiles, each
 * cleared once and for good by whoever finds it is to be, on any thread, and asked by any other. It counts each time
 * some ground has been cleared, so whoever keeps something up with it can tell there is more.
 */
public final class Clearings implements Felled.Clear {

    private final double west;
    private final double south;
    private final double side;
    private final int columns;
    private final int rows;
    private final boolean[] clear;
    private final AtomicLong counted = new AtomicLong();
    private final AtomicLong tiles = new AtomicLong();

    /**
     * An oblong with nothing cleared yet.
     *
     * @param west    its west edge, so far across, in centimetres
     * @param south   its south edge, so far along
     * @param side    a tile's side
     * @param columns how many tiles across
     * @param rows    how many along
     */
    public Clearings(final double west, final double south, final double side, final int columns, final int rows) {
        this.west = west;
        this.south = south;
        this.side = side;
        this.columns = columns;
        this.rows = rows;
        this.clear = new boolean[columns * rows];
    }

    /** The tiles numbered so cleared, a tile's number being its row times the columns and its column. */
    public void cleared(final int[] numbered) {
        int more = 0;
        for (final int tile : numbered) {
            if (tile >= 0 && tile < clear.length && !clear[tile]) {
                clear[tile] = true;
                more++;
            }
        }
        if (more > 0) {
            tiles.addAndGet(more);
            counted.incrementAndGet();
        }
    }

    @Override
    public boolean at(final double across, final double along) {
        // the count is read first: whatever was cleared before it was last added to is then seen here
        if (counted.get() == 0) {
            return false;
        }
        final int column = (int) Math.floor((across - west) / side);
        final int row = (int) Math.floor((along - south) / side);
        return column >= 0 && row >= 0 && column < columns && row < rows && clear[row * columns + column];
    }

    /** How many times some ground has been cleared. */
    public long counted() {
        return counted.get();
    }

    /** How much ground is clear, in square metres. */
    public double squareMetres() {
        return tiles.get() * side * side / 10_000;
    }
}
