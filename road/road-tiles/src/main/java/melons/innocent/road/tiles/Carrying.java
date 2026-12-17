package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.CarrierType;

/**
 * What carries a piece of road where that is a deck: its sides and its underside, the wall the earth before it and
 * after it ends at, and piers wherever one may stand, each on a stem in the middle, clear of every road beneath.
 *
 * @param roads  the roads it is of
 * @param shared the piece, with those it shares ground with
 */
record Carrying(Roads roads, Shared shared) implements Scalar {

    /** How far apart piers are; how wide a stem is; how far either way one is moved to stand clear, and how much so. */
    private static final double SPAN = 3_000;
    private static final double STEM = 180;
    private static final double[] MOVED = {0, 400, -400, 800, -800, 1_200, -1_200};
    private static final double CLEAR = 150;
    /** A road lower than this ends at no wall to speak of. */
    private static final double LOW = 15;

    void on(final Drawing concrete) {
        final int lengths = shared.piece().rows().size() - 1;
        for (int k = 1; k <= lengths; k++) {
            final Row one = shared.piece().rows().get(k - 1);
            final Row other = shared.piece().rows().get(k);
            if (shared.on(k) == CarrierType.DECK) {
                deck(concrete, one, other);
            } else if (shared.on(k) == CarrierType.EARTH) {
                if (k == 1 ? ends(one, -1) : shared.on(k - 1) == CarrierType.DECK) {
                    abutment(concrete, one, -1);
                }
                if (k == lengths ? ends(other, 1) : shared.on(k + 1) == CarrierType.DECK) {
                    abutment(concrete, other, 1);
                }
            }
        }
        piers(concrete);
    }

    private void deck(final Drawing concrete, final Row one, final Row other) {
        final double lowOne = one.up() - Piece.DEEP;
        final double lowOther = other.up() - Piece.DEEP;
        concrete.wall(one, left(one), lowOne, one.up(), other, left(other), lowOther, other.up(), -1);
        concrete.wall(one, right(one), lowOne, one.up(), other, right(other), lowOther, other.up(), 1);
        concrete.level(one, left(one), right(one), lowOne, other, left(other), right(other), lowOther, -1);
    }

    /** Whether the earth under a road ends at a row its piece does: at a deck, or where the road does in the air. */
    private boolean ends(final Row row, final int way) {
        final double beyond = row.s() + way;
        final double length = roads.layout().lines().get(shared.piece().stretch().road()).road().length();
        return beyond < 0 || beyond > length ? row.up() > LOW : row.up() > Piece.DECKED;
    }

    /** The wall the earth under a road ends at, its banks with it. */
    private void abutment(final Drawing concrete, final Row row, final double on) {
        concrete.across(row, left(row), right(row), 0, row.up(), on);
        for (final boolean right : new boolean[] {false, true}) {
            final double out = (right ? 1 : -1) * shared.room(row, right);
            final double foot = Math.max(0, row.up() * (1 - Math.abs(out) / shared.piece().bank(row.up())));
            final double edge = right ? right(row) : left(row);
            concrete.sheet().face(concrete.at(row, edge, 0), concrete.at(row, edge + out, 0), concrete.at(row, edge
                    + out, foot), concrete.at(row, edge, row.up()), concrete.way(row, 0, 0, on));
        }
    }

    private void piers(final Drawing concrete) {
        final Stretch stretch = shared.piece().stretch();
        final double length = roads.layout().lines().get(stretch.road()).road().length();
        for (double s = Math.ceil(stretch.from() / SPAN) * SPAN; s < stretch.to(); s += SPAN) {
            for (final double moved : MOVED) {
                final Row row = roads.row(stretch.road(), Math.clamp(s + moved, 0, length));
                final double middle = (row.left() + row.edge()) / 2;
                if (row.up() > Piece.DECKED && stands(row.x(middle), row.z(middle), row.up())) {
                    stem(concrete, row, middle);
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

    private void stem(final Drawing concrete, final Row row, final double middle) {
        final double half = STEM / 2;
        final double top = row.up() - Piece.DEEP;
        final double[][] round = {{-half, -half}, {half, -half}, {half, half}, {-half, half}};
        for (int k = 0; k < round.length; k++) {
            final double[] a = round[k];
            final double[] b = round[(k + 1) % round.length];
            concrete.sheet().face(concrete.at(row, middle + a[0], a[1], top),
                    concrete.at(row, middle + b[0], b[1], top),
                    concrete.at(row, middle + b[0], b[1], 0), concrete.at(row, middle + a[0], a[1], 0),
                    concrete.way(row, a[0] + b[0], 0, a[1] + b[1]));
        }
    }

    /** How far across from a row's line what carries it goes, out under its barriers. */
    private double left(final Row row) {
        return row.left() - Piece.LIP;
    }

    private double right(final Row row) {
        return row.edge() + Piece.LIP;
    }
}
