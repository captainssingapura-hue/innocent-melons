package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a piece of road has parapets: along its edges wherever it is over the ground, but where another road, as good
 * as level with it, goes on from the edge. Each ends where that road begins, not at the row before, so that the one
 * road's parapet runs on into the other's.
 *
 * @param shared it, with those it shares ground with
 */
record Walled(Shared shared) implements Scalar {

    /** Where out from a road's edge another is looked for: no further than two parapets take up between them. */
    private static final double[] OUT = {Parapet.WIDE, 2 * Parapet.WIDE};
    /** How near level with it that one is: no further than a car climbs. */
    private static final double LEVEL = 60;
    /** How near where another road begins a parapet ends, as a part of the way between two rows: halved so often. */
    private static final int HALVED = 9;
    /** Rows nearer than this are either side of a fork, where an edge steps across to the other road's: none there. */
    private static final double SHORT = 1;

    List<Parapet> parapets() {
        final List<Parapet> parapets = new ArrayList<>();
        final List<Row> rows = shared.piece().rows();
        for (int k = 1; k < rows.size(); k++) {
            final boolean step = rows.get(k).s() - rows.get(k - 1).s() < SHORT;
            if (!step && Math.min(rows.get(k - 1).up(), rows.get(k).up()) > Parapet.LEAST) {
                along(rows.get(k - 1), rows.get(k), false, parapets);
                along(rows.get(k - 1), rows.get(k), true, parapets);
            }
        }
        return parapets;
    }

    private void along(final Row one, final Row other, final boolean right, final List<Parapet> parapets) {
        final boolean first = open(one, right);
        final boolean last = open(other, right);
        if (!first && !last) {
            parapets.add(new Parapet(one, other, right));
        } else if (first != last) {
            final Row met = met(one, other, right);
            final Parapet some = first ? new Parapet(met, other, right) : new Parapet(one, met, right);
            if (some.along() > Parapet.WIDE) {
                parapets.add(some);
            }
        }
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

    /** Whether another road goes on from an edge of one, as good as level with it. */
    private boolean open(final Row row, final boolean right) {
        for (final double out : OUT) {
            final double u = right ? row.edge() + out : row.left() - out;
            for (final Piece other : shared.others()) {
                if (Math.abs(other.top(row.x(u), row.z(u)) - row.up()) < LEVEL) {
                    return true;
                }
            }
        }
        return false;
    }
}
