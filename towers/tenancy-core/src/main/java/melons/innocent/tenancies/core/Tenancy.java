package melons.innocent.tenancies.core;

import com.example.fxsuite.existence.Spaces;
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
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.towers.core.AttachedKind;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.BlocksOfFaces;
import melons.innocent.towers.core.BoxesOfFaces;
import melons.innocent.towers.core.Standable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A tenancy as a kind of existence: a part of a building let to somebody, an existence by itself with an address of
 * its own, which is fitted out within its room as renovation is. Its frame is its own: across along its front, up,
 * and along from its front, which faces the least along, to its back; its middle on its lowest floor at its room's
 * middle. What must be given of one is the room it is let, what passes through or bounds that room which it may not
 * touch, and the levels of its floors, all in that frame; as usual it has a front of glass with a way in 140 cm wide
 * in its middle under a fascia 3 m up, no stair, a plain pale board and nothing in its rooms. From those its faces are
 * worked out, and from its faces its boxes and its solid shape. It reads no other existence: what building it is in,
 * and where that stands, is the scene's alone.
 */
public record Tenancy() implements Standable {

    @Override
    public Kind kind() {
        return new Kind("tenancies");
    }

    public Attribute room() {
        return its("room");
    }

    public Attribute kept() {
        return its("kept");
    }

    public Attribute levels() {
        return its("levels");
    }

    public Attribute front() {
        return its("front");
    }

    public Attribute stair() {
        return its("stair");
    }

    public Attribute sign() {
        return its("sign");
    }

    public Attribute fitout() {
        return its("fitout");
    }

    @Override
    public Attribute attached() {
        return its("attached");
    }

    @Override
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
    public Map<Attribute, Slot> all() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(room(), new Slot(Room.class, new Source.Given()));
        slots.put(kept(), new Slot(Kept.class, new Source.Given()));
        slots.put(levels(), new Slot(Levels.class, new Source.Given()));
        slots.put(front(), new Slot(Front.class, new Source.Usual(new Front.Glazed(140, 0, 300))));
        slots.put(stair(), new Slot(Stair.class, new Source.Usual(new Stair.None())));
        slots.put(sign(), new Slot(Signage.class, new Source.Usual(new Signage(new Signs.Board("", 0.9,
                0.9, 0.86)))));
        slots.put(fitout(), new Slot(Fitout.class, new Source.Usual(new Fitout.Bare())));
        slots.put(attached(), new Slot(Attachments.class, new Source.Usual(new Attachments(List.of()))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new TenancyFacesOf(room(), kept(), levels(),
                front(), stair(), sign(), fitout()))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new BoxesOfFaces(faces()))));
        slots.put(solid(), new Slot(Blocks.class, new Source.Derived(new BlocksOfFaces(faces()))));
        return slots;
    }

    @Override
    public List<AttachedKind> kinds() {
        return List.of();
    }

    @Override
    public Offers offers() {
        return new Offers(new Spaces.Unit(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
    }

    @Override
    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Blocks.class)
                .and(new Aspects.SurfaceLayout(), Faces.class);
    }

    @Override
    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }

    /** The renovation one of them is, told its own attributes by {@code its}: for the check of it, before it is let. */
    public Renovation renovation(final Function<Attribute, ValueObject> its) {
        return new Renovation((Room) its.apply(room()), (Kept) its.apply(kept()), (Levels) its.apply(levels()),
                (Front) its.apply(front()), (Stair) its.apply(stair()), (Signage) its.apply(sign()),
                (Fitout) its.apply(fitout()));
    }
}
