package melons.innocent.earth.regions.text;

import melons.innocent.earth.regions.Cells;

/**
 * The cells a study lies on, as a line says it, none of them anyone's yet.
 *
 * @param said the line
 */
record Grid(String said) {

    /** From one pole to the other, and once round and a little more, for a study may go round a pole. */
    private static final int MOST_ROWS = 180 * Cells.TO_A_DEGREE;
    private static final int MOST_COLUMNS = 400 * Cells.TO_A_DEGREE;
    /** No study is so large; it is a third of all the Earth. */
    private static final int MOST = 80_000_000;

    /** Them. */
    Cells cells() {
        final Said line = new Said(said);
        final Degrees degrees = new Degrees();
        final int north = degrees.minutes(line.between("from ", " "));
        final int west = degrees.minutes(line.until(", "));
        final int rows = Integer.parseInt(line.until(" down, "));
        final int columns = Integer.parseInt(line.until(" across"));
        if (rows < 1 || columns < 1 || rows > MOST_ROWS || columns > MOST_COLUMNS || (long) rows * columns > MOST) {
            throw new IllegalArgumentException("no study has so many cells: " + rows + " by " + columns);
        }
        if (north > MOST_ROWS / 2 || north - rows < -MOST_ROWS / 2 || Math.abs(west) > MOST_COLUMNS) {
            throw new IllegalArgumentException("not on the Earth: " + said);
        }
        return new Cells(north, west, rows, columns, new byte[rows * columns]);
    }
}
