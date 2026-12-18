package melons.innocent.road.tiles;import hue.captains.singapura.tao.ontology.Scalar;

import melons.innocent.road.spec.BarrierType;
import melons.innocent.road.spec.CarrierType;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where a piece of road has barriers: all along its edges, unless it is said to have none, but where another road as
 * good as level with it goes on from the edge, unless that is one with traffic the other way; and where a road leaving
 * it or joining it runs beside it as one carriageway, however high either is there, until their edges part. Each ends
 * where that road begins, not at the row before, so that the one road's runs on into the other's.
 *
 * @param shared    it, with those it shares ground with
 * @param furnished what says what they are
 * @param beside    where roads leaving and joining others run beside them
 */
record Barriers(Shared shared, Furnished furnished, Beside beside) implements Scalar {

    /** Where out from a road's edge another is looked for: no further than two barriers take up between them. */
    private static final double[] OUT = {Barrier.WIDE, 2 * Barrier.WIDE};
    /** How near level with it that one is: no further than a car climbs. */
    private static final double LEVEL = 60;
    /** How much higher one is that passes over it. */
    private static final double OVER = 300;
    /** How near where another road begins a barrier ends, as a part of the way between two rows: halved so often. */
    private static final int HALVED = 9;
    /** Rows nearer than this are either side of a fork, where an edge steps across to the other road's: none there. */
    private static final double SHORT = 3 * Roads.STEP;

    List<Barrier> barriers() {
        final List<Barrier> barriers = new ArrayList<>();
        final List<Row> rows = shared.piece().rows();
        for (int k = 1; k < rows.size(); k++) {
            if (rows.get(k).s() - rows.get(k - 1).s() > SHORT) {
                along(k, false, barriers);
                along(k, true, barriers);
            }
        }
        return barriers;
    }

    private void along(final int k, final boolean right, final List<Barrier> barriers) {
        final Row one = shared.piece().rows().get(k - 1);
        final Row other = shared.piece().rows().get(k);
        final CarrierType on = shared.on(k);
        final BarrierType type = furnished.barrier(shared.piece().stretch().road(), one, other, on);
        if (type == BarrierType.NONE && !on.dug()) {
            return;
        }
        final boolean first = open(one, right);
        final boolean last = open(other, right);
        if (!first && !last) {
            barriers.add(barrier(one, other, right, on, type));
        } else if (first != last) {
            final Row met = met(one, other, right);
            final Barrier some = first ? barrier(met, other, right, on, type)
                    : barrier(one, met, right, on, type);
            if (some.along() > Barrier.WIDE) {
                barriers.add(some);
            }
        }
    }

    /**
     * One from {@code one} to {@code other}: what passes over its wall, and the ground behind that dug away with
     * another road's, if it is in a trench beside that one.
     */
    private Barrier barrier(final Row one, final Row other, final boolean right, final CarrierType on,
                            final BarrierType type) {
        final Row middle = one.toward(other, 0.5);
        final Optional<Shared.Sunk> sunk = on == CarrierType.TRENCH ? shared.sunk(middle, right) : Optional.empty();
        return new Barrier(one, other, right, on, type, under(one, other, right, on), sunk.map(beside -> Math.min(0,
                Math.max(middle.up(), beside.up()))).orElse(Double.NaN), sunk.map(Shared.Sunk::out).orElse(0.0));
    }

    /** How high the underside is of any road that passes over a wall there. */
    private double under(final Row one, final Row other, final boolean right, final CarrierType on) {
        double under = Double.POSITIVE_INFINITY;
        if (on.dug()) {
            for (final Row row : new Row[] {one, one.toward(other, 0.5), other}) {
                final double u = right ? row.edge() + Barrier.WIDE : row.left() - Barrier.WIDE;
                for (final Piece piece : shared.others()) {
                    final Piece.Spot spot = piece.spot(row.x(u), row.z(u));
                    if (spot != null && spot.within() >= -Piece.LIP && spot.up() > row.up() + OVER) {
                        under = Math.min(under, spot.up() - Piece.DEEP);
                    }
                }
            }
        }
        return under;
    }

    /** Where between two rows, the one open and the other not, that changes. */
    private Row met(final Row one, final Row other, final boolean right) {
        final boolean first = open(one, right);
        double from = 0;
        double to = 1;
        for (int k = 0; k < HALVED; k++) {
            final double middle = (from + to) / 2;
            if (open(one.toward(other, middle), right) == first) {
                from = middle;
            } else {
                to = middle;
            }
        }
        return one.toward(other, (from + to) / 2);
    }

    /**
     * Whether another road goes on from an edge of one: one leaving or joining it, running beside it there; or one as
     * good as level with it, and not against it.
     */
    private boolean open(final Row row, final boolean right) {
        if (beside.at(shared.piece().stretch().road(), row.s(), right ? Side.RIGHT : Side.LEFT).isPresent()) {
            return true;
        }
        for (final double out : OUT) {
            final double u = right ? row.edge() + out : row.left() - out;
            for (final Piece other : shared.others()) {
                if (!other.against(row) && Math.abs(other.top(row.x(u), row.z(u)) - row.up()) < LEVEL) {
                    return true;
                }
            }
        }
        return false;
    }
}
