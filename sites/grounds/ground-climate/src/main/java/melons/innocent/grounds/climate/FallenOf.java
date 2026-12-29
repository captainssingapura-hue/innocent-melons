package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/** What has just fallen as snow and has not been blown or melted off anything yet. */
record FallenOf(Attribute climate, Attribute season, Attribute weather) implements Derivation {

    @Override
    public String name() {
        return "snow by the weather";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(climate, season, weather)), new Theirs(0, 1, List.of(new Season().month())),
                new Theirs(0, 2, List.of(new Weather().fresh())));
    }

    @Override
    public ValueObject computed(final Told told) {
        final SnowYear year = new SnowYear((Climate) told.all(0, ValueObject.class).getFirst());
        final Month month = told.one(1, Month.class);
        final double fresh = told.one(2, Fresh.class).deep();
        return new Snow(high -> fresh * year.asSnow(month, high));
    }
}
