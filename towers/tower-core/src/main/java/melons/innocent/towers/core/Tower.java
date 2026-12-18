package melons.innocent.towers.core;

import com.example.fxsuite.existence.Buildings;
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
import melons.innocent.physics.existences.Aspects;

import java.util.HashMap;
import java.util.Map;

/**
 * The tower as a kind of existence: its attributes, where each comes from, and which of them answer which aspect. Six
 * are leaves, each with what is usual, so a tower says only what is otherwise with it; the skeleton is worked out
 * from three of them, and every aspect from the skeleton and the rest, none from another aspect.
 */
public record Tower() {

    public Kind kind() {
        return new Kind("tower");
    }

    public Attribute footprint() {
        return its("footprint");
    }

    public Attribute storeys() {
        return its("storeys");
    }

    public Attribute core() {
        return its("core");
    }

    public Attribute envelope() {
        return its("envelope");
    }

    public Attribute built() {
        return its("built");
    }

    public Attribute wear() {
        return its("wear");
    }

    public Attribute skeleton() {
        return its("skeleton");
    }

    public Attribute boxes() {
        return its("boxes");
    }

    public Attribute faces() {
        return its("faces");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    /** Every attribute it has, and where each comes from. */
    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(footprint(), new Slot(Footprint.class, new Source.Usual(new Footprint(6, 6, 500))));
        slots.put(storeys(), new Slot(Storeys.class, new Source.Usual(new Storeys(20, 450, 390))));
        slots.put(core(), new Slot(CoreSize.class, new Source.Usual(new CoreSize(1_000, 1_000))));
        slots.put(envelope(), new Slot(Envelope.class, new Source.Usual(new Envelope.CurtainWall())));
        slots.put(built(), new Slot(Built.class, new Source.Usual(new Built(1))));
        slots.put(wear(), new Slot(Wear.class, new Source.Usual(new Wear(0, 1))));
        slots.put(skeleton(), new Slot(Skeleton.class, new Source.Derived(new SkeletonOf(footprint(), storeys(),
                core()))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new BoxesOf(skeleton(), built()))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new FacesOf(skeleton(), envelope(), built(),
                wear()))));
        return slots;
    }

    /** Which aspects it offers, and by which attribute. */
    public Offers offers() {
        return new Offers(new Buildings.OfficeTower(), Map.of(new Aspects.BoxModel(), boxes(),
                new Aspects.SurfaceLayout(), faces()));
    }

    /** What answers each aspect that there is a contract for so far. */
    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SurfaceLayout(), Faces.class);
    }

    /** One of them, called {@code address}, with what is otherwise with it than is usual. */
    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
