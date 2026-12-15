package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What carries a piece of road: walls down to the ground along its edges while it is low; a deck once it is high, on
 * piers wherever one may stand, each on a stem in the middle, clear of every road beneath.
 *
 * @param roads the roads it is of
 * @param piece it
 */
record Carrying(Roads roads, Piece piece) implements Scalar {

    /** Lower than this, nothing is seen to carry it, in centimetres. */
    private static final double LOW = Piece.LOW;
    /** How far apart piers are; how wide a stem is; how far either way one is moved to stand clear, and how much so. */
    private static final double SPAN = 3_000;
    private static final double STEM = 180;
    private static final double[] MOVED = {0, 400, -400, 800, -800, 1_200, -1_200};
    private static final double CLEAR = 150;

    void on(final Sheet sheet, final Key tile) {
        for (int k = 1; k < piece.rows().size(); k++) {
            final Row one = piece.rows().get(k - 1);
            final Row other = piece.rows().get(k);
            if (Math.max(one.up(), other.up()) > LOW) {
                final boolean deck = decked(one, other);
                side(sheet, tile, one, other, deck, -1);
                side(sheet, tile, one, other, deck, 1);
                if (deck) {
                    sheet.face(under(tile, one, left(one)), under(tile, one, edge(one)),
                            under(tile, other, edge(other)), under(tile, other, left(other)),
                            new Sheet.Point(0, -1, 0));
                }
                ends(sheet, tile, one, deck, k == 1 ? one.s() - 1 : piece.rows().get(k - 2).s(), -1);
                ends(sheet, tile, other, deck, k == piece.rows().size() - 1 ? other.s() + 1
                        : piece.rows().get(k + 1).s(), 1);
            }
        }
        piers(sheet, tile);
    }

    private boolean decked(final Row one, final Row other) {
        return Math.min(one.up(), other.up()) > Piece.DECKED;
    }

    /** Its side between two rows: the deck's edge, or the wall. */
    private void side(final Sheet sheet, final Key tile, final Row one, final Row other, final boolean deck,
                      final int way) {
        final double a = way < 0 ? left(one) : edge(one);
        final double b = way < 0 ? left(other) : edge(other);
        sheet.face(at(tile, one, a, one.up()), at(tile, other, b, other.up()), at(tile, other, b, foot(other, deck)),
                at(tile, one, a, foot(one, deck)), new Sheet.Point(way * one.right().x(), 0, way * one.right().z()));
    }

    /** The wall's end where a deck goes on from it: under the deck, facing on along the road. */
    private void ends(final Sheet sheet, final Key tile, final Row row, final boolean deck, final double beyond,
                      final int way) {
        if (deck || row.up() <= Piece.DECKED) {
            return;
        }
        final double length = roads.layout().lines().get(piece.stretch().road()).road().length();
        if (beyond < 0 || beyond > length || roads.row(piece.stretch().road(), beyond).up() > Piece.DECKED) {
            sheet.face(at(tile, row, left(row), row.up()), at(tile, row, edge(row), row.up()),
                    at(tile, row, edge(row), 0), at(tile, row, left(row), 0),
                    new Sheet.Point(-way * row.right().z(), 0, way * row.right().x()));
        }
    }

    private void piers(final Sheet sheet, final Key tile) {
        final String road = piece.stretch().road();
        final double length = roads.layout().lines().get(road).road().length();
        for (double s = Math.ceil(piece.stretch().from() / SPAN) * SPAN; s < piece.stretch().to(); s += SPAN) {
            for (final double moved : MOVED) {
                final Row row = roads.row(road, Math.clamp(s + moved, 0, length));
                final double middle = (row.left() + row.edge()) / 2;
                if (row.up() > Piece.DECKED && stands(row.x(middle), row.z(middle), row.up())) {
                    stem(sheet, tile, row, middle);
                    break;
                }
            }
        }
    }

    /** Whether a pier may stand at a place under a road {@code up} high: in no lower road's way. */
    private boolean stands(final double x, final double z, final double up) {
        final double reach = STEM / 2 + CLEAR;
        for (final Stretch stretch : roads.near(x, z, reach)) {
            final Piece other = roads.piece(stretch);
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    if (other.top(x + i * reach, z + j * reach) < up - Piece.DEEP) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void stem(final Sheet sheet, final Key tile, final Row row, final double middle) {
        final double half = STEM / 2;
        final double top = row.up() - Piece.DEEP;
        final double[][] round = {{-half, -half}, {half, -half}, {half, half}, {-half, half}};
        for (int k = 0; k < round.length; k++) {
            final double[] a = round[k];
            final double[] b = round[(k + 1) % round.length];
            final Sheet.Point one = on(tile, row, middle + a[0], a[1], top);
            final Sheet.Point other = on(tile, row, middle + b[0], b[1], top);
            final Sheet.Point centre = on(tile, row, middle, 0, top);
            final Sheet.Point out = new Sheet.Point((one.x() + other.x()) / 2 - centre.x(), 0,
                    (one.z() + other.z()) / 2 - centre.z());
            sheet.face(one, other, new Sheet.Point(other.x(), 0, other.z()), new Sheet.Point(one.x(), 0, one.z()), out);
        }
    }

    /** How far across from a row's line what carries it goes, out under its parapets. */
    private double left(final Row row) {
        return row.left() - Piece.LIP;
    }

    private double edge(final Row row) {
        return row.edge() + Piece.LIP;
    }

    private double foot(final Row row, final boolean deck) {
        return deck ? row.up() - Piece.DEEP : 0;
    }

    private Sheet.Point under(final Key tile, final Row row, final double u) {
        return at(tile, row, u, row.up() - Piece.DEEP);
    }

    private Sheet.Point at(final Key tile, final Row row, final double u, final double up) {
        return new Sheet.Point(row.x(u) - tile.x(), up, row.z(u) - tile.z());
    }

    /** {@code u} across from a row's line and {@code ahead} on from it. */
    private Sheet.Point on(final Key tile, final Row row, final double u, final double ahead, final double up) {
        return new Sheet.Point(row.x(u) - row.right().z() * ahead - tile.x(), up,
                row.z(u) + row.right().x() * ahead - tile.z());
    }
}
