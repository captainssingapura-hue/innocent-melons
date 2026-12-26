package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.aspects.Offers;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.scene.Umbrella;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * A kind of thing that is attached to a building, a tower or a house: a panel of its wall, what runs along its top,
 * what stands at its corners, what covers its roof. Whoever puts a building together asks this and never which kind it
 * is, so another kind is another one of these and a line where the building lists what is attached to it.
 */
public interface AttachedKind {

    /** What parts the name of an attached thing from its tower's address. */
    String ON = " / ";

    Kind kind();

    /** Every attribute one of them has, and where each comes from. */
    Map<Attribute, Slot> slots();

    /** Which aspects one of them offers, and by which attribute. */
    Offers offers();

    /** The one that {@code id} names, if it names one of this kind: made from its name alone. */
    Optional<Existence> made(Id id);

    /**
     * One of them as a thing of the scene, a part of its tower, as it is set beforehand: told its own attributes by
     * {@code its}, and where it is seated.
     */
    Umbrella inScene(Function<Attribute, ValueObject> its, Seat seat);

    /** Who the one called {@code name} on {@code on} is. */
    default Id id(final Id on, final String name) {
        return new Id(kind(), on.address() + ON + name);
    }
}
