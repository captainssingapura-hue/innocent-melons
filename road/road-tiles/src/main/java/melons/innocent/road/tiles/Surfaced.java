package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A piece's surface as it is driven on: only where the ground is its own, and as high as it is there, gone over towards
 * another's where the two are as good as level; so that what is seen is what wheels meet. A length whose ground no
 * other road shares is one sheet from row to row; one whose ground another shares is cut into small squares, each
 * drawn if its middle, a side or a corner of it is the piece's own, or as good as, its corners as high as the surface
 * is there: so those of two roads, which do not lie one like the other, overlap where the one goes over into the
 * other, and leave no gap.
 *
 * @param shared the piece, with those it shares ground with
 */
record Surfaced(Shared shared) implements Scalar {

    /** How wide and long the squares are, at most, in centimetres. */
    private static final double SMALL = 50;
    /** How near its row's height the surface is to be, all across a row, for the row to be its own alone. */
    private static final double SAME = 0.5;

    void on(final Drawing laid) {
        final List<Row> rows = shared.piece().rows();
        for (int k = 1; k < rows.size(); k++) {
            final Row one = rows.get(k - 1);
            final Row other = rows.get(k);
            if (alone(one) && alone(other)) {
                laid.level(one, one.left() - Piece.LIP, one.edge() + Piece.LIP, one.up(), other,
                        other.left() - Piece.LIP, other.edge() + Piece.LIP, other.up(), 1);
            } else {
                squares(laid, one, other);
            }
        }
    }

    /** Whether all across {@code row} the ground is the piece's own, at the row's height. */
    private boolean alone(final Row row) {
        for (final double u : new double[] {row.left() - Piece.LIP, (row.left() + row.edge()) / 2,
            row.edge() + Piece.LIP}) {
            final double x = row.x(u);
            final double z = row.z(u);
            if (!shared.mine(x, z) || !(Math.abs(shared.level(x, z) - row.up()) < SAME)) {
                return false;
            }
        }
        return true;
    }

    private void squares(final Drawing laid, final Row one, final Row other) {
        final double length = Math.hypot(other.x() - one.x(), other.z() - one.z());
        final double wide = Math.max(one.edge() - one.left(), other.edge() - other.left()) + 2 * Piece.LIP;
        final int along = (int) Math.max(1, Math.ceil(length / SMALL));
        final int across = (int) Math.max(1, Math.ceil(wide / SMALL));
        Corner[] near = corners(laid, one, across);
        for (int i = 0; i < along; i++) {
            final Corner[] far = corners(laid, one.toward(other, (i + 1.0) / along), across);
            final Row middle = one.toward(other, (i + 0.5) / along);
            for (int j = 0; j < across; j++) {
                if (near[j].mine() || near[j + 1].mine() || far[j].mine() || far[j + 1].mine()
                        || mine(middle, j, across) || mine(middle, j + 0.5, across) || mine(middle, j + 1, across)) {
                    laid.sheet().face(near[j].at(), near[j + 1].at(), far[j + 1].at(), far[j].at(),
                            new Sheet.Point(0, 1, 0));
                }
            }
            near = far;
        }
    }

    /** Whether the ground is its own so many squares across a row of {@code across} of them. */
    private boolean mine(final Row row, final double squares, final int across) {
        final double u = u(row, squares / across);
        return shared.nearly(row.x(u), row.z(u));
    }

    /** A corner of squares: where it is, as high as the surface is there, and whether the ground there is its own. */
    private record Corner(Sheet.Point at, boolean mine) {
    }

    /** The corners across a row, lip to lip, {@code across} squares between them. */
    private Corner[] corners(final Drawing laid, final Row row, final int across) {
        final Corner[] corners = new Corner[across + 1];
        for (int j = 0; j <= across; j++) {
            final double u = u(row, (double) j / across);
            final double up = shared.level(row.x(u), row.z(u));
            corners[j] = new Corner(laid.at(row, u, Double.isNaN(up) ? row.up() : up), shared.nearly(row.x(u),
                    row.z(u)));
        }
        return corners;
    }

    /** So far across a row, its lip and all, from its left: where across it that is. */
    private double u(final Row row, final double part) {
        return row.left() - Piece.LIP + part * (row.edge() - row.left() + 2 * Piece.LIP);
    }
}
