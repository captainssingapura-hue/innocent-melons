package melons.innocent.grounds.works;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;

/**
 * How far down the solid layer is under a part of a groundwork, in the building's frame: the lowest it lies under
 * the part's four corners and its middle, so the whole of the part's foot is on it.
 */
record Reaching(Relief land, Site site) {

    /** The level of the solid layer under the oblong from {@code least} to {@code most}, at least so far down. */
    double down(final Spot least, final Spot most, final double atLeast) {
        double down = -atLeast;
        final double[] across = {least.across(), most.across(), (least.across() + most.across()) / 2};
        final double[] along = {least.along(), most.along(), (least.along() + most.along()) / 2};
        for (final double x : across) {
            for (final double z : along) {
                final Spot under = site.onLand(x, z);
                down = Math.min(down, land.solid(under.across(), under.along()) - site.foot());
            }
        }
        return down;
    }
}
