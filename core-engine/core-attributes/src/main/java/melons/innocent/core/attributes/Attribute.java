package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * An attribute that every existence of a kind has, whatever its value is in each.
 *
 * @param of   the kind that has it
 * @param name what it is called, its own among that kind's
 */
public record Attribute(Kind of, String name) implements Scalar {

    public Attribute {
        if (of == null || name == null || name.isBlank()) {
            throw new IllegalArgumentException("an attribute is some kind's, and is called something");
        }
    }

    @Override
    public String toString() {
        return "the " + name + " of a " + of;
    }
}
