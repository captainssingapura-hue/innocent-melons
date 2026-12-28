package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;

/**
 * Whose the land round a study is, cell by cell, each a minute of latitude and longitude, by rows from the north-west.
 *
 * @param north   how many minutes north its northern edge is
 * @param west    how many minutes east its western edge is, which may be past 180 degrees either way
 * @param rows    how many rows it has
 * @param columns how many columns
 * @param of      whose each cell is: the region's number and one more, or less than one where it is no region's
 */
public record Cells(int north, int west, int rows, int columns, byte[] of) {

    /** What a cell of the sea is, where that is known. */
    public static final byte SEA = -3;
    /** How many minutes a degree has. */
    public static final int TO_A_DEGREE = 60;

    private static final int ROUND = 360;

    /** Whose a cell is, or nothing beyond the edge: see {@link #of}. */
    public int whose(final int row, final int column) {
        return row < 0 || column < 0 || row >= rows || column >= columns ? 0 : of[row * columns + column];
    }

    /** The number of the region a spot is in, or -1 where it is in none. */
    int number(final Spot spot) {
        final double east = spot.east() < Math.min(0, (double) west / TO_A_DEGREE) ? spot.east() + ROUND : spot.east();
        final int row = (int) Math.floor(north - spot.north() * TO_A_DEGREE);
        final int column = (int) Math.floor(east * TO_A_DEGREE - west);
        return Math.max(0, whose(row, column)) - 1;
    }
}
