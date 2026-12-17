package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.CarrierType;

/**
 * The earth made up under a low piece of road, as far as it is seen: a bank down to the ground along each edge, and
 * where another road leaves it no room, a concrete wall that cuts it off.
 *
 * @param shared the piece, with those it shares ground with
 */
record Banked(Shared shared) implements Scalar {

    void on(final Drawing earth, final Drawing concrete) {
        for (final boolean right : new boolean[] {false, true}) {
            for (int k = 1; k < shared.piece().rows().size(); k++) {
                if (shared.on(k) == CarrierType.EARTH) {
                    bank(earth, concrete, k, right);
                }
            }
        }
    }

    private void bank(final Drawing earth, final Drawing concrete, final int k, final boolean right) {
        final Row one = shared.piece().rows().get(k - 1);
        final Row other = shared.piece().rows().get(k);
        final double way = right ? 1 : -1;
        final double runOne = shared.room(one, right);
        final double runOther = shared.room(other, right);
        final double a = edge(one, right);
        final double b = edge(other, right);
        final double footOne = foot(one, runOne);
        final double footOther = foot(other, runOther);
        if (runOne > 0 || runOther > 0) {
            earth.sheet().face(earth.at(one, a, one.up()), earth.at(other, b, other.up()),
                    earth.at(other, b + way * runOther, footOther), earth.at(one, a + way * runOne, footOne),
                    new Sheet.Point(0, 1, 0));
        }
        if (footOne > 0 || footOther > 0) {
            concrete.wall(one, a + way * runOne, 0, footOne, other, b + way * runOther, 0, footOther, way);
        }
    }

    private double edge(final Row row, final boolean right) {
        return right ? row.edge() + Piece.LIP : row.left() - Piece.LIP;
    }

    /** How high a bank still is where it stops. */
    private double foot(final Row row, final double run) {
        return Math.max(0, row.up() * (1 - run / shared.piece().bank(row.up())));
    }
}
