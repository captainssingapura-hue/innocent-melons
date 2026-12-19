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

    /**
     * Earth filled in round piers, with a wall of stone about it: the piers stand as they do alone, each grown
     * {@code grown} centimetres beyond the foot it answers, and carry the building; the earth between and round
     * them is held by a stone wall on every side, which goes down to the solid layer as they do. The earthwork
     * reaches {@code apron} centimetres beyond the building every way, a walk round its foot. To whatever goes
     * about it is solid throughout.
     */
    record Earth(double grown, double apron) implements Filled {
    }

    /** How far beyond the building its groundwork reaches every way: nothing, but for an earthwork's apron. */
    default double apron() {
        return this instanceof Earth earth ? earth.apron() : 0;
    }
}
