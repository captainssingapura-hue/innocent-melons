package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;

import java.util.List;
import java.util.Map;

/**
 * A standard tenancy, as a chain has one: what it is, said relative to whatever room it is handed and whatever it may
 * not touch there, so the same standard is let in many places with nothing told of each but its room. Given a room,
 * what is kept in it and its levels, it says why it cannot be had there, in words, or else all a tenancy of it is
 * given; whether what is given then fits as renovation is for {@link Renovation#problems()} to say.
 */
public sealed interface Standard permits FastFood, Shop, Flat, Rough {

    /** What it is, in a few words. */
    String said();

    /** Why it cannot be had in {@code room} with {@code kept} at {@code levels}, in words; nothing, where it can. */
    List<String> problems(Room room, Kept kept, Levels levels);

    /** What is given of such a tenancy of {@code kind}, let {@code room}, {@code kept} in it, at {@code levels}. */
    Map<Attribute, ValueObject> given(Tenancy kind, Room room, Kept kept, Levels levels);

    /** Whether it fits out its units' fronts, so the building leaves its own out; else the building's are kept. */
    default boolean fronts() {
        return true;
    }
}
