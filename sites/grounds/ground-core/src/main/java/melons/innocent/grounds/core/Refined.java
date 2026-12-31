package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.Points;

import java.util.Optional;

/**
 * A land's heights with a part of it known more finely: an oblong of points much nearer each other than the land's
 * own, and the land as it was everywhere else. Within the oblong its points are the land's heights, and it is as high
 * at its border as the land is there ({@link Refining}).
 */
public final class Refined implements Overlaid {

    private final Heights land;
    private final Points points;
    private final Figures high;
    private final double apart;

    /** {@code land} with {@code grid} in it. */
    public Refined(final Heights land, final HeightGrid grid) {
        this.land = land;
        this.points = grid.points();
        this.high = grid.high();
        this.apart = points.apart();
    }

    private boolean holds(final double across, final double along) {
        return across >= points.west() && along >= points.south() && across < points.west() + (points.columns() - 1)
                * apart && along < points.south() + (points.rows() - 1) * apart;
    }

    @Override
    public Heights land() {
        return land;
    }

    @Override
    public double high(final double across, final double along) {
        if (!holds(across, along)) {
            return land.high(across, along);
        }
        final int columns = points.columns();
        final double x = (across - points.west()) / apart;
        final double z = (along - points.south()) / apart;
        final int at = (int) z * columns + (int) x;
        final double s = x - (int) x;
        final double t = z - (int) z;
        return (1 - t) * ((1 - s) * high.at(at) + s * high.at(at + 1)) + t * ((1 - s) * high.at(at + columns) + s
                * high.at(at + columns + 1));
    }

    /** Which way it faces, by how high it is two points to every side: a wall is a wall, and no point a facet. */
    @Override
    public Optional<Spot> faces(final double across, final double along) {
        final double aside = 2 * apart;
        if (!holds(across - aside, along - aside) || !holds(across + aside, along + aside)) {
            return land.faces(across, along);
        }
        return Optional.of(new Spot(high(across - aside, along) - high(across + aside, along), 2 * aside, high(across,
                along - aside) - high(across, along + aside)).unit());
    }
}
