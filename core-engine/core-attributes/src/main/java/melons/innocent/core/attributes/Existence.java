package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.Map;

/**
 * One existence as it is written down: which it is, and those of its attributes that it is given a value of its own
 * for.
 */
public record Existence(Id id, Map<Attribute, ValueObject> given) {

    public Existence {
        given = Map.copyOf(given);
        for (final Attribute attribute : given.keySet()) {
            if (!attribute.of().equals(id.kind())) {
                throw new IllegalArgumentException(id + " is given " + attribute);
            }
        }
    }
}
