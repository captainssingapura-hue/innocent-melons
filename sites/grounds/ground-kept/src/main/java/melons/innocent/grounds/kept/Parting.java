package melons.innocent.grounds.kept;

import java.util.ArrayList;
import java.util.List;

/**
 * A grid parted into squares, row by row from the south and each row from the west. They are cut where whole numbers of
 * squares lie from where the grid is counted from, and not from its own corner: so a grid that is made wider keeps the
 * squares it had, and those at its border may be less than whole.
 *
 * @param west    how many points or cells east of there the grid begins, less than nothing being west of it
 * @param south   how many north of it
 * @param columns how many it has in a row
 * @param rows    how many rows it has
 * @param side    how many a whole square has each way
 */
record Parting(int west, int south, int columns, int rows, int side) {

    /** No more than any place needs: so a file that says otherwise takes no more memory or time either. */
    private static final int MOST = 1 << 26;
    private static final int FARTHEST = 1 << 28;
    private static final int LEAST_SIDE = 16;
    private static final int MOST_SIDE = 2_048;

    Parting {
        if (columns < 1 || rows < 1 || (long) columns * rows > MOST || side < LEAST_SIDE || side > MOST_SIDE || Math
                .abs((long) west) > FARTHEST || Math.abs((long) south) > FARTHEST) {
            throw new IllegalArgumentException("no grid is " + columns + " by " + rows + " from " + west + ", " + south
                    + " on, in squares of " + side);
        }
    }

    /** One of them: its first column and row in the grid, and how many it has of each. */
    record Square(int column, int row, int wide, int deep) {

        int count() {
            return wide * deep;
        }
    }

    List<Square> squares() {
        final List<Square> squares = new ArrayList<>();
        for (int row = 0; row < rows; row = next(row, south, rows)) {
            for (int column = 0; column < columns; column = next(column, west, columns)) {
                squares.add(new Square(column, row, next(column, west, columns) - column, next(row, south, rows)
                        - row));
            }
        }
        return squares;
    }

    /** Where the square after the one that {@code at} is in begins, of a grid beginning at {@code from}. */
    private int next(final int at, final int from, final int most) {
        return Math.min(most, (Math.floorDiv(from + at, side) + 1) * side - from);
    }
}
