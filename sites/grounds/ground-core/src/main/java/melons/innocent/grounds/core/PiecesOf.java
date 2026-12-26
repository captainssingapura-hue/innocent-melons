package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A pitch said piecewise, from its size and its layers: a level slab to each layer, the whole pitch and its margin
 * wide, the topmost's top where height is nothing. Its own frame has its middle over nothing.
 */
public record PiecesOf(Attribute size, Attribute layers) implements Derivation {

    @Override
    public String name() {
        return "the pieces of a pitch";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(size, layers)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final PitchSize pitch = (PitchSize) given.get(0);
        final Layers laid = (Layers) given.get(1);
        final double across = pitch.width() / 2 + pitch.margin();
        final double along = pitch.length() / 2 + pitch.margin();
        final List<Piece> pieces = new ArrayList<>();
        double top = 0;
        for (final Layer layer : laid.all()) {
            pieces.add(new Piece(new Bounds(new Spot(-across, top - layer.thick(), -along), new Spot(across, top,
                    along)), layer.of()));
            top -= layer.thick();
        }
        return new Pieces(new Bounds(new Spot(-across, -laid.deep(), -along), new Spot(across, 0, along)), pieces);
    }
}
