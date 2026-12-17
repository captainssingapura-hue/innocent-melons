package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.Scalar;

/** A kind of existence, by its name: what says which attributes one has. */
public record Kind(String name) implements Scalar {

    public Kind {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a kind is called something");
        }
    }

    @Override
    public String toString() {
        return name;
    }
}
