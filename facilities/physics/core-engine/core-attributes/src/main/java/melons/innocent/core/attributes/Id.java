package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Which existence: its kind, and its address, which no other of that kind has. It is a value, and so may be an
 * attribute's: that is how one existence is reached from another.
 */
public record Id(Kind kind, String address) implements Scalar {

    public Id {
        if (kind == null || address == null || address.isBlank()) {
            throw new IllegalArgumentException("an identity is of some kind, at some address");
        }
    }

    /** Its attribute called {@code name}, asked for. */
    public Ask its(final String name) {
        return new Ask(this, new Attribute(kind, name));
    }

    @Override
    public String toString() {
        return kind + " " + address;
    }
}
