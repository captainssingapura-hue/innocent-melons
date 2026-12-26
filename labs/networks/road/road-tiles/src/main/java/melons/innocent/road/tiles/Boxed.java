package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;

/**
 * The concrete box round a piece of road in a tunnel, but for its walls, which stand where its barriers do: its
 * ceiling, with lamps in two rows along it, and its mouths.
 *
 * @param roads the roads it is of
 * @param piece it
 */
record Boxed(Roads roads, Piece piece) implements Scalar {

    /** A lamp: how long and how wide, how far under the ceiling, and how far in from the road's edge. */
    private static final double LONG = 160;
    private static final double WIDE = 30;
    private static final double UNDER = 4;
    private static final double IN = 120;

    void on(final Drawing concrete, final Drawing lamps) {
        for (int k = 1; k < piece.rows().size(); k++) {
            if (piece.roofed(k)) {
                final Row one = piece.rows().get(k - 1);
                final Row other = piece.rows().get(k);
                concrete.level(one, one.left() - Piece.LIP, one.edge() + Piece.LIP, one.up() + Shared.INSIDE, other,
                        other.left() - Piece.LIP, other.edge() + Piece.LIP, other.up() + Shared.INSIDE, -1);
                if (other.s() - one.s() > LONG) {
                    lamp(lamps, one, other, one.left() + IN);
                    lamp(lamps, one, other, one.edge() - IN);
                }
            }
        }
        portals().forEach(portal -> portal.on(concrete));
    }

    private void lamp(final Drawing lamps, final Row one, final Row other, final double u) {
        final double slope = (other.up() - one.up()) / (other.s() - one.s());
        final double up = one.up() + Shared.INSIDE - UNDER;
        lamps.sheet().face(lamps.at(one, u - WIDE / 2, 0, up), lamps.at(one, u + WIDE / 2, 0, up),
                lamps.at(one, u + WIDE / 2, LONG, up + slope * LONG), lamps.at(one, u - WIDE / 2, LONG, up + slope
                        * LONG), new Sheet.Point(0, -1, 0));
    }

    /** The mouths of tunnels along it: where a length in one comes after one that is not, or before it. */
    List<Portal> portals() {
        final List<Portal> portals = new ArrayList<>();
        final List<Row> rows = piece.rows();
        for (int k = 1; k < rows.size(); k++) {
            if (piece.roofed(k)) {
                if (k == 1 ? open(rows.getFirst().s() - 1) : !piece.roofed(k - 1)) {
                    portals.add(new Portal(rows.get(k - 1), true));
                }
                if (k == rows.size() - 1 ? open(rows.getLast().s() + 1) : !piece.roofed(k + 1)) {
                    portals.add(new Portal(rows.get(k), false));
                }
            }
        }
        return portals;
    }

    /** Whether the road goes on there, and in no tunnel. */
    private boolean open(final double s) {
        final String road = piece.stretch().road();
        return s >= 0 && s <= roads.layout().lines().get(road).road().length() && !roads.row(road, s).roofed();
    }
}
