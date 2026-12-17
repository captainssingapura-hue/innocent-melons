package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.FunctionalObject;

import java.util.List;
import java.util.Set;

/**
 * One stage of finding what a value is derived from. What kind of thing it may ask for is the same for every
 * existence and is known before anything is run; whose it asks for, and whether it asks for anything, may go by what
 * earlier stages were told.
 */
public interface Stage extends FunctionalObject {

    /** Every attribute it may ever ask for. */
    Set<Attribute> may();

    /**
     * What it asks for, for the existence {@code self}, earlier stages having been told {@code earlier}. It asks of
     * {@code self}, or of an existence whose identity is in something that it was told.
     */
    List<Ask> asks(Id self, Told earlier);
}
