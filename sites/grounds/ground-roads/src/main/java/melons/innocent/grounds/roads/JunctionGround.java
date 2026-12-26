package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.faces.Faces;
import melons.innocent.grounds.core.Area;
import melons.innocent.grounds.core.Mass;
import melons.innocent.road.sections.JunctionSection;

import java.util.HashMap;
import java.util.Map;

/**
 * A junction's ground as a kind of existence: given its specification, all there is of it follows. Whoever supports it
 * asks for its underside. It knows nothing of that, nor of the land.
 */
public record JunctionGround() implements Paved {

    public Kind kind() {
        return new Kind("junction");
    }

    /** The junction's specification. */
    public Attribute stated() {
        return its("stated");
    }

    @Override
    public Attribute top() {
        return its("top");
    }

    @Override
    public Attribute underside() {
        return its("underside");
    }

    @Override
    public Attribute solid() {
        return its("solid");
    }

    @Override
    public Attribute faces() {
        return its("faces");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    @Override
    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(stated(), new Slot(JunctionSection.class, new Source.Given()));
        slots.put(top(), new Slot(Area.class, new Source.Derived(new JunctionTopOf(stated()))));
        slots.put(underside(), new Slot(Area.class, shape(JunctionShapeOf.Which.UNDERSIDE)));
        slots.put(solid(), new Slot(Mass.class, shape(JunctionShapeOf.Which.SOLID)));
        slots.put(faces(), new Slot(Faces.class, shape(JunctionShapeOf.Which.FACES)));
        return slots;
    }

    private Source shape(final JunctionShapeOf.Which which) {
        return new Source.Derived(new JunctionShapeOf(top(), which));
    }

    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
