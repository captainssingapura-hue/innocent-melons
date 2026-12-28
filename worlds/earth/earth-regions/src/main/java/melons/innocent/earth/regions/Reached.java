package melons.innocent.earth.regions;

import java.util.Arrays;
import java.util.stream.IntStream;

/** Cells reached one from another, in turn: there may be tens of millions, so they are kept as bare numbers. */
final class Reached {

    private int[] cells = new int[256];
    private int size;

    /** One more reached. */
    void add(final int cell) {
        if (size == cells.length) {
            cells = Arrays.copyOf(cells, 2 * size);
        }
        cells[size++] = cell;
    }

    /** How many there are. */
    int size() {
        return size;
    }

    /** The one reached after so many others. */
    int get(final int after) {
        return cells[after];
    }

    /** All of them. */
    IntStream all() {
        return Arrays.stream(cells, 0, size);
    }
}
