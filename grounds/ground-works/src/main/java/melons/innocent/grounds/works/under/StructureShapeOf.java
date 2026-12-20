package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.scene.Boxes;
import melons.innocent.grounds.core.Strip;

import java.util.List;

/**
 * An aspect of a bridge or of a tunnel, from its surface and what is stated of it, and from nothing of the land: in
 * its own frame, which begins at the left corner of where its surface begins.
 */
record StructureShapeOf(Attribute bed, Attribute stated, Which which) implements Derivation {

    /** Which aspect. */
    enum Which { DUG, BOXES, SOLID, FACES }

    @Override
    public String name() {
        return "an aspect of what is built: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(bed, stated)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Strip there = (Strip) own.get(0);
        final Strip bed = there.from(there.left().getFirst());
        final Standing built = switch ((Supporting) own.get(1)) {
            case Bridge bridge -> new Built(bridge, bed);
            case BoxTunnel box -> new BuiltBox(box, bed);
            case RoundTunnel round -> new BuiltRound(round, bed);
            case Earthwork earth -> throw new IllegalArgumentException(earth.name() + " is of earth, and not built");
        };
        return switch (which) {
            case DUG -> built.dug();
            case BOXES -> new Boxes(built.solid().boxes());
            case SOLID -> built.solid();
            case FACES -> built.faces();
        };
    }
}
