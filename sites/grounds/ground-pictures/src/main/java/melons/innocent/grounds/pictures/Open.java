package melons.innocent.grounds.pictures;

/**
 * The open ground of an oblong, tile by tile: which of its tiles are open and which under trees.
 *
 * @param west    its west edge, so far east of the place's middle, in metres
 * @param south   its south edge, so far north
 * @param side    how long a tile's side is, in metres
 * @param columns how many tiles across
 * @param rows    how many along
 * @param open    each tile, a row after another from the south, whether it is open
 */
public record Open(double west, double south, double side, int columns, int rows, boolean[] open) {

    /** Whether the spot so far east and north is on open ground; not, outside the oblong. */
    public boolean at(final double east, final double north) {
        final int column = (int) Math.floor((east - west) / side);
        final int row = (int) Math.floor((north - south) / side);
        return column >= 0 && row >= 0 && column < columns && row < rows && open[row * columns + column];
    }

    /** Whether the tile is open. */
    public boolean tile(final int column, final int row) {
        return column >= 0 && row >= 0 && column < columns && row < rows && open[row * columns + column];
    }

    /** How much ground is open, in square metres. */
    public double squareMetres() {
        int all = 0;
        for (final boolean one : open) {
            all += one ? 1 : 0;
        }
        return all * side * side;
    }
}
