package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;

/**
 * A surface in flat pieces wherever something is dug in it, with no seam open: wherever one piece has a corner on the
 * edge of another, that has a corner there as well, in the cells round it too. Else light shows through between them
 * here and there, where two edges that are one are rounded to different places.
 */
record Seams(Surface top) {

    /** How near an edge a corner is to be on it, in centimetres. */
    private static final double ON = 1e-3;

    /** The pieces of each cell that is cut or has such a corner on its edge, by {@link #key}; of no other. */
    Map<Integer, List<Cell.Part>> cells() {
        return cells(key -> true);
    }

    /** The same of those cells alone that are {@code wanted}, by their keys: what is cut in others is not looked at. */
    Map<Integer, List<Cell.Part>> cells(final IntPredicate wanted) {
        final Map<Integer, List<Cell.Part>> cut = new HashMap<>();
        if (top.pits().isEmpty()) {
            return cut;
        }
        final Lattice rows = top.lattice();
        final BitSet asked = new BitSet();
        for (int row = 0; row + 1 < rows.rows(); row++) {
            for (int column = 0; column + 1 < rows.columns(); column++) {
                asked.set(key(column, row), wanted.test(key(column, row)));
            }
        }
        for (int row = 0; row + 1 < rows.rows(); row++) {
            for (int column = 0; column + 1 < rows.columns(); column++) {
                final List<Cell.Part> pieces = beside(asked, column, row) ? new Cell(top, column, row).pieces()
                        : List.of();
                if (!pieces.isEmpty()) {
                    cut.put(key(column, row), pieces);
                }
            }
        }
        final Map<Integer, List<Cell.Part>> closed = new HashMap<>();
        for (int row = 0; row + 1 < rows.rows(); row++) {
            for (int column = 0; column + 1 < rows.columns(); column++) {
                final List<Cell.Part> whole = asked.get(key(column, row)) ? closed(cut, column, row) : List.of();
                if (!whole.isEmpty()) {
                    closed.put(key(column, row), whole);
                }
            }
        }
        return closed;
    }

    /** Whether a cell or any of those round it is asked for. */
    private boolean beside(final BitSet asked, final int column, final int row) {
        for (int z = Math.max(0, row - 1); z <= Math.min(top.lattice().rows() - 2, row + 1); z++) {
            for (int x = Math.max(0, column - 1); x <= Math.min(top.lattice().columns() - 2, column + 1); x++) {
                if (asked.get(key(x, z))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The pieces of one cell, the very ones {@link #cells} has for it; none, where it has none. */
    List<Cell.Part> cell(final int column, final int row) {
        final Map<Integer, List<Cell.Part>> cut = new HashMap<>();
        for (int z = Math.max(0, row - 1); z <= Math.min(top.lattice().rows() - 2, row + 1); z++) {
            for (int x = Math.max(0, column - 1); x <= Math.min(top.lattice().columns() - 2, column + 1); x++) {
                final List<Cell.Part> pieces = new Cell(top, x, z).pieces();
                if (!pieces.isEmpty()) {
                    cut.put(key(x, z), pieces);
                }
            }
        }
        return closed(cut, column, row);
    }

    /** A cell's pieces with the corners of what is {@code cut} round it; none, where that leaves it as it was. */
    private List<Cell.Part> closed(final Map<Integer, List<Cell.Part>> cut, final int column, final int row) {
        final Set<Spot> corners = round(cut, column, row);
        if (corners.isEmpty()) {
            return List.of();
        }
        final List<Cell.Part> bare = new Cell(top, column, row).bare();
        final Sorted sorted = new Sorted(corners);
        final List<Cell.Part> whole = cut.getOrDefault(key(column, row), bare).stream().map(part -> closed(part,
                sorted)).toList();
        return whole.equals(bare) ? List.of() : whole;
    }

    int key(final int column, final int row) {
        return row * top.lattice().columns() + column;
    }

    /** The corners of all that is cut in a cell and in those round it. */
    private Set<Spot> round(final Map<Integer, List<Cell.Part>> cut, final int column, final int row) {
        final Set<Spot> corners = new LinkedHashSet<>();
        for (int z = Math.max(0, row - 1); z <= Math.min(top.lattice().rows() - 2, row + 1); z++) {
            for (int x = Math.max(0, column - 1); x <= Math.min(top.lattice().columns() - 2, column + 1); x++) {
                cut.getOrDefault(key(x, z), List.of()).forEach(part -> corners.addAll(part.corners()));
            }
        }
        return corners;
    }

    /** A piece with a corner of its own at each of {@code corners} that is on one of its edges. */
    private Cell.Part closed(final Cell.Part part, final Sorted corners) {
        final List<Spot> whole = new ArrayList<>();
        final List<Spot> own = part.corners();
        for (int k = 0; k < own.size(); k++) {
            final Spot from = own.get(k);
            final Spot to = own.get((k + 1) % own.size());
            whole.add(from);
            corners.across(Math.min(from.across(), to.across()) - ON, Math.max(from.across(), to.across()) + ON)
                    .stream().filter(spot -> on(from, to, spot)).sorted(Comparator.comparingDouble(spot -> spot
                    .minus(from).length())).forEach(spot -> {
                        if (spot.minus(whole.getLast()).length() > ON) {
                            whole.add(spot);
                        }
                    });
        }
        return new Cell.Part(whole, part.dug());
    }

    private boolean beside(final double from, final double to, final double spot) {
        return spot < Math.min(from, to) - ON || spot > Math.max(from, to) + ON;
    }

    /** Whether a spot is on the way between two, and neither of them. */
    private boolean on(final Spot from, final Spot to, final Spot spot) {
        if (beside(from.across(), to.across(), spot.across()) || beside(from.along(), to.along(), spot.along())
                || beside(from.up(), to.up(), spot.up())) {
            return false;
        }
        final Spot way = to.minus(from);
        final double length = way.length();
        final double along = spot.minus(from).dot(way) / length;
        return along > ON && along < length - ON && spot.minus(from).minus(way.times(along / length)).length() < ON;
    }
}
