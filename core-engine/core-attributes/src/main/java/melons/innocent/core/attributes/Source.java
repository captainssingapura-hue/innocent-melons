package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.ValueObject;

/** Where an attribute's value comes from, for an existence that is not given one of its own. One that is has that. */
public sealed interface Source {

    /** Nowhere else: every existence of the kind has to be given it. */
    record Given() implements Source {
    }

    /** It is {@code value}, as is usual. */
    record Usual(ValueObject value) implements Source {
    }

    /** It is derived. */
    record Derived(Derivation by) implements Source {
    }
}
