package melons.innocent.grounds.core.growing;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.grounds.core.Relief;

import java.util.Map;

/**
 * What grows on a land as a kind of existence. It is given the land, and says what would grow at any spot of it; it
 * puts nothing there. That is for the blocks that the ground is of, terrain and groundworks alike, which ask it.
 */
public record Flora() {

    public Kind kind() {
        return new Kind("flora");
    }

    /** The land, as nature left it. */
    public Attribute land() {
        return new Attribute(kind(), "land");
    }

    /** What would grow on it. */
    public Attribute wild() {
        return new Attribute(kind(), "wild");
    }

    public Map<Attribute, Slot> slots() {
        return Map.of(land(), new Slot(Relief.class, new Source.Given()), wild(), new Slot(Wild.class,
                new Source.Derived(new WildOf(land()))));
    }

    /** The only one there is on a land. */
    public Id id() {
        return new Id(kind(), "here");
    }
}
