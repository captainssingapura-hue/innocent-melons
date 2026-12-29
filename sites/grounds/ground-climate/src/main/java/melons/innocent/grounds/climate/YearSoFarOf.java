package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/** What the year has given what grows, from the climate and the month. */
record YearSoFarOf(Attribute climate, Attribute season) implements Derivation {

    @Override
    public String name() {
        return "the year by its months";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(climate, season)), new Theirs(0, 1, List.of(new Season().month())));
    }

    @Override
    public ValueObject computed(final Told told) {
        return new GrowthYear((Climate) told.all(0, ValueObject.class).getFirst()).in(told.one(1, Month.class));
    }
}
