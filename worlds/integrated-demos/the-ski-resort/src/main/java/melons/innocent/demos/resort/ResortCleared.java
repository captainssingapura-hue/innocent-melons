package melons.innocent.demos.resort;

import melons.innocent.grounds.pictures.Open;
import melons.innocent.road.runs.Followed;

import java.util.List;

/**
 * The ground no tree is left on: what the views show open, and the whole width of every known run, whatever the views
 * show there. A run under a tree's shadow or crown looks wooded from above, and is a run all the same.
 *
 * @param open the open ground the views show
 * @param runs the known runs
 */
public record ResortCleared(Open open, List<Followed> runs) {

    public ResortCleared {
        runs = List.copyOf(runs);
    }

    /** All of it. */
    public Open ground() {
        final boolean[] clear = open.open().clone();
        for (final Followed run : runs) {
            for (int at = 1; at < run.along().size(); at++) {
                between(run.along().get(at - 1), run.along().get(at), clear);
            }
        }
        return new Open(open.west(), open.south(), open.side(), open.columns(), open.rows(), clear);
    }

    /** Every tile whose middle is on the run between two of its places cleared. */
    private void between(final Followed.At from, final Followed.At to, final boolean[] clear) {
        final double reach = Math.max(from.wide(), to.wide()) / 2;
        final int west = Math.max(0, column(Math.min(from.east(), to.east()) - reach));
        final int east = Math.min(open.columns() - 1, column(Math.max(from.east(), to.east()) + reach));
        final int south = Math.max(0, row(Math.min(from.north(), to.north()) - reach));
        final int north = Math.min(open.rows() - 1, row(Math.max(from.north(), to.north()) + reach));
        for (int row = south; row <= north; row++) {
            for (int column = west; column <= east; column++) {
                if (on(from, to, open.west() + (column + 0.5) * open.side(), open.south() + (row + 0.5) * open
                        .side())) {
                    clear[row * open.columns() + column] = true;
                }
            }
        }
    }

    /** Whether a spot is within half the run's width of its middle, the width going evenly from one to the other. */
    private boolean on(final Followed.At from, final Followed.At to, final double east, final double north) {
        final double goesEast = to.east() - from.east();
        final double goesNorth = to.north() - from.north();
        final double square = goesEast * goesEast + goesNorth * goesNorth;
        final double along = square == 0 ? 0 : Math.clamp(((east - from.east()) * goesEast + (north - from.north())
                * goesNorth) / square, 0, 1);
        return Math.hypot(east - from.east() - goesEast * along, north - from.north() - goesNorth * along)
                <= (from.wide() + (to.wide() - from.wide()) * along) / 2;
    }

    private int column(final double east) {
        return (int) Math.floor((east - open.west()) / open.side());
    }

    private int row(final double north) {
        return (int) Math.floor((north - open.south()) / open.side());
    }
}
