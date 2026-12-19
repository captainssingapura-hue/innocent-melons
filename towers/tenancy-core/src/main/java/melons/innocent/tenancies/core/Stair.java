package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** How a tenancy goes from each of its floors to the next: by no stair, or by a straight one of its own. */
public sealed interface Stair extends Scalar {

    /** No stair: a tenancy of one floor, or one whose floors are reached otherwise. */
    record None() implements Stair {
    }

    /**
     * A straight flight from each floor to the next, all in one place, rising toward the most along, its risers as
     * many as keep each no higher than the most a riser may be, each tread so deep.
     *
     * @param across how far across its middle is
     * @param along  how far along its first riser is
     * @param wide   how wide it is
     * @param tread  how deep each tread is
     */
    record Straight(double across, double along, double wide, double tread) implements Stair {
    }
}
