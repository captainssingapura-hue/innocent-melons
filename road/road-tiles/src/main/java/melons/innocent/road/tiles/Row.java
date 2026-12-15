package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A road straight across at one place along it, its surface level from edge to edge. In centimetres.
 *
 * @param s     how far along the road
 * @param x     where its line is, across the map
 * @param z     and along it
 * @param up    how high its surface is
 * @param right which way is across it to the right: across the map and along it, one long
 * @param left  how far its left edge is from its line, below nothing to the left of it
 * @param edge  how far its right edge is
 * @param roofed whether the road goes on from it in a tunnel
 * @param lines where a line is painted on it, across from its line, from the right: along the edges of its lanes
 */
public record Row(double s, double x, double z, double up, Way right, double left, double edge, boolean roofed,
                  List<Double> lines)
        implements Scalar {

    /** A way over the map, one long. */
    public record Way(double x, double z) implements Scalar {
    }

    public Row {
        lines = List.copyOf(lines);
    }

    /** Where {@code u} across from its line is: across the map. */
    public double x(final double u) {
        return x + u * right.x();
    }

    /** And along it. */
    public double z(final double u) {
        return z + u * right.z();
    }

    /** The row {@code on} of the way from it to {@code other}, as the surface runs between the two. */
    Row toward(final Row other, final double on) {
        final double off = 1 - on;
        return new Row(s * off + other.s * on, x * off + other.x * on, z * off + other.z * on, up * off + other.up * on,
                new Way(right.x() * off + other.right.x() * on, right.z() * off + other.right.z() * on),
                left * off + other.left * on, edge * off + other.edge * on, roofed, List.of());
    }

    /** How far on from it a place is, the way the road goes. */
    double ahead(final double px, final double pz) {
        return (pz - z) * right.x() - (px - x) * right.z();
    }

    /** How far across from its line a place is. */
    double across(final double px, final double pz) {
        return (px - x) * right.x() + (pz - z) * right.z();
    }
}
