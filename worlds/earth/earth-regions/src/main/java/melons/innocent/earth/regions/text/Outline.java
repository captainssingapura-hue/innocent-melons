package melons.innocent.earth.regions.text;

import java.util.List;
import java.util.stream.Stream;

/**
 * A way once round a piece of a region, or round a hole in it, with the region on the right.
 *
 * @param row    the row of the cell the corner it begins at is north-west of
 * @param column its column
 * @param sides  its sides, one after another
 */
record Outline(int row, int column, List<Side> sides) {

    Outline {
        sides = List.copyOf(sides);
    }

    /** What is done at each edge of a cell on the way: which way it goes, where it begins, and what is beside it. */
    interface Edge {

        void at(Way way, int row, int column, int beside);
    }

    /** Whether it ends where it begins. */
    boolean closed() {
        return sides.stream().mapToInt(Side::down).sum() == 0 && sides.stream().mapToInt(Side::across).sum() == 0;
    }

    /** All its edges, one after another. */
    void walk(final Edge each) {
        int down = row;
        int across = column;
        for (final Side side : sides) {
            for (final Step step : side.steps()) {
                for (int one = 0; one < step.far(); one++) {
                    each.at(step.way(), down, across, side.beside());
                    down += step.way().down();
                    across += step.way().across();
                }
            }
        }
    }

    /** The same, begun where one side goes over into another, if it was begun in the middle of one. */
    Outline fromACorner() {
        final Side last = sides.getLast();
        if (sides.size() == 1 || last.beside() != sides.getFirst().beside()) {
            return this;
        }
        final Side whole = new Side(last.beside(), Stream.concat(last.steps().stream(), sides.getFirst().steps()
                .stream()).toList());
        return new Outline(row - last.down(), column - last.across(), Stream.concat(Stream.of(whole), sides.subList(1,
                sides.size() - 1).stream()).toList());
    }
}
