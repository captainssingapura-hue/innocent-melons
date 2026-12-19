package melons.innocent.tenancies.core;

import melons.innocent.core.motion.Spot;
import melons.innocent.signs.lettering.Flat;

/**
 * A plane of a sign that lettering or a face is laid in, in the tenancy's own frame: where its middle is, which way
 * its right and its up are, and which way it faces, toward whoever reads it; so far {@code behind} it is so far the
 * other way.
 *
 * @param middle where a point of nothing across and up lies
 * @param right  the way across, of length one
 * @param up     the way up, of length one
 * @param out    the way it faces, of length one
 */
record Plane(Spot middle, Spot right, Spot up, Spot out) {

    /** The plane before a tenancy's front at {@code along}, read from the street. */
    Plane(final double across, final double high, final double along) {
        this(new Spot(across, high, along), new Spot(1, 0, 0), new Spot(0, 1, 0), new Spot(0, 0, -1));
    }

    /** Where {@code point} of the plane lies, {@code behind} so far behind it. */
    Spot at(final Flat point, final double behind) {
        return middle.plus(right.times(point.x())).plus(up.times(point.y())).minus(out.times(behind));
    }

    /** Which way {@code way}, said in the plane, is in the tenancy's frame. */
    Spot way(final Flat way) {
        return right.times(way.x()).plus(up.times(way.y()));
    }

    /** The same plane moved {@code by} to its right. */
    Plane aside(final double by) {
        return new Plane(middle.plus(right.times(by)), right, up, out);
    }

    /** The same plane moved {@code by} along its own facing. */
    Plane forward(final double by) {
        return new Plane(middle.plus(out.times(by)), right, up, out);
    }
}
