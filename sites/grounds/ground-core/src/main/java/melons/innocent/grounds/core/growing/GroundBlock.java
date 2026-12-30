package melons.innocent.grounds.core.growing;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;

import java.util.Map;

/**
 * A block with ground of its own as a kind of existence: a square of terrain, or a groundwork. It is given which ground
 * is its, and which flora there is; what grows on it is worked out from those two, in one way for either.
 */
public record GroundBlock() {

    public Kind kind() {
        return new Kind("block of ground");
    }

    /** The flora it asks. */
    public Attribute flora() {
        return its("flora");
    }

    /** The ground that is its own. */
    public Attribute ground() {
        return its("ground");
    }

    /** What grows on that. */
    public Attribute grows() {
        return its("grows");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    public Map<Attribute, Slot> slots() {
        return Map.of(flora(), new Slot(Id.class, new Source.Given()), ground(), new Slot(Its.class,
                new Source.Given()), grows(), new Slot(Grows.class, new Source.Derived(new GrowsOf(flora(),
                        ground()))));
    }

    /** One called so, with {@code ground} for its own. */
    public Existence existence(final String address, final Its ground) {
        return new Existence(new Id(kind(), address), Map.<Attribute, ValueObject>of(flora(), new Flora().id(),
                ground(), ground));
    }
}
