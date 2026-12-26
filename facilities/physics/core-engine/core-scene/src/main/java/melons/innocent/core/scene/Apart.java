package melons.innocent.core.scene;

import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * How far two boxes are apart, each turned any way: straight, between the nearest spots of the two, and nothing where
 * they touch or run into each other. It is exact, and so it is the same asked either way round, the same however the
 * two are turned and moved together, and never less for a box than for one that holds it. Those three are what a
 * search down a tree of boxes stands on.
 */
final class Apart {

    /** Whether the two are within {@code distance} of each other. */
    boolean within(final Place one, final Place other, final double distance) {
        final double middles = one.middle().minus(other.middle()).length();
        // no nearer than their middles less how far each reaches: told before anything is worked out
        if (middles - one.half().length() - other.half().length() > distance) {
            return false;
        }
        return between(one, other) <= distance;
    }

    /** How far the two are apart. */
    double between(final Place one, final Place other) {
        if (meet(one, other)) {
            return 0;
        }
        double least = Double.POSITIVE_INFINITY;
        final List<Spot> ones = one.corners();
        final List<Spot> others = other.corners();
        for (int corner = 0; corner < 8; corner++) {
            least = Math.min(least, Math.min(other.from(ones.get(corner)), one.from(others.get(corner))));
        }
        for (int edge = 0; edge < 12; edge++) {
            for (int across = 0; across < 12; across++) {
                least = Math.min(least, edges(ones.get(begins(edge)), ones.get(ends(edge)),
                        others.get(begins(across)), others.get(ends(across))));
            }
        }
        return least;
    }

    /** Whether the two touch or run into each other: there is no way along which they can be told apart. */
    private boolean meet(final Place one, final Place other) {
        final List<Spot> ones = ways(one);
        final List<Spot> others = ways(other);
        for (int way = 0; way < 3; way++) {
            if (parted(one, other, ones.get(way)) || parted(one, other, others.get(way))) {
                return false;
            }
        }
        for (final Spot first : ones) {
            for (final Spot second : others) {
                final Spot square = first.cross(second);
                // two edges that run the same way are told apart by a face, if at all
                if (square.length() > 1e-9 && parted(one, other, square.unit())) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean parted(final Place one, final Place other, final Spot way) {
        return Math.abs(one.middle().minus(other.middle()).dot(way)) > reach(one, way) + reach(other, way);
    }

    private double reach(final Place place, final Spot way) {
        final List<Spot> ways = ways(place);
        final Spot half = place.half();
        return Math.abs(ways.get(0).dot(way)) * half.across() + Math.abs(ways.get(1).dot(way)) * half.up()
                + Math.abs(ways.get(2).dot(way)) * half.along();
    }

    private List<Spot> ways(final Place place) {
        return List.of(place.stands().turned().turned(new Spot(1, 0, 0)),
                place.stands().turned().turned(new Spot(0, 1, 0)), place.stands().turned().turned(new Spot(0, 0, 1)));
    }

    /** The corner an edge begins at: four edges run each way, each from a corner that is the least that way. */
    private int begins(final int edge) {
        final int way = edge / 4;
        return (edge & 1) << (way + 1) % 3 | (edge >> 1 & 1) << (way + 2) % 3;
    }

    private int ends(final int edge) {
        return begins(edge) | 1 << edge / 4;
    }

    /** How far two straight edges are apart, one from {@code a} to {@code b}, the other {@code c} to {@code d}. */
    private double edges(final Spot a, final Spot b, final Spot c, final Spot d) {
        final Spot one = b.minus(a);
        final Spot other = d.minus(c);
        final Spot between = a.minus(c);
        final double ones = one.dot(one);
        final double others = other.dot(other);
        if (ones < 1e-12 || others < 1e-12) {
            // an edge of no length is a corner, and the corners are asked already
            return Double.POSITIVE_INFINITY;
        }
        final double both = one.dot(other);
        final double first = one.dot(between);
        final double second = other.dot(between);
        final double square = ones * others - both * both;
        final double along = square > 1e-9 * ones * others
                ? Math.clamp((both * second - first * others) / square, 0, 1) : 0;
        final double far = Math.clamp((both * along + second) / others, 0, 1);
        final double back = Math.clamp((both * far - first) / ones, 0, 1);
        return a.plus(one.times(back)).minus(c.plus(other.times(far))).length();
    }
}
