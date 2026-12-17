package melons.innocent.road.tiles;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Level ground round a network's roads, cut open wherever one of them runs in a trench: the tiles with such a hole in
 * them each a sheet of its own, and all the rest one. Worked out once.
 */
public final class Ground {

    /** How far past a trench's edges it is cut open: into the middle of the walls that stand there. */
    private static final double PAST = Piece.LIP + Barrier.WIDE / 2;

    private final Map<Key, Cut> cuts = new TreeMap<>(Comparator.comparingInt(Key::along).thenComparingInt(Key::across));
    private final double reach;

    /** The ground round {@code roads}, as far as {@code reach} from the middle of the map each way. */
    public Ground(final Roads roads, final double reach) {
        this.reach = Math.ceil(reach / Key.SIDE) * Key.SIDE;
        for (final Key tile : roads.tiles()) {
            for (final Stretch stretch : roads.in(tile)) {
                final Piece piece = roads.piece(stretch);
                final Shared shared = roads.shared(stretch);
                for (int k = 1; k < piece.rows().size(); k++) {
                    if (piece.open(k)) {
                        opened(shared, piece.rows().get(k - 1), piece.rows().get(k));
                    }
                }
            }
        }
    }

    /** Open from row to row, and half way to another road dug into the ground beside it, which opens the rest. */
    private void opened(final Shared shared, final Row one, final Row other) {
        final Row middle = one.toward(other, 0.5);
        final double left = PAST + shared.sunk(middle, false).map(sunk -> sunk.out() / 2).orElse(0.0);
        final double right = PAST + shared.sunk(middle, true).map(sunk -> sunk.out() / 2).orElse(0.0);
        final double[][] hole = {place(one, one.left() - left), place(one, one.edge() + right), place(other,
                other.edge() + right), place(other, other.left() - left)};
        final Set<Key> over = new HashSet<>();
        for (final double[] corner : hole) {
            over.add(new Key(corner[0], corner[1]));
        }
        final int across0 = over.stream().mapToInt(Key::across).min().orElseThrow();
        final int across1 = over.stream().mapToInt(Key::across).max().orElseThrow();
        final int along0 = over.stream().mapToInt(Key::along).min().orElseThrow();
        final int along1 = over.stream().mapToInt(Key::along).max().orElseThrow();
        for (int i = across0; i <= across1; i++) {
            for (int j = along0; j <= along1; j++) {
                final Key tile = new Key(i, j);
                cuts.computeIfAbsent(tile, key -> new Cut(key.x(), key.z(), key.x() + Key.SIDE, key.z() + Key.SIDE))
                        .out(hole);
            }
        }
    }

    private double[] place(final Row row, final double u) {
        return new double[] {row.x(u), row.z(u)};
    }

    /** The tiles with a hole in them. */
    public List<Key> open() {
        return List.copyOf(cuts.keySet());
    }

    /** What is left of one of them, in its own frame. */
    public Sheet sheet(final Key tile) {
        final Sheet sheet = new Sheet();
        for (final double[][] piece : cuts.get(tile).pieces()) {
            final List<Sheet.Point> corners = new ArrayList<>();
            for (final double[] corner : piece) {
                corners.add(new Sheet.Point(corner[0] - tile.x(), 0, corner[1] - tile.z()));
            }
            sheet.fan(corners, new Sheet.Point(0, 1, 0));
        }
        return sheet;
    }

    /** All the ground but those tiles, in the map's frame: in strips from one to the next. */
    public Sheet rest() {
        final Sheet sheet = new Sheet();
        double from = -reach;
        double along = Double.NaN;
        double across = -reach;
        for (final Key tile : cuts.keySet()) {
            if (tile.z() != along) {
                strip(sheet, across, Double.isNaN(along) ? from : along, reach, from);
                strip(sheet, -reach, from, reach, tile.z());
                along = tile.z();
                from = along + Key.SIDE;
                across = -reach;
            }
            strip(sheet, across, along, tile.x(), from);
            across = tile.x() + Key.SIDE;
        }
        strip(sheet, across, Double.isNaN(along) ? from : along, reach, from);
        strip(sheet, -reach, from, reach, reach);
        return sheet;
    }

    private void strip(final Sheet sheet, final double x0, final double z0, final double x1, final double z1) {
        if (x1 > x0 && z1 > z0) {
            sheet.fan(List.of(new Sheet.Point(x0, 0, z0), new Sheet.Point(x1, 0, z0), new Sheet.Point(x1, 0, z1),
                    new Sheet.Point(x0, 0, z1)), new Sheet.Point(0, 1, 0));
        }
    }
}
