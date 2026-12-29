package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/** How warm it is, from the climate and the month. */
record WarmthOf(Attribute climate, Attribute season) implements Derivation {

    @Override
    public String name() {
        return "warmth by the month";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(climate, season)), new Theirs(0, 1, List.of(new Season().month())));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Climate here = (Climate) told.all(0, ValueObject.class).getFirst();
        return new Warmth(here.warm().in(told.one(1, Month.class)), here.high());
    }
}
