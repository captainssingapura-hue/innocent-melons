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
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Trench;
import melons.innocent.physics.existences.Aspects;

import java.util.HashMap;
import java.util.Map;

/**
 * The groundwork of a road's section as a kind of existence: given what is stated of it, which is all its shape; and
 * the land as it lies, of which only what is seen of its earth is asked. It knows nothing of the road.
 */
public record RoadGroundwork() {

    public Kind kind() {
        return new Kind("road groundwork");
    }

    /** What is stated of it. */
    public Attribute stated() {
        return its("stated");
    }

    public Attribute land() {
        return its("land");
    }

    /** How high over the sea the land begins. */
    public Attribute datum() {
        return its("datum");
    }

    /** What it digs out of the land. */
    public Attribute dug() {
        return its("dug");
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
        slots.put(stated(), new Slot(Bed.class, new Source.Given()));
        slots.put(land(), new Slot(Relief.class, new Source.Given()));
        slots.put(datum(), new Slot(Datum.class, new Source.Given()));
        slots.put(dug(), new Slot(Trench.class, shape(BedShapeOf.Which.DUG)));
        slots.put(boxes(), new Slot(Boxes.class, shape(BedShapeOf.Which.BOXES)));
        slots.put(solid(), new Slot(Mass.class, shape(BedShapeOf.Which.SOLID)));
        slots.put(faces(), new Slot(Faces.class, shape(BedShapeOf.Which.FACES)));
        return slots;
    }

    private Source shape(final BedShapeOf.Which which) {
        return new Source.Derived(new BedShapeOf(stated(), land(), datum(), which));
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
