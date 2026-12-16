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

    /** How high over the ground a road is carried by a deck, and no longer by earth; and how deep the deck is. */
    public static final double DECKED = 300;
    public static final double DEEP = 120;

    /** How far out from its edges what carries it goes on as high as it is, under its barriers. */
    static final double LIP = Barrier.WIDE;
    /** How far out a bank runs for each unit down, and at least. */
    static final double BANK = 2;
    static final double VERGE = 100;
    /** A road lower than this is dug into the ground. */
    static final double DUG = 2;
    /** Two roads whose ways across turn from each other by more than this go opposite ways: the cosine of it. */
    private static final double OPPOSITE = -0.8;

    public Piece {
        rows = List.copyOf(rows);
        if (rows.size() < 2) {
            throw new IllegalArgumentException("a piece of road from one row to another");
        }
    }

    /**
     * A spot on it, or beside it.
     *
     * @param up     how high it is
     * @param within how far within the nearer of its edges; below nothing, outside it
     * @param length which of its lengths from row to row it is in, from 1
     */
    record Spot(double up, double within, int length) implements Scalar {
    }

    /** How high its surface is at a place on the map; not a number, where the road is not. */
    public double top(final double x, final double z) {
        final Spot spot = spot(x, z);
        return spot == null || spot.within() < 0 ? Double.NaN : spot.up();
    }

    /** The spot on it at a place on the map, or beside it, under its barrier or on its bank; null, where none is. */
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
                if (within >= -LIP) {
                    return new Spot(up, within, k);
                }
                final double down = -LIP - within;
                if (up > 0 && up <= DECKED && down < bank(up)) {
                    return new Spot(up * (1 - down / bank(up)), within, k);
                }
            }
            before = after;
        }
        return null;
    }

    /** How low the ground is at a place it is dug into, under its surface; not a number, where it is not. */
    double dug(final double x, final double z) {
        final Spot spot = spot(x, z);
        return spot != null && spot.within() >= -LIP && (roofed(spot.length()) || open(spot.length()))
                ? spot.up() - DEEP : Double.NaN;
    }

    /** Whether it goes back against the way the road at {@code row} does, as the other carriageway of a road. */
    boolean against(final Row row) {
        return rows.stream().anyMatch(own -> own.right().x() * row.right().x() + own.right().z() * row.right().z()
                < OPPOSITE);
    }

    /** How far out the bank of a road {@code up} high runs. */
    double bank(final double up) {
        return Math.max(VERGE, BANK * up);
    }

    /** Whether its {@code k}th length is in a tunnel; and dug into the ground, but open. */
    boolean roofed(final int k) {
        return rows.get(k - 1).roofed();
    }

    boolean open(final int k) {
        return !roofed(k) && Math.min(rows.get(k - 1).up(), rows.get(k).up()) < DUG;
    }

    /** How low and how high any of its surface is. */
    public double lowest() {
        return rows.stream().mapToDouble(Row::up).min().orElseThrow();
    }

    public double highest() {
        return rows.stream().mapToDouble(Row::up).max().orElseThrow();
    }
}
