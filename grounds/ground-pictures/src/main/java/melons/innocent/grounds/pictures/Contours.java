package melons.innocent.grounds.pictures;

import java.util.ArrayList;
import java.util.List;

/**
 * The lines of equal height of a land said as heights on a grid, each square of the grid crossed by straight pieces:
 * where a line of a height goes between two corners is where the land would be that high going straight from the one
 * to the other.
 *
 * @param columns how many heights across
 * @param rows    how many down
 * @param high    each height, a row after another
 */
public record Contours(int columns, int rows, double[] high) {

    /** A piece of a line of one height: from a place of the grid to another, each across and down, in squares. */
    public record Piece(double level, double fromAcross, double fromDown, double toAcross, double toDown) {
    }

    public Contours {
        if (columns < 2 || rows < 2 || high.length != columns * rows) {
            throw new IllegalArgumentException("a grid of heights, two each way at least");
        }
    }

    /** The lowest and the highest of them. */
    public double lowest() {
        double lowest = Double.MAX_VALUE;
        for (final double one : high) {
            lowest = Math.min(lowest, one);
        }
        return lowest;
    }

    public double highest() {
        double highest = -Double.MAX_VALUE;
        for (final double one : high) {
            highest = Math.max(highest, one);
        }
        return highest;
    }

    /** The pieces of every line whose height is a whole number of {@code apart}. */
    public List<Piece> every(final double apart) {
        final List<Piece> pieces = new ArrayList<>();
        for (double level = Math.ceil(lowest() / apart) * apart; level <= highest(); level += apart) {
            for (int down = 0; down < rows - 1; down++) {
                for (int across = 0; across < columns - 1; across++) {
                    crossed(pieces, level, across, down);
                }
            }
        }
        return pieces;
    }

    /** The pieces of the line of {@code level} in one square: between each two of its sides the line crosses. */
    private void crossed(final List<Piece> pieces, final double level, final int across, final int down) {
        final double[][] corners = {{across, down}, {across + 1, down}, {across + 1, down + 1}, {across, down + 1}};
        final List<double[]> crossings = new ArrayList<>();
        for (int side = 0; side < corners.length; side++) {
            final double[] one = corners[side];
            final double[] other = corners[(side + 1) % corners.length];
            final double here = high[(int) one[1] * columns + (int) one[0]] - level;
            final double there = high[(int) other[1] * columns + (int) other[0]] - level;
            if (here < 0 != there < 0) {
                final double share = here / (here - there);
                crossings.add(new double[] {one[0] + (other[0] - one[0]) * share, one[1] + (other[1] - one[1])
                        * share});
            }
        }
        for (int pair = 0; pair + 1 < crossings.size(); pair += 2) {
            pieces.add(new Piece(level, crossings.get(pair)[0], crossings.get(pair)[1], crossings.get(pair + 1)[0],
                    crossings.get(pair + 1)[1]));
        }
    }
}
