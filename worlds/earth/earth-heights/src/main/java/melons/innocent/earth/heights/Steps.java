package melons.innocent.earth.heights;

import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.ByteOrder;

/**
 * Heights of the whole Earth in steps, each half as fine as the one before: whole metres, two bytes each, by rows from
 * the north and from 180 degrees west, each the height of the middle of its own cell. They are rounded down, so that
 * land is never under nothing nor the sea over it, and half a metre is given back as they are read.
 *
 * @param all   the bytes, one step after another
 * @param wide  how many columns the finest has; it has half as many rows
 * @param steps how many steps there are
 */
record Steps(MemorySegment all, int wide, int steps) {

    private static final ValueLayout.OfShort METRES = ValueLayout.JAVA_SHORT_UNALIGNED.withOrder(
            ByteOrder.LITTLE_ENDIAN);

    Steps {
        if (all.byteSize() != new Size(wide, steps).bytes()) {
            throw new IllegalArgumentException("the heights are not whole: " + all.byteSize() + " bytes");
        }
    }

    /**
     * How much room steps want.
     *
     * @param wide  how many columns the finest has
     * @param steps how many there are
     */
    record Size(int wide, int steps) {

        Size {
            if (wide < 2 || steps < 1 || wide % (1 << steps) != 0) {
                throw new IllegalArgumentException(wide + " columns do not halve " + steps + " times");
            }
        }

        /** The bytes of all of them, which is where one more would begin. */
        long bytes() {
            long bytes = 0;
            for (int step = 0; step < steps; step++) {
                final long columns = wide >> step;
                bytes += columns * (columns / 2) * Short.BYTES;
            }
            return bytes;
        }
    }

    /** How many columns a step has. */
    int columns(final int step) {
        return wide >> step;
    }

    /** How many rows. */
    int rows(final int step) {
        return columns(step) / 2;
    }

    private long at(final int step, final int row, final int column) {
        final long before = step == 0 ? 0 : new Size(wide, step).bytes();
        return before + ((long) row * columns(step) + column) * Short.BYTES;
    }

    /** A height set, rounded down. */
    void set(final int step, final int row, final int column, final double metres) {
        if (!(metres > -12_000 && metres < 9_000)) {
            throw new IllegalArgumentException("nowhere is the Earth so high or deep: " + metres + " m");
        }
        all.set(METRES, at(step, row, column), (short) Math.floor(metres));
    }

    /** A height, rounded back to the middle of its metre; east of the last column is the first. */
    double metres(final int step, final int row, final int column) {
        return all.get(METRES, at(step, Math.clamp(row, 0, rows(step) - 1), Math.floorMod(column, columns(step))))
                + 0.5;
    }

    /** A row of a step made of the four cells of the step before that each of its own covers. */
    void evened(final int step, final int row) {
        for (int column = 0; column < columns(step); column++) {
            final double four = metres(step - 1, 2 * row, 2 * column) + metres(step - 1, 2 * row, 2 * column + 1)
                    + metres(step - 1, 2 * row + 1, 2 * column) + metres(step - 1, 2 * row + 1, 2 * column + 1);
            set(step, row, column, four / 4);
        }
    }
}
