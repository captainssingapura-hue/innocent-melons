package melons.innocent.houses.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a house's posts stand on the lines of its skeleton: at each line across, one on each line along, the outer
 * ones drawn in so that none reaches past the skeleton.
 */
record Posts(Skeleton skeleton, Framed framed) {

    /** Where the middle of a post on the line {@code line} across is. */
    double across(final double line) {
        final double most = skeleton.wide() - framed.post() / 2;
        return Math.clamp(line, -most, most);
    }

    /** Where the middle of a post on the line {@code line} along is. */
    double along(final double line) {
        final double most = skeleton.deep() - framed.post() / 2;
        return Math.clamp(line, -most, most);
    }

    /** The room a post takes, on every line, from {@code low} up to {@code high}. */
    List<Bounds> standing(final double low, final double high) {
        final List<Bounds> all = new ArrayList<>();
        final double half = framed.post() / 2;
        for (final double line : skeleton.across()) {
            for (final double other : skeleton.along()) {
                final double x = across(line);
                final double z = along(other);
                all.add(new Bounds(new Spot(x - half, low, z - half), new Spot(x + half, high, z + half)));
            }
        }
        return all;
    }
}
