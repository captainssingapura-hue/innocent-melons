package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;

import java.util.List;

/**
 * An aspect of a pitch, from its pieces: the one box it is; its own shape, a block to each piece; or how its faces are
 * laid out, a piece of them to each piece of it, in what that piece is of.
 */
public record PitchAspectOf(Attribute pieces, Which which) implements Derivation {

    /** Which aspect. */
    public enum Which { BOXES, SOLID, FACES }

    @Override
    public String name() {
        return "the " + which.name().toLowerCase() + " of a pitch";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(pieces)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Pieces said = told.one(0, Pieces.class);
        return switch (which) {
            case BOXES -> new Boxes(List.of(said.box()));
            case SOLID -> new Blocks(said.all().stream().map(Piece::shape).toList());
            case FACES -> new Faces(said.all().stream().map(piece -> new Panel(piece.shape(), new Cover(
                    piece.of().material()))).toList());
        };
    }
}
