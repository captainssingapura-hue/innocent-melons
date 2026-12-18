package melons.innocent.core.attributes;

import java.util.List;
import java.util.Set;

/** A stage that asks for attributes of the existence itself: those, in that order. */
public record Own(List<Attribute> all) implements Stage {

    public Own {
        all = List.copyOf(all);
    }

    @Override
    public Set<Attribute> may() {
        return Set.copyOf(all);
    }

    @Override
    public List<Ask> asks(final Id self, final Told earlier) {
        return all.stream().map(one -> new Ask(self, one)).toList();
    }
}
