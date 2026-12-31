package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Where the points of a grid are, in centimetres east and north of a place's middle: row by row from the south, each
 * row from the west.
 *
 * @param west    where the first of every row is
 * @param south   where the first row is
 * @param apart   how far apart they are, each way
 * @param columns how many are in a row
 * @param rows    how many rows there are
 */
public record Points(double west, double south, double apart, int columns, int rows) implements Scalar {

    /** More than this is no land's grid but a mistake, or somebody's mischief. */
    private static final long MOST = 1L << 28;

    public Points {
        if (!(Double.isFinite(west) && Double.isFinite(south) && Double.isFinite(apart) && apart > 0)) {
            throw new IllegalArgumentException("no grid begins at " + west + ", " + south + " with points " + apart
                    + " apart");
        }
        if (columns < 0 || rows < 0 || (long) columns * rows > MOST) {
            throw new IllegalArgumentException("no grid is " + columns + " points by " + rows);
        }
    }

    /** None at all. */
    public Points() {
        this(0, 0, 1, 0, 0);
    }

    /** How many there are. */
    public int count() {
        return columns * rows;
    }
}
