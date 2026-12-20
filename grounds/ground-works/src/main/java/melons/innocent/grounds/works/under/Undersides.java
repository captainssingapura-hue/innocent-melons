package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;

import java.util.List;
import java.util.Set;

/**
 * A stage that asks each thing supported for its underside, whatever kind of thing it is: those that can be supported
 * each have an attribute for it.
 *
 * @param told  which earlier stage was told what is supported
 * @param which as the how manieth thing
 * @param all   the attribute of each kind that can be
 */
record Undersides(int told, int which, List<Attribute> all) implements Stage {

    Undersides {
        all = List.copyOf(all);
    }

    @Override
    public Set<Attribute> may() {
        return Set.copyOf(all);
    }

    @Override
    public List<Ask> asks(final Id self, final Told earlier) {
        return ((Supported) earlier.all(told, ValueObject.class).get(which)).all().stream().map(id -> new Ask(id, all
                .stream().filter(one -> one.of().equals(id.kind())).findFirst().orElseThrow(() ->
                        new IllegalArgumentException(id + " has no underside to be supported by")))).toList();
    }
}
