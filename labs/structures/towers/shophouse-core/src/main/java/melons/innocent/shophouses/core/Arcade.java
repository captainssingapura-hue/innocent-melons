package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Whether a row's shops stand back under the floors above, leaving a covered walk along the street, and how deep
 * that walk is. None unless said.
 */
public sealed interface Arcade extends Scalar {

    /** The shopfronts stand at the row's own front. */
    record None() implements Arcade {
    }

    /** The shopfronts stand so far back, centimetres, the floors above carried on a pier at each wall's end. */
    record Walk(double deep) implements Arcade {
    }
}
