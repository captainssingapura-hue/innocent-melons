package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Relief;

import java.util.List;

/**
 * Where the sides of an earthwork end against a land, all round, and how far over the land that is. In centimetres, the
 * earthwork over the sea and the land from its datum.
 */
record Rim(Relief land, double datum) {

    /** How far apart it is looked at, in centimetres. */
    private static final double APART = 25;

    /**
     * The least a piece of it is over the land, or under it: from one corner of where the sides end to the next.
     *
     * @param formed the earthwork with its sides
     * @param corner which of the corners
     * @param way    one for over it, less one for under it
     */
    double clear(final Formed formed, final int corner, final int way) {
        return clear(formed.edge(), corner, way);
    }

    private double clear(final List<Spot> edge, final int corner, final int way) {
        final Spot from = edge.get(corner);
        final Spot to = edge.get((corner + 1) % edge.size()).minus(from);
        final int steps = (int) Math.max(1, Math.ceil(to.length() / APART));
        double least = Double.POSITIVE_INFINITY;
        for (int step = 0; step < steps; step++) {
            least = Math.min(least, way * over(from.plus(to.times((double) step / steps))));
        }
        return least;
    }

    /** The least {@code edge} is over the land all round, or under it. */
    double clear(final List<Spot> edge, final int way) {
        double least = Double.POSITIVE_INFINITY;
        for (int corner = 0; corner < edge.size(); corner++) {
            least = Math.min(least, clear(edge, corner, way));
        }
        return least;
    }

    /** The same, all round. */
    double clear(final Formed formed, final int way) {
        double least = Double.POSITIVE_INFINITY;
        for (int corner = 0; corner < 2 * formed.bed().left().size(); corner++) {
            least = Math.min(least, clear(formed, corner, way));
        }
        return least;
    }

    /** How far over the land a spot is. */
    double over(final Spot spot) {
        return spot.up() - datum - land.made(spot.across(), spot.along());
    }
}
