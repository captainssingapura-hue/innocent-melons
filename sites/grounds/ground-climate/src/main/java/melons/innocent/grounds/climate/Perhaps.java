package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;
import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.Optional;

/** A value that may be none: none is something said too, and whoever reads it is told so. */
public record Perhaps(Optional<ValueObject> value) implements Scalar {

    /** None. */
    public Perhaps() {
        this(Optional.empty());
    }

    /** That one. */
    public Perhaps(final ValueObject value) {
        this(Optional.of(value));
    }

    @Override
    public String toString() {
        return value.map(Object::toString).orElse("nothing");
    }
}
