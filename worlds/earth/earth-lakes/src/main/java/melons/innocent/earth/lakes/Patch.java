package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;

import java.util.BitSet;

/**
 * Some of the cells of a piece of the Earth, each half a minute of latitude and longitude as the heights are, by rows
 * from the north-west.
 *
 * @param north   how many cells its northern edge is from the north pole
 * @param west    how many cells its western edge is from 180 degrees west
 * @param rows    how many rows it has
 * @param columns how many columns
 * @param cells   which they are
 */
public record Patch(int north, int west, int rows, int columns, BitSet cells) {

    /** How many cells there are to a degree. */
    public static final int TO_A_DEGREE = 120;

    private static final int ROUND = 360 * TO_A_DEGREE;

    /** Whether a cell is one of them; none beyond the edge is. */
    public boolean has(final int row, final int column) {
        return row >= 0 && column >= 0 && row < rows && column < columns && cells.get(row * columns + column);
    }

    /** The middle of a cell. */
    public Spot middle(final int row, final int column) {
        return new Spot(Math.clamp(90 - (north + row + 0.5) / TO_A_DEGREE, -90, 90), (west + column + 0.5)
                / TO_A_DEGREE - 180);
    }

    /** Other cells of the same piece. */
    Patch with(final BitSet others) {
        return new Patch(north, west, rows, columns, others);
    }

    /** They and all that are no more than so many cells from one of them, along the rows and the columns. */
    Patch grown(final int by) {
        BitSet grown = cells;
        for (int one = 0; one < by; one++) {
            final BitSet before = grown;
            grown = (BitSet) before.clone();
            for (int cell = before.nextSetBit(0); cell >= 0; cell = before.nextSetBit(cell + 1)) {
                final int column = cell % columns;
                if (cell >= columns) {
                    grown.set(cell - columns);
                }
                if (cell < (rows - 1) * columns) {
                    grown.set(cell + columns);
                }
                if (column > 0) {
                    grown.set(cell - 1);
                }
                if (column < columns - 1) {
                    grown.set(cell + 1);
                }
            }
        }
        return with(grown);
    }

    /** How large they are together, in square kilometres. */
    public double km() {
        double km = 0;
        for (int row = 0; row < rows; row++) {
            km += cells.get(row * columns, (row + 1) * columns).cardinality() * cell(row);
        }
        return km;
    }

    /** How large each cell of a row is, in square kilometres. */
    double cell(final int row) {
        final double side = Math.toRadians(1.0 / TO_A_DEGREE) * Spot.RADIUS_KM;
        return side * side * Math.cos(Math.toRadians(middle(row, 0).north()));
    }

    /** How much of what is round a spot is theirs, from none to all, going over evenly from cell to cell. */
    double share(final double northern, final double eastern) {
        final double down = (90 - northern) * TO_A_DEGREE - north - 0.5;
        final double along = (eastern + 180) * TO_A_DEGREE - west - 0.5;
        // the piece may go over the line where the days begin
        final double across = along < -1 ? along + ROUND : along >= columns ? along - ROUND : along;
        final int row = (int) Math.floor(down);
        final int column = (int) Math.floor(across);
        final double y = down - row;
        final double x = across - column;
        return (1 - y) * ((1 - x) * one(row, column) + x * one(row, column + 1)) + y * ((1 - x) * one(row + 1, column)
                + x * one(row + 1, column + 1));
    }

    private int one(final int row, final int column) {
        return has(row, column) ? 1 : 0;
    }
}
