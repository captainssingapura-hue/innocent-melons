package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A piece of a road, as rows across it one after another, its surface running straight from each to the next.
 *
 * @param stretch which it is
 * @param rows    them, two or more, in order along the road
 */
public record Piece(Stretch stretch, List<Row> rows) implements Scalar {

    /** How high over the ground a road is carried by a deck, and no longer by walls; and how deep the deck is. */
    public static final double DECKED = 300;
    public static final double DEEP = 120;

    /** How wide the verge is that goes down to the ground beside a road that lies on it, and how high such a one is. */
    static final double VERGE = 100;
    static final double LOW = 15;
    /** How far out from its edges a road that is not so low goes on, under its parapets. */
    static final double LIP = Parapet.WIDE;

    public Piece {
        rows = List.copyOf(rows);
        if (rows.size() < 2) {
            throw new IllegalArgumentException("a piece of road from one row to another");
        }
    }

    /**
     * A spot on it, or just off it: how high, and how far within the nearer of its edges; below nothing, outside it.
     */
    record Spot(double up, double within) implements Scalar {
    }

    /** How high its surface is at a place on the map; not a number, where the road is not. */
    public double top(final double x, final double z) {
        final Spot spot = spot(x, z);
        return spot == null || spot.within() < 0 ? Double.NaN : spot.up();
    }

    /** The spot on it at a place on the map, or beside it on its verge or under its parapet; null, where neither is. */
    Spot spot(final double x, final double z) {
        double before = rows.getFirst().ahead(x, z);
        for (int k = 1; k < rows.size(); k++) {
            final double after = rows.get(k).ahead(x, z);
            if (before >= 0 && after <= 0) {
                final double on = before == after ? 0 : before / (before - after);
                final Row one = rows.get(k - 1);
                final Row other = rows.get(k);
                final double across = one.across(x, z) * (1 - on) + other.across(x, z) * on;
                final double within = Math.min(across - one.left() * (1 - on) - other.left() * on,
                        one.edge() * (1 - on) + other.edge() * on - across);
                final double up = one.up() * (1 - on) + other.up() * on;
                if (within >= 0) {
                    return new Spot(up, within);
                }
                if (up < LOW && within > -VERGE) {
                    return new Spot(up * (1 + within / VERGE), within);
                }
                if (up >= LOW && within >= -LIP) {
                    return new Spot(up, within);
                }
            }
            before = after;
        }
        return null;
    }

    /** How low and how high any of its surface is. */
    public double lowest() {
        return rows.stream().mapToDouble(Row::up).min().orElseThrow();
    }

    public double highest() {
        return rows.stream().mapToDouble(Row::up).max().orElseThrow();
    }
}
