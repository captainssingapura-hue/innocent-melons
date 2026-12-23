package melons.innocent.grounds.walk;

import melons.innocent.grounds.core.Grown;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Which squares of a grid over a cell its sheet has: those a tree's crown reaches over, and the gaps between them that
 * are a wood's own; less those along the outer edge that hardly any crown is over, so that a sheet ends where the
 * crowns do. Everything else is the land's own to show: a field, a water, a glade.
 */
final class WoodSquares {

    /** How many squares a gap between crowns may be to either side of any of it, or in all, and be the wood's own. */
    private static final int GAP = 2;
    private static final int HOLE = 12;
    /** How much of a square at the edge is a crown's at the least. */
    private static final double COVERED = 0.1;

    private final int across;
    private final double apart;
    private boolean[] in;

    /** Of a cell whose least corner is at {@code cell}, {@code across} squares each way, over {@code trees}. */
    WoodSquares(final WoodCell cell, final int across, final List<Grown> trees, final TreesFormed formed,
                final Crowns crowns) {
        this.across = across;
        this.apart = WoodCell.SIZE / across;
        this.in = new boolean[across * across];
        trees.forEach(tree -> reached(tree.foot().across() - cell.across(), tree.foot().along() - cell.along(), formed
                .wide(tree)));
        closed();
        filled();
        trimmed(crowns);
    }

    /** The squares a crown reaches over, so far out from its foot. */
    private void reached(final double x, final double z, final double out) {
        if (x < -out || z < -out || x > WoodCell.SIZE + out || z > WoodCell.SIZE + out) {
            return;
        }
        for (int row = square(z - out); row <= square(z + out); row++) {
            for (int column = square(x - out); column <= square(x + out); column++) {
                final double aside = x - Math.clamp(x, column * apart, (column + 1) * apart);
                final double ahead = z - Math.clamp(z, row * apart, (row + 1) * apart);
                in[row * across + column] |= Math.hypot(aside, ahead) < out;
            }
        }
    }

    private int square(final double at) {
        return Math.clamp((int) Math.floor(at / apart), 0, across - 1);
    }

    /** The squares with a wooded one, or the cell's edge, near on every side. */
    private void closed() {
        final boolean[] all = in.clone();
        for (int one = 0; one < in.length; one++) {
            final int column = one % across;
            final int row = one / across;
            all[one] |= near(column, row, 1, 0) && near(column, row, -1, 0) && near(column, row, 0, 1) && near(column,
                    row, 0, -1);
        }
        in = all;
    }

    private boolean near(final int column, final int row, final int aside, final int ahead) {
        for (int far = 1; far <= GAP; far++) {
            if (!within(column + far * aside, row + far * ahead) || has(column + far * aside, row + far * ahead)) {
                return true;
            }
        }
        return false;
    }

    /** The gaps that are small all told, wherever the wood is all round them. */
    private void filled() {
        final boolean[] seen = in.clone();
        for (int one = 0; one < in.length; one++) {
            if (!seen[one]) {
                final List<Integer> gap = gap(one, seen);
                if (gap.size() <= HOLE) {
                    gap.forEach(each -> in[each] = true);
                }
            }
        }
    }

    /** Every square of the gap that {@code first} is in, each now seen. */
    private List<Integer> gap(final int first, final boolean[] seen) {
        final List<Integer> gap = new ArrayList<>();
        final Deque<Integer> next = new ArrayDeque<>(List.of(first));
        seen[first] = true;
        while (!next.isEmpty()) {
            final int one = next.remove();
            gap.add(one);
            for (int side = 0; side < 4; side++) {
                final int column = one % across + (side == 0 ? 1 : side == 1 ? -1 : 0);
                final int row = one / across + (side == 2 ? 1 : side == 3 ? -1 : 0);
                if (within(column, row) && !seen[row * across + column]) {
                    seen[row * across + column] = true;
                    next.add(row * across + column);
                }
            }
        }
        return gap;
    }

    /** Less the squares along an edge that hardly any crown is over, unless that is all of them. */
    private void trimmed(final Crowns crowns) {
        final boolean[] all = in.clone();
        int left = (int) IntStream.range(0, in.length).filter(one -> in[one]).count();
        for (int one = 0; one < in.length; one++) {
            if (in[one] && !around(one % across, one / across) && crowns.about((one % across + 0.5) * apart, (one
                    / across + 0.5) * apart, apart / 2).covered() < COVERED) {
                all[one] = false;
                left--;
            }
        }
        in = left > 0 ? all : in;
    }

    /** Whether the four squares beside one are all in, or beyond the cell. */
    private boolean around(final int column, final int row) {
        return (!within(column + 1, row) || has(column + 1, row)) && (!within(column - 1, row) || has(column - 1, row))
                && (!within(column, row + 1) || has(column, row + 1)) && (!within(column, row - 1) || has(column, row
                        - 1));
    }

    private boolean within(final int column, final int row) {
        return column >= 0 && row >= 0 && column < across && row < across;
    }

    /** Whether a square is in; none beyond the cell is. */
    boolean has(final int column, final int row) {
        return within(column, row) && in[row * across + column];
    }

    /** Whether any of the four squares about a point of the grid is in. */
    boolean touches(final int column, final int row) {
        return has(column, row) || has(column - 1, row) || has(column, row - 1) || has(column - 1, row - 1);
    }

    /** Whether a point of the grid has the sheet all round it, or where not, the cell's edge. */
    boolean inside(final int column, final int row) {
        for (int one = 0; one < 4; one++) {
            final int beside = column - one % 2;
            final int before = row - one / 2;
            if (within(beside, before) && !has(beside, before)) {
                return false;
            }
        }
        return true;
    }

    /** Whether there is none. */
    boolean empty() {
        return IntStream.range(0, in.length).noneMatch(one -> in[one]);
    }
}
