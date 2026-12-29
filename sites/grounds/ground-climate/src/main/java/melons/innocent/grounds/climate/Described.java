package melons.innocent.grounds.climate;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;

import java.util.Map;

/** A kind of existence here: its attributes, and where each comes from. */
interface Described {

    Kind kind();

    /** Every attribute it has. */
    Map<Attribute, Slot> all();

    /** The only one of its kind there is over a land. */
    default Id id() {
        return new Id(kind(), "here");
    }
}
