package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the sides of a groundwork end against a land: how far over the land that is, all round. All in centimetres,
 * the groundwork over the sea and the land from its datum.
 */
record Rim(Relief land, double datum) {

    /** How far apart it is looked at, in centimetres. */
    private static final double APART = 25;

    /** How far over the land each place of it is, less than nothing under it. */
    List<Double> over(final Formed formed) {
        final List<Spot> edge = formed.edge();
        final List<Double> over = new ArrayList<>();
        for (int corner = 0; corner < edge.size(); corner++) {
            final Spot from = edge.get(corner);
            final Spot way = edge.get((corner + 1) % edge.size()).minus(from);
            final int steps = (int) Math.ceil(way.length() / APART);
            for (int step = 0; step < steps; step++) {
                over.add(over(from.plus(way.times((double) step / steps))));
            }
        }
        return over;
    }

    /** How far over the land a spot is. */
    double over(final Spot spot) {
        return spot.up() - datum - land.made(spot.across(), spot.along());
    }
}
