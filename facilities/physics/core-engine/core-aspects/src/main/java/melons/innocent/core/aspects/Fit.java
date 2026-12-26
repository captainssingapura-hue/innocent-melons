package melons.innocent.core.aspects;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Slot;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a kind of thing gives an engine what it needs, known from what each has said and from the plan of the kind's
 * attributes, before there is any thing.
 */
public record Fit(Contracts contracts, Plan plan) {

    /**
     * What is wrong between {@code needs} and {@code offers}, in words: nothing, where the engine can take the kind.
     */
    public List<String> problems(final Needs needs, final Offers offers) {
        final List<String> problems = new ArrayList<>();
        final String between = "the " + needs.asker().name() + " and a " + offers.kind().name() + ": ";
        for (final Leaf<?> aspect : needs.aspects().stream().sorted((one, other) -> one.name().compareTo(other.name()))
                .toList()) {
            final Attribute by = offers.aspects().get(aspect);
            final Slot slot = by == null ? null : plan.slots().get(by);
            if (!contracts.answers().containsKey(aspect)) {
                problems.add(between + "nobody has said what answers " + aspect.name());
            } else if (by == null) {
                problems.add(between + "it needs its " + aspect.name() + ", which is not offered");
            } else if (slot == null) {
                problems.add(between + aspect.name() + " is offered as " + by + ", and there is no such attribute");
            } else if (!contracts.answers().get(aspect).isAssignableFrom(slot.value())) {
                problems.add(between + aspect.name() + " is answered by a "
                        + contracts.answers().get(aspect).getSimpleName() + ", and " + by + " is a "
                        + slot.value().getSimpleName());
            }
        }
        return problems;
    }
}
