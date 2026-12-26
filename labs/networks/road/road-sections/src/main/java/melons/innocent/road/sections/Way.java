package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A way through a section: which lane it comes in by, at which of its ends, and which it goes out by. Lanes are counted
 * from the left, the way the traffic goes, the first 1.
 *
 * @param comes the end it comes in by, as the section calls it: {@link #MAIN} or {@link #BRANCH}, or a mouth's name
 * @param in    by which of its lanes
 * @param goes  the end it goes out by
 * @param out   by which of its lanes
 */
public record Way(String comes, int in, String goes, int out) implements Scalar {

    /**
     * What the ends are called of a road that goes through a section; and at a fork, of the one that branches off it.
     */
    public static final String MAIN = "main";
    public static final String BRANCH = "branch";
    /** And where a road is one for both ways, of what goes the other way than its section is told. */
    public static final String AGAINST = "against";

    /** Whether it goes between a branch and the road that leads. */
    public boolean turns() {
        return comes.equals(BRANCH) || goes.equals(BRANCH);
    }
}
