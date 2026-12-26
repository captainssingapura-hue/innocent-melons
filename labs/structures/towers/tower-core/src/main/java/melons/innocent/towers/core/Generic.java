package melons.innocent.towers.core;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Slot;

import java.util.Map;
import java.util.Optional;

/**
 * A generic kind of building, as whatever stands buildings, sets them on groundwork or puts them in a scene knows
 * one: every building of the kind is an existence given a few attributes, from which the rest is worked out. A
 * tower is one kind, a row of shop houses another; whoever takes a generic building asks only what is said here,
 * and never which kind it is. Besides what anything that stands answers, a building says the lines its structure
 * stands on and where it bears on what is under it; and every one, of whatever kind, may be let ({@link Lettable}):
 * it has units, by storeys and divisions, and leaves out what it has in the front of each a tenant fits out.
 */
public interface Generic extends Standable {

    /** The lines its structure stands on and the levels of its floors: a {@link Skeleton}. */
    Attribute skeleton();

    /** Where it bears on what is under it: a {@link Bearings}. */
    Attribute bears();

    /** The room it wants empty under its foot, a {@link Hollow}, which its groundwork digs: none, for most. */
    default Optional<Attribute> hollow() {
        return Optional.empty();
    }

    /** What the kind says of itself, and of what is attached to it; what every building is let by is laid over it. */
    Map<Attribute, Slot> own();

    /** All of it: what the kind says of itself, with what every building is let by over it. */
    @Override
    default Map<Attribute, Slot> all() {
        return new Lettable(this).slots(own());
    }

    /** The units it offers to be let: its {@link Units}. */
    default Attribute units() {
        return new Attribute(kind(), "units");
    }

    /** Which of its units a tenant fits out: a {@link Taken}. */
    default Attribute taken() {
        return new Attribute(kind(), "taken");
    }
}
