package melons.innocent.grounds.climate;

import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.attributes.Slot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What comes of what is said over a land, worked out from the first whenever something is said otherwise: there is
 * little of it. Two that come out the same are equal, so that whoever goes by one knows when nothing has changed for
 * it.
 *
 * @param here the place, which knows its globe
 */
public record Working(Here here) {

    /** Every attribute, and where each comes from. */
    public Plan plan() {
        final Map<Attribute, Slot> all = new HashMap<>();
        List.of(here, new Season(), new Weather(), new Shift()).forEach(one -> all.putAll(one.all()));
        return new Plan(all);
    }

    /** All that comes of {@code leaves}, each thing knowing why it is as it is. */
    public Resolved of(final Leaves leaves) {
        return new Resolver(plan(), leaves.existences()).resolved(here.all().keySet().stream().map(this::ask).toList());
    }

    /** One of the place's attributes, asked for. */
    public Ask ask(final Attribute attribute) {
        return new Ask(here.id(), attribute);
    }
}
