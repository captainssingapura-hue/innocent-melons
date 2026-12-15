package melons.innocent.core.index;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Parts covered by blocks at a fineness: every cell of that size that a part reaches into is taken, and the cells
 * taken are run together, along a row, then rows side by side, then layers one on another, into blocks. Every part
 * lies wholly within the blocks, so nothing that touches a part is missed; the blocks take up whole cells, so they
 * reach up to a cell further than the parts do. Cells of a finer size lie within those of a coarser one that is a
 * whole number of times as big, so a coarser covering covers a finer.
 *
 * @param parts the boxes to cover
 * @param size  how big a cell is, in centimetres
 */
public record Covering(List<Bounds> parts, double size) {

    /** The blocks, the lowest first. */
    public List<Bounds> blocks() {
        final Set<Cell> taken = new HashSet<>();
        for (final Bounds part : parts) {
            final Cell least = first(part.least());
            final Cell most = last(part.most(), least);
            for (long a = least.across(); a <= most.across(); a++) {
                for (long u = least.up(); u <= most.up(); u++) {
                    for (long l = least.along(); l <= most.along(); l++) {
                        taken.add(new Cell(0, a, u, l));
                    }
                }
            }
        }
        final TreeSet<Cell> left = new TreeSet<>(Comparator.comparingLong(Cell::up).thenComparingLong(Cell::along)
                .thenComparingLong(Cell::across));
        left.addAll(taken);
        final List<Bounds> blocks = new ArrayList<>();
        while (!left.isEmpty()) {
            blocks.add(gathered(left.first(), left));
        }
        return blocks;
    }

    /** The block begun at {@code from}: grown across, then along, then up, while every cell it would take is left. */
    private Bounds gathered(final Cell from, final Set<Cell> left) {
        long across = from.across();
        while (left.contains(new Cell(0, across + 1, from.up(), from.along()))) {
            across++;
        }
        long along = from.along();
        while (whole(left, from.across(), across, from.up(), from.up(), along + 1, along + 1)) {
            along++;
        }
        long up = from.up();
        while (whole(left, from.across(), across, up + 1, up + 1, from.along(), along)) {
            up++;
        }
        for (long a = from.across(); a <= across; a++) {
            for (long u = from.up(); u <= up; u++) {
                for (long l = from.along(); l <= along; l++) {
                    left.remove(new Cell(0, a, u, l));
                }
            }
        }
        return new Bounds(new Spot(from.across() * size, from.up() * size, from.along() * size),
                new Spot((across + 1) * size, (up + 1) * size, (along + 1) * size));
    }

    /** Whether every cell from the first of each to the last is left. */
    private boolean whole(final Set<Cell> left, final long a0, final long a1, final long u0, final long u1,
                          final long l0, final long l1) {
        for (long a = a0; a <= a1; a++) {
            for (long u = u0; u <= u1; u++) {
                for (long l = l0; l <= l1; l++) {
                    if (!left.contains(new Cell(0, a, u, l))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private Cell first(final Spot least) {
        return new Cell(0, (long) Math.floor(least.across() / size), (long) Math.floor(least.up() / size),
                (long) Math.floor(least.along() / size));
    }

    /** The last cell a part reaches into: one it only touches the near face of is not taken. */
    private Cell last(final Spot most, final Cell least) {
        return new Cell(0, Math.max(least.across(), (long) Math.ceil(most.across() / size) - 1),
                Math.max(least.up(), (long) Math.ceil(most.up() / size) - 1),
                Math.max(least.along(), (long) Math.ceil(most.along() / size) - 1));
    }
}
