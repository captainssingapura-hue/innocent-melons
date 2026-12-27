package melons.innocent.earth.regions;

import java.util.BitSet;
import java.util.stream.IntStream;

/**
 * Which cells of a ground are the sea: those below its level that are joined, by others that are, to the ground's edge.
 * A hollow that is as low but shut in, as Turpan's is, is land.
 *
 * @param rows    how many rows the ground has
 * @param columns how many columns
 * @param metres  how high each cell is over the water nearest to it
 */
record Sea(int rows, int columns, float[] metres) {

    /** Them. */
    BitSet cells() {
        final BitSet sea = new BitSet(metres.length);
        final Reached next = new Reached();
        IntStream.concat(IntStream.range(0, columns).flatMap(column -> IntStream.of(column, (rows - 1) * columns
                + column)), IntStream.range(0, rows).flatMap(row -> IntStream.of(row * columns, row * columns + columns
                - 1))).forEach(cell -> met(cell, sea, next));
        for (int one = 0; one < next.size(); one++) {
            final int cell = next.get(one);
            final int column = cell % columns;
            met(cell - columns, sea, next);
            met(cell + columns, sea, next);
            met(column > 0 ? cell - 1 : -1, sea, next);
            met(column < columns - 1 ? cell + 1 : -1, sea, next);
        }
        return sea;
    }

    private void met(final int cell, final BitSet sea, final Reached next) {
        if (cell >= 0 && cell < metres.length && metres[cell] < 0 && !sea.get(cell)) {
            sea.set(cell);
            next.add(cell);
        }
    }
}
