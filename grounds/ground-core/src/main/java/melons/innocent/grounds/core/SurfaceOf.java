package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;

import java.util.List;

/** The surface of a pitch, from its pieces: the four corners of its box's top, and the lines round them. */
public record SurfaceOf(Attribute pieces) implements Derivation {

    @Override
    public String name() {
        return "the surface of a pitch";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(pieces)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Bounds box = told.one(0, Pieces.class).box();
        final double top = box.most().up();
        // level, so its four corners say all of it
        return new Lined(box, Math.max(box.most().across() - box.least().across(), box.most().along()
                - box.least().along()), (across, along) -> top).surface();
    }
}
