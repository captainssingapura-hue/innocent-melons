package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Which way along its own frame a row of shop houses fronts its street: toward the least along, as usual, or toward
 * the most, the row then being the usual one as in a mirror, front for back, so two rows unturned may face each other
 * across a street. Its shops are still named from the street's left to its right, and their names read rightly.
 */
public sealed interface Fronts extends Scalar {

    /** Its front at its least along: the usual way. */
    record TowardLess() implements Fronts {
    }

    /** Its front at its most along. */
    record TowardMore() implements Fronts {
    }
}
