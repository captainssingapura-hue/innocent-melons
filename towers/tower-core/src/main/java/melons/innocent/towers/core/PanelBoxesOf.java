package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;

import melons.innocent.core.scene.Boxes;

import java.util.List;

/** The boxes a panel is inside, in its own frame: one round each piece of it, and none where it is not there. */
public record PanelBoxesOf(Attribute cell, Attribute state, Half half) implements Derivation {

    @Override
    public String name() {
        return "the boxes of a panel's " + half.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(cell, state)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        return new Boxes(new Glazed((Cell) given.get(0)).pieces((PanelState) given.get(1), half).stream().map(
                piece -> piece.box()).toList());
    }
}
