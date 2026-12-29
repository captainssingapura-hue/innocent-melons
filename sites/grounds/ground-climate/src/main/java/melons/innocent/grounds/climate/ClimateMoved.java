package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/** A climate as it is moved: so many degrees warmer, and so many times as wet, as the shift over the place says. */
record ClimateMoved(Attribute climate, Attribute shift) implements Derivation {

    @Override
    public String name() {
        return "the climate moved";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(climate, shift)), new Theirs(0, 1, List.of(new Shift().warmer(), new Shift()
                .wetter())));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> by = told.all(1, ValueObject.class);
        return ((Climate) told.all(0, ValueObject.class).getFirst()).moved(((Warmer) by.get(0)).by(),
                ((Wetter) by.get(1)).as());
    }
}
