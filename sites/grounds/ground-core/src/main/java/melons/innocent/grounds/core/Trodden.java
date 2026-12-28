package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What a land is covered with where it is stood on: at any spot of its surface the very cover its tile is drawn with
 * there, what is dug among it. What is dug is cut out of the one cell the spot is in alone. A tile's surface is had
 * from whoever has it already, as a land that is stood on does; else worked out when a spot of it is first asked
 * about, and kept while it goes on being asked about.
 */
public final class Trodden {

    /** How many tiles' surfaces are kept at most, and how many dug cells' covers. */
    private static final int KEPT = 9;
    private static final int CELLS = 64;

    private final Relief land;
    private final Stack stack;
    private final Tops tops;
    private final Map<Spot, List<Covered>> dug = Collections.synchronizedMap(new LinkedHashMap<>(16, 0.75f, true));

    /** A piece of a cell that is dug, and what covers it. */
    private record Covered(Cell.Part piece, Ground cover) {
    }

    /** The surface of each column of a land's tiles, in the column's own frame. */
    @FunctionalInterface
    public interface Tops {

        Surface of(Column column);
    }

    /** Those last asked for, each worked out when it is not among them. */
    private static final class Worked implements Tops {

        private final Map<Long, Surface> known = new LinkedHashMap<>(16, 0.75f, true);

        @Override
        public synchronized Surface of(final Column column) {
            final Surface top = known.computeIfAbsent((long) column.column() << 32 | column.row(), any -> column
                    .surface());
            if (known.size() > KEPT) {
                known.remove(known.keySet().iterator().next());
            }
            return top;
        }
    }

    /** That of {@code land}, as finely as its tiles are. */
    public Trodden(final Relief land) {
        this(land, new Worked());
    }

    /** The same, {@code tops} being whoever has its surfaces. */
    public Trodden(final Relief land, final Tops tops) {
        this.tops = tops;
        this.land = land;
        this.stack = new Stack(land);
    }

    /** What covers it so far across and along; nothing, beyond its edge. */
    public Optional<Ground> at(final double across, final double along) {
        final double x = across + land.side() / 2;
        final double z = along + land.deep() / 2;
        if (x < 0 || z < 0 || x > land.side() || z > land.deep()) {
            return Optional.empty();
        }
        final Column column = new Column(land, Math.min(stack.across() - 1, (int) (x / land.tile())), Math.min(stack
                .along() - 1, (int) (z / land.tile())));
        final Spot corner = column.corner();
        final Surface top = tops.of(column);
        return Optional.of(covered(top, new Covering(new Leaning(land, corner, top), corner.up()), across - corner
                .across(), along - corner.along()));
    }

    private Ground covered(final Surface top, final Covering covering, final double across, final double along) {
        final Lattice rows = top.lattice();
        final int column = Math.clamp((int) ((across - rows.across()) / rows.wide()), 0, rows.columns() - 2);
        final int row = Math.clamp((int) ((along - rows.along()) / rows.deep()), 0, rows.rows() - 2);
        final List<Spot> corners = covering.corners(column, row);
        final Ground cell = covering.cell(corners, covering.facings(corners));
        // what is left of the ground is covered as all of the cell is: only of what is dug is more to be known
        return dug(top, covering, column, row, cell).stream().filter(one -> over(one.piece().corners(), across, along))
                .findFirst().map(Covered::cover).orElse(cell);
    }

    /** The dug pieces of a cell: kept, for who goes about asks of the same one many times. */
    private List<Covered> dug(final Surface top, final Covering covering, final int column, final int row,
                              final Ground cell) {
        final Spot at = covering.faced().origin().plus(top.point(column, row));
        final List<Covered> kept = dug.get(at);
        if (kept != null) {
            return kept;
        }
        final boolean any = new Cell(top, column, row).pieces().stream().anyMatch(piece -> piece.dug().isPresent());
        final List<Covered> found = any ? new Seams(top).cell(column, row).stream().filter(piece -> piece.dug()
                .isPresent()).map(piece -> new Covered(piece, covering.piece(piece, covering.facings(piece), cell)))
                .toList() : List.of();
        dug.put(at, found);
        synchronized (dug) {
            if (dug.size() > CELLS) {
                dug.remove(dug.keySet().iterator().next());
            }
        }
        return found;
    }

    /** Whether a spot is over or under a flat piece with such {@code corners}, whichever way they go round it. */
    private boolean over(final List<Spot> corners, final double across, final double along) {
        boolean left = false;
        boolean right = false;
        for (int corner = 0; corner < corners.size(); corner++) {
            final Spot from = corners.get(corner);
            final Spot to = corners.get((corner + 1) % corners.size());
            final double side = (to.across() - from.across()) * (along - from.along()) - (to.along() - from.along())
                    * (across - from.across());
            left |= side > 0;
            right |= side < 0;
        }
        return !(left && right);
    }
}
