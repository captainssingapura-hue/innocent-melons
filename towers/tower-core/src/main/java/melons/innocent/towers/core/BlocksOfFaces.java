package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.scene.Blocks;

import java.util.List;

/** What a thing is made of, as blocks: a block to each piece of its faces, where those are all there is to it. */
public record BlocksOfFaces(Attribute faces) implements Derivation {

    @Override
    public String name() {
        return "the blocks of what is all faces";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(faces)));
    }

    @Override
    public ValueObject computed(final Told told) {
        return new Blocks(told.one(0, Faces.class).panels().stream().map(piece -> piece.box()).toList());
    }
}
