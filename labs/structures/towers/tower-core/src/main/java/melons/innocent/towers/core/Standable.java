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
import java.util.Optional;

/**
 * A kind of thing that stands still and is made of pieces, as whatever stands such things, draws them or puts them in
 * a scene knows one: every thing of the kind is an existence given a few attributes, from which the rest is worked
 * out, and it answers for its boxes, its solid shape and its faces, each in its own frame. A building is one, and so is
 * a tenancy fitted out within a building; whoever takes one asks only what is said here, and never which kind it is.
 */
public interface Standable {

    Kind kind();

    /** Every slot of the kind and of whatever kinds are attached to it. */
    Map<Attribute, Slot> all();

    /** The kinds of thing that are attached to one of this kind, each an existence of its own. */
    List<AttachedKind> kinds();

    /** What it offers of the aspects engines ask for, and by which attribute each. */
    Offers offers();

    Contracts contracts();

    /** One of the kind at {@code address}, given what is said of it; the rest is as usual. */
    Existence existence(String address, Map<Attribute, ValueObject> given);

    /** What is attached to it: an {@link Attachments}. */
    Attribute attached();

    /** The rooms in it that are spaces to be in, its {@link Units}, where it says any: whoever is there is in it. */
    default Optional<Attribute> rooms() {
        return Optional.empty();
    }

    Attribute boxes();

    Attribute solid();

    Attribute faces();
}
