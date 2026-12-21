package melons.innocent.grounds.roads;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Slot;

import java.util.Map;

/** A kind of thing that is paved and lies on a groundwork: what of it is asked, by that and by whoever lays it. */
interface Paved {

    Map<Attribute, Slot> slots();

    /** Its top, over the sea: of whatever form, it is where its own frame begins. */
    Attribute top();

    /** Its underside, over the sea. */
    Attribute underside();

    Attribute solid();

    Attribute faces();
}
