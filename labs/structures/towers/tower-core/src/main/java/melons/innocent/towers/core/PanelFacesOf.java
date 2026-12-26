package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;

import melons.innocent.core.faces.Faces;

import java.util.List;

/** How a panel's faces are laid out in its own frame, from the opening it fills and its state. */
public record PanelFacesOf(Attribute cell, Attribute state, Half half) implements Derivation {

    @Override
    public String name() {
        return "the faces of a panel's " + half.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(cell, state)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        return new Faces(new Glazed((Cell) given.get(0)).pieces((PanelState) given.get(1), half));
    }
}
