package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * The mouth of a tunnel: the concrete over the way in, from its ceiling up out of the ground, as high again as a
 * barrier there.
 *
 * @param row  where along the road it is
 * @param into whether the road goes into the tunnel there, and not out of it
 */
public record Portal(Row row, boolean into) implements Scalar {

    /** How thick it is. */
    public static final double THICK = 40;

    /** How far across from the road's line it goes either way: over the walls beside it. */
    double left() {
        return row.left() - 2 * Barrier.WIDE;
    }

    double right() {
        return row.edge() + 2 * Barrier.WIDE;
    }

    /** Where its middle is, across the map; and along it. */
    public double x() {
        return row.x((left() + right()) / 2);
    }

    public double z() {
        return row.z((left() + right()) / 2);
    }

    /** How wide it is. */
    public double wide() {
        return right() - left();
    }

    /** Which way the road goes there, in degrees. */
    public double heading() {
        return Math.toDegrees(Math.atan2(-row.right().z(), row.right().x()));
    }

    /** How low it comes, and how high it goes. */
    public double low() {
        return row.up() + Shared.INSIDE;
    }

    public double high() {
        return Barrier.HIGH;
    }

    void on(final Drawing concrete) {
        final double way = into ? -1 : 1;
        concrete.across(row, left(), right(), low(), high(), way);
        final double back = -way * THICK;
        concrete.sheet().face(concrete.at(row, left(), back, 0), concrete.at(row, right(), back, 0),
                concrete.at(row, right(), back, high()), concrete.at(row, left(), back, high()),
                concrete.way(row, 0, 0, -way));
        concrete.sheet().face(concrete.at(row, left(), high()), concrete.at(row, right(), high()),
                concrete.at(row, right(), back, high()), concrete.at(row, left(), back, high()),
                new Sheet.Point(0, 1, 0));
        for (final double u : new double[] {left(), right()}) {
            concrete.sheet().face(concrete.at(row, u, 0), concrete.at(row, u, back, 0), concrete.at(row, u, back,
                    high()), concrete.at(row, u, high()), concrete.way(row, u - (left() + right()) / 2, 0, 0));
        }
    }
}
