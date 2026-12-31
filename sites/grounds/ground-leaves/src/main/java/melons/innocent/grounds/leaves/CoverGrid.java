package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What covers each square of an oblong of the Earth, a square being a 12,000th of a degree each way, some 10 m: row by
 * row from the south, each row from the west.
 *
 * @param west    how many squares east of Greenwich the first of every row is
 * @param south   how many north of the equator the first row is
 * @param columns how many squares are in a row
 * @param rows    how many rows there are
 * @param written the number of the {@link Cover} of each
 */
public record CoverGrid(int west, int south, int columns, int rows, Numbers written) implements Scalar {

    /** How many squares there are to a degree. */
    public static final int SQUARES = 12_000;

    public CoverGrid {
        if (columns < 0 || rows < 0 || (long) columns * rows != written.count()) {
            throw new IllegalArgumentException(written + " are no cover for " + columns + " squares by " + rows);
        }
        for (int at = 0; at < written.count(); at++) {
            if (written.at(at) != Cover.NONE.written() && Cover.NONE.of(written.at(at)) == Cover.NONE) {
                throw new IllegalArgumentException("there is no cover numbered " + written.at(at));
            }
        }
    }

    /** Not known anywhere. */
    public CoverGrid() {
        this(0, 0, 0, 0, new Numbers());
    }

    public boolean known() {
        return written.count() > 0;
    }

    /** What covers a spot, by its latitude and longitude; none, where nothing is said. */
    public Cover at(final double north, final double east) {
        final int column = (int) Math.floor(east * SQUARES) - west;
        final int row = (int) Math.floor(north * SQUARES) - south;
        return column < 0 || row < 0 || column >= columns || row >= rows ? Cover.NONE : Cover.NONE.of(written.at(row
                * columns + column));
    }
}
