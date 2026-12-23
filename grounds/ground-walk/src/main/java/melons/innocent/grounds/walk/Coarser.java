package melons.innocent.grounds.walk;

import melons.innocent.grounds.core.Relief;

/**
 * How high a land's surface is drawn at a spot from far off, where its blocks go straight between points further apart
 * than its own: at each of the sizes a block may then be of.
 *
 * @param land the land
 */
record Coarser(Relief land) {

    /** How many times as far apart as the land's own the points of a block are at the least, and at the most. */
    private static final double FINEST = 0.5;
    private static final double COARSEST = 2;

    /** The land as it is and as each such block has it at a spot: the lowest and the highest of them. */
    double[] span(final double across, final double along) {
        double least = land.high(across, along);
        double most = least;
        for (double times = FINEST; times <= COARSEST; times *= 2) {
            final double drawn = drawn(across, along, land.apart() * times);
            least = Math.min(least, drawn);
            most = Math.max(most, drawn);
        }
        return new double[] {least, most};
    }

    /** How high it is drawn there by points {@code step} apart, two triangles to four of them, as a block's are. */
    double drawn(final double across, final double along, final double step) {
        final double x = Math.clamp(Math.floor((across + land.side() / 2) / step), 0, Math.rint(land.side() / step)
                - 1) * step - land.side() / 2;
        final double z = Math.clamp(Math.floor((along + land.deep() / 2) / step), 0, Math.rint(land.deep() / step)
                - 1) * step - land.deep() / 2;
        final double s = Math.clamp((across - x) / step, 0, 1);
        final double t = Math.clamp((along - z) / step, 0, 1);
        final double first = land.high(x, z);
        final double opposite = land.high(x + step, z + step);
        if (s >= t) {
            final double beside = land.high(x + step, z);
            return first + s * (beside - first) + t * (opposite - beside);
        }
        final double beyond = land.high(x, z + step);
        return first + s * (opposite - beyond) + t * (beyond - first);
    }
}
