package melons.innocent.earth.globe;

import java.util.List;
import java.util.stream.IntStream;

/**
 * A piece of the globe between two parallels and two meridians. The coarsest are 45 degrees each way, four rows of
 * eight, the first at the north and at 180 degrees west; each parts into four of the next level.
 *
 * @param level  how many times the coarsest was parted
 * @param row    how many rows from the north
 * @param column how many from 180 degrees west
 */
public record Tile(int level, int row, int column) {

    private static final double COARSEST = 45;
    private static final int ROWS = 4;
    private static final int COLUMNS = 8;

    public Tile {
        if (level < 0 || row < 0 || row >= ROWS << level || column < 0 || column >= COLUMNS << level) {
            throw new IllegalArgumentException("there is no such tile: " + level + ", " + row + ", " + column);
        }
    }

    /** How many degrees it is across, and from north to south. */
    public double degrees() {
        return COARSEST / (1 << level);
    }

    /** Its north edge, in degrees north. */
    public double north() {
        return 90 - row * degrees();
    }

    /** Its west edge, in degrees east. */
    public double west() {
        return column * degrees() - 180;
    }

    /** The spot so far of its way down from the north, and across from the west, each from nothing to one. */
    public Spot at(final double down, final double across) {
        return new Spot(north() - down * degrees(), west() + across * degrees());
    }

    /** The four it parts into. */
    public List<Tile> parts() {
        return IntStream.range(0, 4).mapToObj(part -> new Tile(level + 1, 2 * row + part / 2, 2 * column + part % 2))
                .toList();
    }

    /** The coarsest, which are the whole globe. */
    public List<Tile> coarsest() {
        return IntStream.range(0, ROWS * COLUMNS).mapToObj(one -> new Tile(0, one / COLUMNS, one % COLUMNS)).toList();
    }
}
