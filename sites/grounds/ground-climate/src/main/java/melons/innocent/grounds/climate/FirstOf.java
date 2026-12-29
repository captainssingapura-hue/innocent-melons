package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;

import java.util.List;
import java.util.Optional;

/**
 * The first of several attributes that has a value: each may be {@linkplain Perhaps none}, and all say the same kind of
 * thing, the one that is to have its way before the others. All of them are read, whichever it is. Where none has a
 * value there is none, and it says so.
 *
 * @param of those, in the order they are gone by
 */
public record FirstOf(List<Attribute> of) implements Derivation {

    public FirstOf {
        of = List.copyOf(of);
        if (of.isEmpty()) {
            throw new IllegalArgumentException("the first of none is none");
        }
    }

    @Override
    public String name() {
        return "the first of those that there is";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(of));
    }

    @Override
    public ValueObject computed(final Told told) {
        return told.all(0, Perhaps.class).stream().map(Perhaps::value).flatMap(Optional::stream).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("there is none of " + of));
    }
}
