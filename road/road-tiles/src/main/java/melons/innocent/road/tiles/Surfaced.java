package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A piece's surface as it is driven on: only where the ground is its own, and as high as it is there, gone over towards
 * another's where the two are as good as level; so that what is seen is what wheels meet. A length whose ground no
 * other road shares is one sheet from row to row; one whose ground another shares is cut into small squares, each
 * drawn if its middle is the piece's own, its corners as high as the surface is there.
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
        for (int i = 0; i < along; i++) {
            final Row near = one.toward(other, (double) i / along);
            final Row far = one.toward(other, (i + 1.0) / along);
            final Row middle = one.toward(other, (i + 0.5) / along);
            for (int j = 0; j < across; j++) {
                final double centre = u(middle, (j + 0.5) / across);
                if (shared.mine(middle.x(centre), middle.z(centre))) {
                    laid.sheet().face(corner(laid, near, (double) j / across),
                            corner(laid, near, (j + 1.0) / across), corner(laid, far, (j + 1.0) / across),
                            corner(laid, far, (double) j / across), new Sheet.Point(0, 1, 0));
                }
            }
        }
    }

    /** A corner of a square, so far across a row from its left, and as high as the surface is there. */
    private Sheet.Point corner(final Drawing laid, final Row row, final double part) {
        final double u = u(row, part);
        final double up = shared.level(row.x(u), row.z(u));
        return laid.at(row, u, Double.isNaN(up) ? row.up() : up);
    }

    /** So far across a row, its lip and all, from its left: where across it that is. */
    private double u(final Row row, final double part) {
        return row.left() - Piece.LIP + part * (row.edge() - row.left() + 2 * Piece.LIP);
    }
}
