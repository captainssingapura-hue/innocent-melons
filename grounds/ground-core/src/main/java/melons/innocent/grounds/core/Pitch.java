package melons.innocent.grounds.core;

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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A football pitch as a kind of existence: a piece of made ground, a box said piecewise. Its two leaves are its size
 * and the layers it is laid in, each with what is usual, so a pitch says only what is otherwise with it. Its pieces are
 * worked out from those, and from its pieces its surface and every aspect; its lines and its goals are attached to it.
 */
public record Pitch() {

    public Kind kind() {
        return new Kind("football pitch");
    }

    public Attribute size() {
        return its("size");
    }

    public Attribute layers() {
        return its("layers");
    }

    public Attribute pieces() {
        return its("pieces");
    }

    public Attribute surface() {
        return its("surface");
    }

    public Attribute attached() {
        return its("attached");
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

    /** The kinds of thing that are fitted to it. */
    public List<PitchFitting> fittings() {
        return List.of(new PitchFitting(this, Fitting.LINES), new PitchFitting(this, Fitting.GOAL));
    }

    /** Every attribute it and its fittings have, and where each comes from. */
    public Map<Attribute, Slot> all() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(size(), new Slot(PitchSize.class, new Source.Usual(new PitchSize(10_500, 6_800, 400))));
        slots.put(layers(), new Slot(Layers.class, new Source.Usual(new Layers(List.of(new Layer(Ground.GRASS, 4),
                new Layer(Ground.ROOTZONE, 30), new Layer(Ground.DRAINAGE, 20), new Layer(Ground.SUBSOIL, 96))))));
        slots.put(pieces(), new Slot(Pieces.class, new Source.Derived(new PiecesOf(size(), layers()))));
        slots.put(surface(), new Slot(Surface.class, new Source.Derived(new SurfaceOf(pieces()))));
        slots.put(attached(), new Slot(Fixtures.class, new Source.Derived(new FixturesOf(size(),
                fittings().get(0).kind(), fittings().get(1).kind()))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new PitchAspectOf(pieces(),
                PitchAspectOf.Which.BOXES))));
        slots.put(solid(), new Slot(Blocks.class, new Source.Derived(new PitchAspectOf(pieces(),
                PitchAspectOf.Which.SOLID))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new PitchAspectOf(pieces(),
                PitchAspectOf.Which.FACES))));
        fittings().forEach(fitting -> slots.putAll(fitting.slots()));
        return slots;
    }

    /** Which aspects it offers, and by which attribute. */
    public Offers offers() {
        return new Offers(new Spaces.Grounds(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
    }

    /** What answers each aspect. */
    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Blocks.class)
                .and(new Aspects.SurfaceLayout(), Faces.class);
    }

    /** One of them, called {@code address}, with what is otherwise with it than is usual. */
    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
