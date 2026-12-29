package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/** How thick ice is on still water, from the climate over the year and the month. */
record IceOf(Attribute climate, Attribute season) implements Derivation {

    @Override
    public String name() {
        return "ice by the year";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(climate, season)), new Theirs(0, 1, List.of(new Season().month())));
    }

    @Override
    public ValueObject computed(final Told told) {
        return new Ice(new IceYear((Climate) told.all(0, ValueObject.class).getFirst()), told.one(1, Month.class));
    }
}
