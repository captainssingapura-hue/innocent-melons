package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.aspects.Contracts;
import melons.innocent.core.aspects.Offers;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;

import java.util.List;
import java.util.Map;

/**
 * A generic kind of building, as whatever stands buildings, sets them on groundwork or puts them in a scene knows
 * one: every building of the kind is an existence given a few attributes, from which the rest is worked out. A
 * tower is one kind, a row of shop houses another; whoever takes a generic building asks only what is said here,
 * and never which kind it is.
 */
public interface Generic {

    Kind kind();

    /** Every slot of the kind and of whatever kinds are attached to it. */
    Map<Attribute, Slot> all();

    /** The kinds of thing that are attached to a building of this kind, each an existence of its own. */
    List<AttachedKind> kinds();

    /** What it offers of the aspects engines ask for, and by which attribute each. */
    Offers offers();

    Contracts contracts();

    /** A building of the kind at {@code address}, given what is said of it; the rest is as usual. */
    Existence existence(String address, Map<Attribute, ValueObject> given);

    /** What is attached to it: an {@link Attachments}. */
    Attribute attached();

    /** The lines its structure stands on and the levels of its floors: a {@link Skeleton}. */
    Attribute skeleton();

    /** Where it bears on what is under it: a {@link Bearings}. */
    Attribute bears();

    Attribute boxes();

    Attribute solid();

    Attribute faces();
}
