package melons.innocent.earth.regions.text;

import melons.innocent.earth.regions.Cells;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The ways round one region: round each piece of it, and round each hole in it. */
final class Tracing {

    private final Cells cells;
    private final Box box;
    private final Map<Way, BitSet> left = new EnumMap<>(Way.class);

    /** Those round the cells that are {@code whose}, which lie in {@code box}. */
    Tracing(final Cells cells, final int whose, final Box box) {
        this.cells = cells;
        this.box = box;
        for (final Way way : Way.values()) {
            left.put(way, new BitSet());
        }
        for (int row = box.top(); row < box.bottom(); row++) {
            for (int column = box.left(); column < box.right(); column++) {
                if (cells.whose(row, column) == whose) {
                    edge(Way.EAST, row, column, cells.whose(row - 1, column) != whose);
                    edge(Way.SOUTH, row, column + 1, cells.whose(row, column + 1) != whose);
                    edge(Way.WEST, row + 1, column + 1, cells.whose(row + 1, column) != whose);
                    edge(Way.NORTH, row + 1, column, cells.whose(row, column - 1) != whose);
                }
            }
        }
    }

    /** All of them. */
    List<Outline> outlines() {
        final List<Outline> all = new ArrayList<>();
        final BitSet tops = left.get(Way.EAST);
        for (int next = tops.nextSetBit(0); next >= 0; next = tops.nextSetBit(next)) {
            all.add(round(box.top() + next / wide(), box.left() + next % wide()).fromACorner());
        }
        return all;
    }

    /** That which begins at a corner and goes east from there. */
    private Outline round(final int fromRow, final int fromColumn) {
        final Sides sides = new Sides();
        int row = fromRow;
        int column = fromColumn;
        Way way = Way.EAST;
        do {
            left.get(way).clear(corner(row, column));
            sides.add(way, beside(way, row, column));
            row += way.down();
            column += way.across();
            way = onward(way, row, column);
        } while (row != fromRow || column != fromColumn || goes(way, row, column));
        return new Outline(fromRow, fromColumn, sides.all());
    }

    /** What is beside an edge: whatever is neither a region's nor the sea is nobody's. */
    private int beside(final Way way, final int row, final int column) {
        final int there = cells.whose(way.leftRow(row), way.leftColumn(column));
        return there == Cells.SEA ? there : Math.max(0, there);
    }

    /** Where it goes on: to the right if it can, so that pieces that only touch at a corner stay apart. */
    private Way onward(final Way way, final int row, final int column) {
        if (goes(way.right(), row, column)) {
            return way.right();
        }
        return goes(way, row, column) ? way : way.left();
    }

    private boolean goes(final Way way, final int row, final int column) {
        return left.get(way).get(corner(row, column));
    }

    private void edge(final Way way, final int row, final int column, final boolean there) {
        if (there) {
            left.get(way).set(corner(row, column));
        }
    }

    private int corner(final int row, final int column) {
        return (row - box.top()) * wide() + column - box.left();
    }

    private int wide() {
        return box.right() - box.left() + 1;
    }
}
