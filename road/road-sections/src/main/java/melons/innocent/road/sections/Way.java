package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A way through a fork: which lane it comes in by, on which of the roads, and which it goes out by. Lanes are counted
 * from the left, the way the traffic goes, the first 1.
 *
 * @param comes   on which road it comes in
 * @param in      by which of its lanes
 * @param goes    on which road it goes out
 * @param out     by which of its lanes
 */
public record Way(Road comes, int in, Road goes, int out) implements Scalar {

    /** A road at a fork: the one that leads, or its branch. */
    public enum Road {
        MAIN, BRANCH
    }

    /** Whether it goes between the branch and the road that leads. */
    public boolean turns() {
        return comes == Road.BRANCH || goes == Road.BRANCH;
    }
}
