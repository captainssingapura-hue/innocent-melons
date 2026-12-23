package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;

import java.util.List;

/** What is read off what a thing is made of: how its faces are laid out, or the boxes it is inside. */
public record FabricReadOf(Attribute fabric, Read read) implements Derivation {

    /** Which of the two. */
    public enum Read {
        FACES, BOXES
    }

    @Override
    public String name() {
        return "the " + read.name().toLowerCase() + " of what it is made of";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(fabric)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Fabric made = told.one(0, Fabric.class);
        return read == Read.FACES ? made.faces() : made.round();
    }
}
