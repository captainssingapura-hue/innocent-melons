package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;

import java.util.List;

/**
 * The shape, or the boxes, of a thing that is all faces: a block or a box to each piece of them. Paint is no solid, so
 * what is only painted has no shape at all, and nobody is stopped by a line.
 */
public record ShapeOfFaces(Attribute faces, boolean solid, boolean exact) implements Derivation {

    @Override
    public String name() {
        return exact ? "the shape of what is all faces" : "the boxes of what is all faces";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(faces)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<Bounds> all = told.one(0, Faces.class).panels().stream().map(piece -> piece.box()).toList();
        return exact ? new Blocks(solid ? all : List.of()) : new Boxes(all);
    }
}
