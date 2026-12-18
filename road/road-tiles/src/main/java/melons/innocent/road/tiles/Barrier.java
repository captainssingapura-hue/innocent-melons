package melons.innocent.road.tiles;import hue.captains.singapura.tao.ontology.Scalar;

import melons.innocent.road.spec.BarrierType;
import melons.innocent.road.spec.CarrierType;

/**
 * A length of barrier along an edge of a road, straight from row to row, outside the edge, on what carries the road;
 * and with it, where the road is dug into the ground, the wall behind it, which is there though there be no barrier.
 *
 * @param one   the row it begins at
 * @param other the row it ends at
 * @param right whether it is along the right edge
 * @param on    what carries the road there
 * @param type  what it is
 * @param under how high it may come, at most: to the underside of a road that passes over there, where one does
 * @param floor how high the ground is behind it, where it is dug away together with another road's beside it; not
 *              a number, where it is not
 * @param apart and how far out from the road's edge that other road's is
 */
public record Barrier(Row one, Row other, boolean right, CarrierType on, BarrierType type,
                      double under, double floor, double apart) implements Scalar {

    /** How wide a barrier is, and how high one stands over the road: a concrete one, and a metal one. */
    public static final double WIDE = 30;
    public static final double HIGH = 90;
    public static final double RAIL = 75;

    /** Whether the ground behind it is dug away together with another road's beside it. */
    boolean shared() {
        return !Double.isNaN(floor);
    }

    /** How far across from a row's line its inner face is; and {@code out} further out than that. */
    double inner(final Row row) {
        return right ? row.edge() : row.left();
    }

    double across(final Row row, final double out) {
        return right ? row.edge() + out : row.left() - out;
    }

    /** Where its middle is, across the map. */
    public double x() {
        return (one.x(across(one, WIDE / 2)) + other.x(across(other, WIDE / 2))) / 2;
    }

    /** And along it. */
    public double z() {
        return (one.z(across(one, WIDE / 2)) + other.z(across(other, WIDE / 2))) / 2;
    }

    /** How high the road is there, at its middle; and at the lower of its ends. */
    public double up() {
        return (one.up() + other.up()) / 2;
    }

    public double low() {
        return Math.min(one.up(), other.up());
    }

    /** How high it stands, at the higher of its ends: where it is dug into the ground, its wall with it. */
    public double top() {
        final double up = Math.max(one.up(), other.up());
        return switch (on) {
            case EARTH, DECK -> up + switch (type) {
                case NONE -> 0;
                case RAIL -> RAIL;
                case CONCRETE -> HIGH;
            };
            case TRENCH, TUNNEL -> Math.max(wall(one), wall(other));
        };
    }

    /** How high the wall is at a row that holds the ground back behind it, where the road is dug into it. */
    double wall(final Row row) {
        final double ground = Double.isNaN(floor) ? 0 : floor;
        return Math.min(under, on == CarrierType.TUNNEL ? row.up() + Shared.INSIDE : Math.max(row.up(), ground) + HIGH);
    }

    /** How long it is. */
    public double along() {
        return Math.hypot(other.x(inner(other)) - one.x(inner(one)), other.z(inner(other)) - one.z(inner(one)));
    }

    /** Which way it runs, in degrees, from along the map toward across. */
    public double heading() {
        return Math.toDegrees(Math.atan2(other.x(inner(other)) - one.x(inner(one)),
                other.z(inner(other)) - one.z(inner(one))));
    }
}
