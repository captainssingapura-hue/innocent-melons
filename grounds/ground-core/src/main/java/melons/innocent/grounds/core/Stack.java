package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The tiles a relief is stacked in, worked out from the relief alone: in each column, a tile to every layer that has
 * any ground in it, from the lowest layer the map has up to the one its surface there reaches. Beside each other they
 * make the map wider, on each other they make it higher, and the one surface runs through them all.
 */
public record Stack(Relief relief) {

    /** How many tiles there are across the map, and along it. */
    public int across() {
        return (int) Math.round(relief.side() / relief.tile());
    }

    /** The lowest layer: as far down as holds the lowest of the land. */
    /** How many tiles it is along. */
    public int along() {
        return (int) Math.round(relief.deep() / relief.tile());
    }

    public int lowest() {
        return (int) Math.floor(-relief.basinDeep() / relief.tile() - 1e-9);
    }

    /** Where a tile's least corner, at its bottom, lies in the map. */
    public Spot corner(final TileAt at) {
        return new Spot(at.column() * relief.tile() - relief.side() / 2, at.layer() * relief.tile(),
                at.row() * relief.tile() - relief.deep() / 2);
    }

    /** The highest the land as nature left it is over a column, looked for at the points its tiles' surfaces have. */
    private double most(final int column, final int row) {
        final Spot corner = corner(new TileAt(column, row, 0));
        final int points = (int) Math.round(relief.tile() / relief.apart());
        double most = Double.NEGATIVE_INFINITY;
        for (int x = 0; x <= points; x++) {
            for (int z = 0; z <= points; z++) {
                most = Math.max(most, relief.natural(corner.across() + x * relief.tile() / points, corner.along()
                        + z * relief.tile() / points));
            }
        }
        return most;
    }

    /** Every tile of it. */
    public List<TileAt> tiles() {
        final List<TileAt> tiles = new ArrayList<>();
        for (int column = 0; column < across(); column++) {
            for (int row = 0; row < along(); row++) {
                final double most = most(column, row);
                for (int layer = lowest(); layer * relief.tile() < most - 1e-6; layer++) {
                    tiles.add(new TileAt(column, row, layer));
                }
            }
        }
        return tiles;
    }
}
