package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.List;
import java.util.Optional;

/** What came of asking for an attribute. */
public sealed interface Outcome {

    /** A value, and where it came from. */
    record Had(ValueObject value, From from) implements Outcome {
    }

    /**
     * None.
     *
     * @param why     what went wrong, in words
     * @param because what it was wanted for this and could not be had itself, where that is the reason
     */
    record Failed(String why, Optional<Ask> because) implements Outcome {
    }

    /** Where a value came from. */
    sealed interface From {
    }

    /** The existence was given it. */
    record Given() implements From {
    }

    /** It is the usual one. */
    record Usual() implements From {
    }

    /** It was derived, by what is called so, from what each stage asked for. */
    record Derived(String by, List<List<Ask>> stages) implements From {
    }
}
