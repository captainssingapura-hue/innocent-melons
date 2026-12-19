package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** Whether each shop has a board over its front for its name: a painted board, each shop its own colour, or none. */
public sealed interface Signs extends Scalar {

    record Boards() implements Signs {
    }

    record None() implements Signs {
    }
}
