package melons.innocent.core.visibility;

import java.util.Arrays;

/** A height for each of a square of columns of the world's grid; past its edge, and where there is none, no height. */
final class Field {

    static final float NONE = Float.NEGATIVE_INFINITY;

    private final int first;
    private final int row;
    private final int side;
    private final float[] heights;

    /** {@code side} columns each way from the one {@code first} across and {@code row} along, none with a height. */
    Field(final int first, final int row, final int side) {
        this.first = first;
        this.row = row;
        this.side = side;
        this.heights = new float[side * side];
        Arrays.fill(heights, NONE);
    }

    int first() {
        return first;
    }

    int row() {
        return row;
    }

    int side() {
        return side;
    }

    boolean has(final int i, final int j) {
        return i >= first && j >= row && i < first + side && j < row + side;
    }

    float at(final int i, final int j) {
        return has(i, j) ? heights[(j - row) * side + i - first] : NONE;
    }

    void put(final int i, final int j, final float height) {
        heights[(j - row) * side + i - first] = height;
    }

    /** For each column, the lowest of it and the eight round it. */
    Field lowestRound() {
        final Field pairs = new Field(first, row, side);
        final Field all = new Field(first, row, side);
        for (int j = row; j < row + side; j++) {
            for (int i = first; i < first + side; i++) {
                pairs.put(i, j, Math.min(at(i, j), Math.min(at(i - 1, j), at(i + 1, j))));
            }
        }
        for (int j = row; j < row + side; j++) {
            for (int i = first; i < first + side; i++) {
                all.put(i, j, Math.min(pairs.at(i, j), Math.min(pairs.at(i, j - 1), pairs.at(i, j + 1))));
            }
        }
        return all;
    }

    /** For each column, the highest of it and the eight round it. */
    Field highestRound() {
        final Field pairs = new Field(first, row, side);
        final Field all = new Field(first, row, side);
        for (int j = row; j < row + side; j++) {
            for (int i = first; i < first + side; i++) {
                pairs.put(i, j, Math.max(at(i, j), Math.max(at(i - 1, j), at(i + 1, j))));
            }
        }
        for (int j = row; j < row + side; j++) {
            for (int i = first; i < first + side; i++) {
                all.put(i, j, Math.max(pairs.at(i, j), Math.max(pairs.at(i, j - 1), pairs.at(i, j + 1))));
            }
        }
        return all;
    }
}
