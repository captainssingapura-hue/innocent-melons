package melons.innocent.grounds.works.under;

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
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Tops;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.physics.existences.Aspects;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * An earthwork as a kind of existence: given what is stated of it, what it supports, and the land as it lies, of which
 * only what is seen of its earth is asked. It asks each thing it supports for its underside, and nothing else of it.
 *
 * @param undersides the attribute that is the underside, of each kind of thing that can be supported
 */
public record Earthworks(List<Attribute> undersides) implements Underworks {

    public Earthworks {
        undersides = List.copyOf(undersides);
    }

    public Kind kind() {
        return new Kind("earthwork");
    }

    /** What is stated of it. */
    @Override
    public Attribute stated() {
        return its("stated");
    }

    /** The things it supports. */
    @Override
    public Attribute supported() {
        return its("supported");
    }

    @Override
    public Attribute land() {
        return its("land");
    }

    /** How high over the sea the land begins. */
    @Override
    public Attribute datum() {
        return its("datum");
    }

    /** Its surface, over the sea. */
    @Override
    public Attribute bed() {
        return its("bed");
    }

    /** What it digs out of the land. */
    @Override
    public Attribute dug() {
        return its("dug");
    }

    @Override
    public Attribute takes() {
        return its("takes");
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

    @Override
    public Optional<Attribute> earth() {
        return Optional.of(its("earth"));
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    @Override
    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(stated(), new Slot(Earthwork.class, new Source.Given()));
        slots.put(supported(), new Slot(Supported.class, new Source.Given()));
        slots.put(land(), new Slot(Relief.class, new Source.Given()));
        slots.put(datum(), new Slot(Datum.class, new Source.Given()));
        slots.put(bed(), new Slot(Surfaces.class, new Source.Derived(new BedOf(stated(), supported(), undersides))));
        slots.put(dug(), new Slot(Digs.class, shape(EarthShapeOf.Which.DUG)));
        slots.put(takes(), new Slot(Claim.class, shape(EarthShapeOf.Which.TAKES)));
        slots.put(boxes(), new Slot(Boxes.class, shape(EarthShapeOf.Which.BOXES)));
        slots.put(solid(), new Slot(Mass.class, shape(EarthShapeOf.Which.SOLID)));
        slots.put(faces(), new Slot(Faces.class, shape(EarthShapeOf.Which.FACES)));
        slots.put(its("earth"), new Slot(Tops.class, shape(EarthShapeOf.Which.EARTH)));
        return slots;
    }

    private Source shape(final EarthShapeOf.Which which) {
        return new Source.Derived(new EarthShapeOf(bed(), stated(), land(), datum(), which));
    }

    public Offers offers() {
        return new Offers(new Elements.Platform(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
    }

    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Mass.class).and(
                new Aspects.SurfaceLayout(), Faces.class);
    }

    @Override
    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
