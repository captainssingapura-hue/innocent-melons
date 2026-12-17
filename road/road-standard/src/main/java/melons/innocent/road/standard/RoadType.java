package melons.innocent.road.standard;

import melons.innocent.road.spec.Requirement;

import java.util.Objects;

/**
 * A type of road: a class, and the standard it is a class of, never one without the other. An expressway is not the
 * same thing everywhere, so its class alone says nothing. There is no type above a type.
 *
 * @param standard the standard
 * @param asked    one of the classes it knows
 * @param <A>      those classes
 */
public record RoadType<A extends Requirement>(Standard<A> standard, A asked) {

    public RoadType {
        Objects.requireNonNull(standard, "standard");
        Objects.requireNonNull(asked, "asked");
    }

    /** The rules a road of this type keeps. */
    public Rules rules() {
        return standard.rules(asked);
    }

    @Override
    public String toString() {
        return asked + ", by " + standard.name();
    }
}
