package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What a groundwork's block is filled with, as it is met and seen. In the box model the block is solid whichever
 * this is.
 */
public sealed interface Filled extends Scalar {

    /** Solid throughout: the block itself, as a brick under the building. */
    record Solid() implements Filled {
    }

    /** A pier under each place the building bears, each grown so far beyond the foot it answers, each way. */
    record Pillars(double grown) implements Filled {
    }
}
