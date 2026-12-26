package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.Scalar;

/** One attribute of one existence, asked for. */
public record Ask(Id of, Attribute what) implements Scalar {

    public Ask {
        if (of == null || what == null || !of.kind().equals(what.of())) {
            throw new IllegalArgumentException("what is asked of an existence is an attribute of its own kind: " + what
                    + ", of " + of);
        }
    }

    @Override
    public String toString() {
        return "the " + what.name() + " of " + of;
    }
}
