package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/**
 * The state a panel is set in beforehand: asked, for where it is, of the one status that the building it is attached to
 * has for all its panels.
 */
public record StateOf(Attribute of, Attribute where, Attribute status) implements Derivation {

    @Override
    public String name() {
        return "the state of a wall panel";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(of, where)), new Theirs(0, 0, List.of(status)));
    }

    @Override
    public ValueObject computed(final Told told) {
        return told.one(1, Status.class).of((Where) told.all(0, ValueObject.class).get(1));
    }
}
