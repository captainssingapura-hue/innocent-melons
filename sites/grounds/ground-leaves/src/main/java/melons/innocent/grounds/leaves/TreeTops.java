package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How high the trees reach over the ground about each point of a grid, in centimetres, ground with none counted as
 * nothing high.
 */
public record TreeTops(Points points, Figures over) implements Scalar {

    public TreeTops {
        if (points.columns() == 1 || points.rows() == 1 || over.count() != points.count()) {
            throw new IllegalArgumentException(over + " are no heights of trees for " + points);
        }
    }

    /** Not known. */
    public TreeTops() {
        this(new Points(), new Figures());
    }

    public boolean known() {
        return points.count() > 0;
    }
}
