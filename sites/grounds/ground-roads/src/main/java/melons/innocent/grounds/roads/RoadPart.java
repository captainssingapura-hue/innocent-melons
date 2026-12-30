package melons.innocent.grounds.roads;

import com.example.fxsuite.existence.Elements;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.aspects.Contracts;
import melons.innocent.core.aspects.Offers;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.scene.Boxes;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Strip;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.CarrierType;

import java.util.HashMap;
import java.util.Map;

/**
 * A part of a road's section as a kind of existence: given the section's specification, and from where to where along
 * it the part is, and what it has besides its pavement. Whoever supports it asks for its underside. It knows nothing of
 * that, nor of the land.
 */
public record RoadPart() implements Paved {

    public Kind kind() {
        return new Kind("road part");
    }

    /** The section's specification. */
    public Attribute stated() {
        return its("stated");
    }

    /** From where to where along it. */
    public Attribute reach() {
        return its("reach");
    }

    /** How finely it is told: what it is made of, not what it is. */
    public Attribute fineness() {
        return its("fineness");
    }

    /** What it has besides its pavement. */
    public Attribute dressing() {
        return its("dressing");
    }

    /** What it is surfaced with. */
    public Attribute surfacing() {
        return its("surfacing");
    }

    /** What carries it. */
    public Attribute carried() {
        return its("carried");
    }

    /** Its pavement's top, over the sea. */
    @Override
    public Attribute top() {
        return its("top");
    }

    /** Its underside, over the sea. */
    @Override
    public Attribute underside() {
        return its("underside");
    }

    public Attribute boxes() {
        return its("boxes");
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
        slots.put(stated(), new Slot(Section.class, new Source.Given()));
        slots.put(reach(), new Slot(Reach.class, new Source.Given()));
        slots.put(fineness(), new Slot(Fineness.class, new Source.Usual(new Fineness())));
        slots.put(dressing(), new Slot(Dressing.class, new Source.Usual(new Dressing())));
        slots.put(surfacing(), new Slot(Surfacing.class, new Source.Usual(new Surfacing())));
        slots.put(carried(), new Slot(Carried.class, new Source.Usual(new Carried(CarrierType.EARTH))));
        slots.put(top(), new Slot(Breadth.class, new Source.Derived(new TopOf(stated(), reach(), fineness()))));
        slots.put(underside(), new Slot(Strip.class, shape(PartShapeOf.Which.UNDERSIDE)));
        slots.put(boxes(), new Slot(Boxes.class, shape(PartShapeOf.Which.BOXES)));
        slots.put(solid(), new Slot(Mass.class, shape(PartShapeOf.Which.SOLID)));
        slots.put(faces(), new Slot(Faces.class, shape(PartShapeOf.Which.FACES)));
        return slots;
    }

    private Source shape(final PartShapeOf.Which which) {
        return new Source.Derived(new PartShapeOf(top(), stated(), reach(), dressing(), carried(), surfacing(),
                which));
    }

    public Offers offers() {
        return new Offers(new Elements.Platform(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
    }

    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Mass.class).and(
                new Aspects.SurfaceLayout(), Faces.class);
    }

    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
