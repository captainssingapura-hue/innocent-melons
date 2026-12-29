package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Existences;
import melons.innocent.core.attributes.Id;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * What is said over a land, and nothing of what comes of it: where it is, and whatever else is not as is usual.
 *
 * @param given what is said, by the attribute it is said of
 */
public record Leaves(Map<Attribute, ValueObject> given) {

    public Leaves {
        given = Map.copyOf(given);
    }

    /** Those of a place of which only where it is is said. */
    public Leaves(final Location location) {
        this(Map.of(new Here().location(), location));
    }

    /** The same, and {@code attribute} said to be {@code value}. */
    public Leaves with(final Attribute attribute, final ValueObject value) {
        final Map<Attribute, ValueObject> all = new HashMap<>(given);
        all.put(attribute, value);
        return new Leaves(all);
    }

    /** The place, and the only season, weather and shift there are, each with what is said of it. */
    Existences existences() {
        final Map<Id, Existence> all = List.of(new Here(), new Season(), new Weather(), new Shift()).stream()
                .map(this::existence).collect(Collectors.toMap(Existence::id, Function.identity()));
        return wanted -> all.entrySet().stream().filter(one -> wanted.contains(one.getKey())).collect(Collectors.toMap(
                Map.Entry::getKey, Map.Entry::getValue));
    }

    private Existence existence(final Described one) {
        return new Existence(one.id(), given.entrySet().stream().filter(entry -> entry.getKey().of().equals(one.kind()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
    }
}
