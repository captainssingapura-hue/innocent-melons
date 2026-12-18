package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.aspects.Contracts;
import melons.innocent.core.aspects.Offers;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Massed;
import melons.innocent.physics.existences.Aspects;

import java.util.List;
import java.util.Map;

/**
 * A kind of made ground that is installed wherever it fits: a pitch, a garden. Whoever lays one out asks this and never
 * which kind it is.
 */
public interface Fixture {

    Kind kind();

    /** Every attribute it and what is fitted to it have, and where each comes from. */
    Map<Attribute, Slot> all();

    /** Which aspects it offers, and by which attribute. */
    Offers offers();

    /** What it is said piecewise as. */
    Attribute pieces();

    /** What is attached to it and where. */
    Attribute attached();

    /** The kinds of thing that are fitted to it. */
    List<PitchFitting> fittings();

    /** What answers each aspect, for any of them. */
    default Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Massed.class)
                .and(new Aspects.SurfaceLayout(), Faces.class);
    }

    /** One of them, called {@code address}, with what is otherwise with it than is usual. */
    default Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
