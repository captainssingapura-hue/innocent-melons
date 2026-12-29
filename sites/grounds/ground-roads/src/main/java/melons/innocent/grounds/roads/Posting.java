package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * The posts of what stands beyond an edge of a part of a road: counted from where the section begins, and one where the
 * part begins and ends besides.
 *
 * @param beside where they stand
 * @param begins how far along the section the part begins
 * @param apart  how far apart they are
 */
record Posting(Beside beside, double begins, double apart) {

    /** A post nearer the part's end than this does for that too. */
    private static final double BY = 50;

    /** How far along the part each is. */
    List<Double> places() {
        final double length = beside.top().along().getLast();
        final List<Double> places = new ArrayList<>();
        for (double s = Math.ceil(begins / apart) * apart - begins; s <= length; s += apart) {
            places.add(s);
        }
        if (places.isEmpty() || places.getFirst() > BY) {
            places.addFirst(0.0);
        }
        if (places.getLast() < length - BY) {
            places.add(length);
        }
        return places;
    }

    /**
     * The one so far along the part: from {@code near} to {@code far} out, half as wide along the road as {@code half},
     * and from {@code up} over the pavement's edge down for {@code tall}.
     */
    Cast post(final double s, final double near, final double far, final double half, final double up,
              final double tall) {
        final Strip strip = beside.strip(near, far);
        // told along its own edge, which is as much longer or shorter than the road's middle as it lies out of a bend
        final double there = s * strip.along().getLast() / beside.top().along().getLast();
        final Spot inner = beside.right() ? strip.leftAt(there) : strip.rightAt(there);
        final Spot outer = beside.right() ? strip.rightAt(there) : strip.leftAt(there);
        final Spot out = outer.minus(inner);
        final Spot aside = new Spot(-out.along(), 0, out.across()).unit().times(half);
        final double high = inner.up() + up;
        return new Cast(new Flat(List.of(level(inner.minus(aside), high), level(inner.plus(aside), high), level(outer
                .plus(aside), high), level(outer.minus(aside), high))), tall);
    }

    private Spot level(final Spot spot, final double up) {
        return new Spot(spot.across(), up, spot.along());
    }
}
