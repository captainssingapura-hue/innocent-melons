package melons.innocent.singapore.navigator;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.tiles.Row;

import java.util.List;

/**
 * A length of a road, ready to be drawn: rows across it, and the box round them. In centimetres.
 *
 * @param road which road, by name
 * @param lies how it lies
 * @param rows straight across it, one after another, the first being the last of the length before
 * @param box  the furthest west, east, south and north of it
 */
record Length(String road, Lies lies, List<Row> rows, Box box) implements Scalar {

    /** How a road lies: in a tunnel, in a trench, on the ground or on the bank it is raised by, or on a flyover. */
    enum Lies {
        TUNNEL, TRENCH, GROUND, FLYOVER
    }

    /** How much higher one flyover is than another for it to be drawn over it. */
    private static final double STOREY = 350;

    /** A box over the map. */
    record Box(double west, double east, double south, double north) implements Scalar {

        /** Whether any of it is within {@code reach} of a place. */
        boolean near(final double x, final double z, final double reach) {
            return x > west - reach && x < east + reach && z > south - reach && z < north + reach;
        }
    }

    Length {
        rows = List.copyOf(rows);
    }

    /** {@code rows} of {@code road}, which lies so. */
    Length(final String road, final Lies lies, final List<Row> rows) {
        this(road, lies, rows, new Box(
                rows.stream().mapToDouble(row -> Math.min(row.x(row.left()), row.x(row.edge()))).min().orElseThrow(),
                rows.stream().mapToDouble(row -> Math.max(row.x(row.left()), row.x(row.edge()))).max().orElseThrow(),
                rows.stream().mapToDouble(row -> Math.min(row.z(row.left()), row.z(row.edge()))).min().orElseThrow(),
                rows.stream().mapToDouble(row -> Math.max(row.z(row.left()), row.z(row.edge()))).max().orElseThrow()));
    }

    /** Whether it is an expressway's, and not a slip road's. */
    boolean main() {
        return !road.startsWith("slip ");
    }

    /** Which it is drawn over: whatever is of a lower layer. */
    int layer() {
        final double high = rows.stream().mapToDouble(Row::up).max().orElseThrow();
        return lies == Lies.FLYOVER ? lies.ordinal() + (int) (high / STOREY) : lies.ordinal();
    }
}
