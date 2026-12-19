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
import melons.innocent.physics.existences.Aspects;
import melons.innocent.road.sections.Section;

import java.util.HashMap;
import java.util.Map;

/**
 * A road's section as a kind of existence: given its specification, and nothing else. It knows nothing of the land nor
 * of the groundwork it lies on.
 */
public record RoadSection() {

    public Kind kind() {
        return new Kind("road section");
    }

    /** Its specification. */
    public Attribute stated() {
        return its("stated");
    }

    public Attribute boxes() {
        return its("boxes");
    }

    public Attribute solid() {
        return its("solid");
    }

    public Attribute faces() {
        return its("faces");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(stated(), new Slot(Section.class, new Source.Given()));
        slots.put(boxes(), new Slot(Boxes.class, shape(SectionShapeOf.Which.BOXES)));
        slots.put(solid(), new Slot(Mass.class, shape(SectionShapeOf.Which.SOLID)));
        slots.put(faces(), new Slot(Faces.class, shape(SectionShapeOf.Which.FACES)));
        return slots;
    }

    private Source shape(final SectionShapeOf.Which which) {
        return new Source.Derived(new SectionShapeOf(stated(), which));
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
