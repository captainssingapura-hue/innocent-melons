package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How high the bare ground is at the points of a grid: no tree in it, and no fault of the measuring.
 *
 * @param points where the points are
 * @param over   the level the heights are counted from, in metres over the sea
 * @param high   how high the ground is over that at each, in centimetres
 */
public record HeightGrid(Points points, double over, Figures high) implements Scalar {

    public HeightGrid {
        if (points.columns() < 2 || points.rows() < 2 || high.count() != points.count()) {
            throw new IllegalArgumentException(high + " are no heights for " + points);
        }
        if (!Double.isFinite(over)) {
            throw new IllegalArgumentException("heights are not counted from " + over);
        }
    }
}
