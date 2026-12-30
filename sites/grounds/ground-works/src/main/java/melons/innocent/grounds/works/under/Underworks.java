package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Slot;

import java.util.Map;
import java.util.Optional;

/** A kind of groundwork as a kind of existence: whichever it is, it has a surface, digs, and is a solid itself. */
public interface Underworks {

    Map<Attribute, Slot> slots();

    /** What is stated of it. */
    Attribute stated();

    /** The things it supports. */
    Attribute supported();

    Attribute land();

    /** How high over the sea the land begins. */
    Attribute datum();

    /** Its {@link Surfaces}, over the sea; or the area that a formation's is. */
    Attribute bed();

    /** What it digs out of the land. */
    Attribute dug();

    /**
     * The {@link melons.innocent.grounds.core.growing.Claim} it has on the ground: what of that it takes for its own,
     * so that what grows there is for it to say.
     */
    Attribute takes();

    Attribute solid();

    Attribute faces();

    /** The top of its own earth, all of it; nothing, where it is built and not banked up. */
    default Optional<Attribute> earth() {
        return Optional.empty();
    }

    Existence existence(String address, Map<Attribute, ValueObject> given);
}
