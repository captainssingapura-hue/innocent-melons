package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Which of what closes a house in is attached to it: its walls with their windows, the gables over them, and the
 * covering of its roof. A house with none of them is a bare frame, and one with some is half built.
 */
public record Enclosed(boolean walls, boolean gables, boolean roof) implements Scalar {

    /** All of them. */
    public Enclosed() {
        this(true, true, true);
    }
}
