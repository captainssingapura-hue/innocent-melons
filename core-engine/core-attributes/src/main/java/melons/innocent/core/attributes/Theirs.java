package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.List;
import java.util.Set;

/**
 * A stage that asks for attributes of another existence: the one an earlier stage was told the identity of, as the
 * {@code which}th thing of stage {@code told}. So what holds a thing, or what it is attached to, is reached from an
 * attribute of its own and from nowhere else.
 */
public record Theirs(int told, int which, List<Attribute> all) implements Stage {

    public Theirs {
        all = List.copyOf(all);
    }

    @Override
    public Set<Attribute> may() {
        return Set.copyOf(all);
    }

    @Override
    public List<Ask> asks(final Id self, final Told earlier) {
        final Id whose = earlier.all(told, ValueObject.class).stream()
                .skip(which).findFirst().map(Id.class::cast).orElseThrow();
        return all.stream().map(one -> new Ask(whose, one)).toList();
    }
}
