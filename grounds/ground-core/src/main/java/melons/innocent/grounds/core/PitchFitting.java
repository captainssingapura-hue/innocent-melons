package melons.innocent.grounds.core;

import com.example.fxsuite.existence.Elements;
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

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Something fitted to a pitch as an existence of its own, attached to the pitch: its lines, or a goal. Given only
 * what it is attached to; how its faces are laid out it has from the size of that pitch, and its shape and its boxes
 * from its faces. A goal is solid and stops whoever walks into it; lines are paint, and stop nobody.
 */
public record PitchFitting(Pitch pitch, Fitting fitting) {

    /** What parts the name of a fitting from its pitch's address. */
    private static final String ON = " / ";

    public Kind kind() {
        return new Kind(fitting == Fitting.LINES ? "pitch lines" : "goal");
    }

    public Attribute of() {
        return its("of");
    }

    public Attribute faces() {
        return its("faces");
    }

    public Attribute solid() {
        return its("solid");
    }

    public Attribute boxes() {
        return its("boxes");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    /** Every attribute it has, and where each comes from. */
    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(of(), new Slot(Id.class, new Source.Given()));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new FittingFacesOf(of(), pitch.size(), fitting))));
        slots.put(solid(), new Slot(Blocks.class, new Source.Derived(new ShapeOfFaces(faces(),
                fitting == Fitting.GOAL, true))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new ShapeOfFaces(faces(), true, false))));
        return slots;
    }

    /** Which aspects it offers, and by which attribute. */
    public Offers offers() {
        return new Offers(fitting == Fitting.LINES ? new Elements.Marking() : new Elements.Barrier(), Map.of(
                new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(), solid(), new Aspects.SurfaceLayout(),
                faces()));
    }

    /** Who the one called {@code name} on {@code on} is. */
    public Id id(final Id on, final String name) {
        return new Id(kind(), on.address() + ON + name);
    }

    /** The one that {@code id} names, if it names one of this kind: made from its name alone. */
    public Optional<Existence> made(final Id id) {
        final int at = id.address().lastIndexOf(ON);
        return id.kind().equals(kind()) && at > 0 ? Optional.of(new Existence(id, Map.of(of(), new Id(
                pitch.kind(), id.address().substring(0, at))))) : Optional.empty();
    }
}
