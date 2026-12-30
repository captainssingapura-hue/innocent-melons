package melons.innocent.grounds.core.growing;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.grounds.core.Relief;

import java.util.List;

/** What would grow on a land, from the land alone. */
record WildOf(Attribute land) implements Derivation {

    @Override
    public String name() {
        return "what would grow on a land";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(land)));
    }

    @Override
    public ValueObject computed(final Told told) {
        return new Wild(told.one(0, Relief.class));
    }
}
