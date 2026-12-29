package melons.innocent.grounds.real;

import java.util.OptionalDouble;

/** How tall the trees of a place are, wherever it has any: as a map has measured them, or by a rule where none has. */
interface Tallness {

    /**
     * How many metres high the trees are so many metres east and north of the place's middle; nothing, where that is
     * not known. Only ever asked where there are trees.
     */
    OptionalDouble metres(double east, double north);

    /**
     * Whether it was measured. Only then is it known well enough to take the trees out of the land's heights: a rule's
     * guess leaves the shape of the land as it is, and with it whatever has been laid on that.
     */
    boolean measured();
}
