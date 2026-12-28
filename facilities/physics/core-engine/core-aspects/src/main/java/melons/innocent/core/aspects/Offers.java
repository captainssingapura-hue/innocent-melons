package melons.innocent.core.aspects;

import com.example.fxsuite.taxonomy.Concrete;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.attributes.Attribute;

import java.util.Map;

/**
 * What a kind of thing offers.
 *
 * @param kind    the kind, a leaf of a tree of what there is, or a design of one
 * @param aspects each aspect it offers, and the attribute of its that is the answer
 */
public record Offers(Concrete kind, Map<Leaf<?>, Attribute> aspects) {

    public Offers {
        aspects = Map.copyOf(aspects);
    }
}
