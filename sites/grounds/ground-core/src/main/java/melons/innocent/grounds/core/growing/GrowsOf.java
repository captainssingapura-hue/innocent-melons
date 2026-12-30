package melons.innocent.grounds.core.growing;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/** What grows on a block's ground: it asks the flora what would, and has as much of that as its ground lets grow. */
record GrowsOf(Attribute flora, Attribute its) implements Derivation {

    @Override
    public String name() {
        return "what grows on a block's own ground";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(flora, its)), new Theirs(0, 0, List.of(new Flora().wild())));
    }

    @Override
    public ValueObject computed(final Told told) {
        return new Rooted(told.one(1, Wild.class), (Its) told.all(0, ValueObject.class).get(1));
    }
}
