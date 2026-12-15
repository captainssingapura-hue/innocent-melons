package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A length of parapet along an edge of a road that stands over the ground, straight from row to row, outside the
 * edge, on what carries the road.
 *
 * @param one   the row it begins at
 * @param other the row it ends at
 * @param right whether it is along the right edge
 */
public record Parapet(Row one, Row other, boolean right) implements Scalar {

    /** How high it stands over the road, and how wide it is, in centimetres. */
    public static final double HIGH = 90;
    public static final double WIDE = 30;
    /** A road lower than this has none. */
    static final double LEAST = 60;

    /** How far across from a row's line its inner face is; its outer one. */
    double inner(final Row row) {
        return right ? row.edge() : row.left();
    }

    double outer(final Row row) {
        return right ? row.edge() + WIDE : row.left() - WIDE;
    }

    /** Where its middle is, across the map. */
    public double x() {
        return (one.x((inner(one) + outer(one)) / 2) + other.x((inner(other) + outer(other)) / 2)) / 2;
    }

    /** And along it. */
    public double z() {
        return (one.z((inner(one) + outer(one)) / 2) + other.z((inner(other) + outer(other)) / 2)) / 2;
    }

    /** How high the road is there. */
    public double up() {
        return (one.up() + other.up()) / 2;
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

    void on(final Sheet sheet, final Key tile) {
        final double way = right ? 1 : -1;
        final Sheet.Point out = new Sheet.Point(way * one.right().x(), 0, way * one.right().z());
        final Sheet.Point in = new Sheet.Point(-out.x(), 0, -out.z());
        sheet.face(at(tile, one, inner(one), 0), at(tile, other, inner(other), 0), at(tile, other, inner(other), HIGH),
                at(tile, one, inner(one), HIGH), in);
        sheet.face(at(tile, one, outer(one), 0), at(tile, other, outer(other), 0),
                at(tile, other, outer(other), HIGH), at(tile, one, outer(one), HIGH), out);
        sheet.face(at(tile, one, inner(one), HIGH), at(tile, other, inner(other), HIGH), at(tile, other, outer(other),
                HIGH), at(tile, one, outer(one), HIGH), new Sheet.Point(0, 1, 0));
        for (final Row end : new Row[] {one, other}) {
            final double on = end == one ? -1 : 1;
            sheet.face(at(tile, end, inner(end), 0), at(tile, end, outer(end), 0), at(tile, end, outer(end), HIGH),
                    at(tile, end, inner(end), HIGH), new Sheet.Point(-on * end.right().z(), 0, on * end.right().x()));
        }
    }

    private Sheet.Point at(final Key tile, final Row row, final double u, final double over) {
        return new Sheet.Point(row.x(u) - tile.x(), row.up() + over, row.z(u) - tile.z());
    }
}
