package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.scene.Boxes;
import melons.innocent.grounds.core.Strip;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.dressing.Dressing;

import java.util.List;

/**
 * An aspect of a part of a section, from its top, its lanes and what it is dressed with: the pavement between its two
 * edges, as thick everywhere, with a kerb along either, a barrier beyond that, and its lines. Its underside is the
 * pavement's and its kerbs', and is over the sea; the others are in its own frame, which begins at the left corner of
 * where the pavement begins.
 */
record PartShapeOf(Attribute top, Attribute stated, Attribute reach, Attribute dressing, Attribute carried,
                   Which which)
        implements Derivation {

    private static final double METRE = 100;

    /** Which aspect. */
    enum Which { UNDERSIDE, BOXES, SOLID, FACES }

    @Override
    public String name() {
        return "an aspect of a part of a road: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(top, stated, reach, dressing, carried)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Strip over = (Strip) given.get(0);
        final double thick = new Pavement().thick();
        final double begins = ((Reach) given.get(2)).from() * METRE;
        final Dressed dressed = new Dressed(over.from(over.left().getFirst()), (Dressing) given.get(3), ((Carried) given
                .get(4)).on(), thick, begins);
        return switch (which) {
            case UNDERSIDE -> new Strip(over.leftward(0, dressed.kerb(false)).left(), over.rightward(0, dressed.kerb(
                    true)).right()).raised(-thick);
            case BOXES -> new Boxes(dressed.solid().boxes());
            case SOLID -> dressed.solid();
            case FACES -> new Faces(List.of(), dressed.faces(((PlainSection) given.get(1)).lanes()));
        };
    }
}
