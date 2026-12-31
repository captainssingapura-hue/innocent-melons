package melons.innocent.grounds.real;

import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NaturalLand;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A real land as a graph: its leaves, and its relief derived from them. The relief is what every block of the land is
 * worked out from, so that all there is of a block goes back to these leaves.
 *
 * @param fine how many halvings finer than its points it is made
 */
public record LandGraph(int fine) {

    /** The shape and the ground of the whole of it. */
    public Attribute relief() {
        return new Attribute(new NaturalLand().kind(), "relief");
    }

    /** Where each attribute comes from. */
    public Plan plan() {
        final Map<Attribute, Slot> slots = new HashMap<>(new NaturalLand().slots());
        slots.put(relief(), new Slot(Relief.class, new Source.Derived(new ReliefOfLeaves(fine))));
        return new Plan(slots);
    }

    /** The relief of the land whose leaves those are. */
    public Relief relief(final LandLeaves leaves) {
        final Ask ask = new Ask(new NaturalLand().id(), relief());
        final Resolved resolved = new Resolver(plan(), wanted -> Map.of(new NaturalLand().id(), leaves.existence()))
                .resolved(List.of(ask));
        return resolved.value(ask, Relief.class).orElseThrow(() -> new IllegalArgumentException("no land comes of "
                + "those leaves: " + resolved.problems()));
    }
}
