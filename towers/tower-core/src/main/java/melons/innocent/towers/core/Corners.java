package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What stands up the corners of a tower, where two walls meet. Another is another record, and a case in {@link
 * Trimmed}.
 */
public sealed interface Corners extends Scalar {

    /** A plain post, flush with both walls. */
    record Plain() implements Corners {
    }

    /** Corner stones: courses so high, each stone long on one wall and short on the other by turns, standing proud. */
    record Stones(double course, double longer, double shorter, double proud) implements Corners {

        /** The usual: courses of 30 cm, 60 and 30 long, 3 proud. */
        public Stones() {
            this(30, 60, 30, 3);
        }
    }
}
