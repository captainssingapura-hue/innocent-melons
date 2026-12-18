package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** What runs along the top of a tower's walls. Another is another record here, and a case in {@link Trimmed}. */
public sealed interface Top extends Scalar {

    /** A plain coping, a little beyond the wall's face. */
    record Coping() implements Top {
    }

    /** A cornice: a moulding of four steps, each standing further out than the one under it. */
    record Cornice() implements Top {
    }
}
