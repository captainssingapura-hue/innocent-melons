package melons.innocent.grounds.core;

import com.example.fxsuite.existence.Uses;
import melons.innocent.core.aspects.Offers;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.scene.Boxes;
import melons.innocent.physics.existences.Aspects;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A garden as a kind of existence, its ground alone: a box of soil whose top is shaped, in the manner of the gardens
 * of Suzhou, with the basin of a pond in its middle, a promontory into it and a hill behind, and an enclosure to hold
 * it. No water, rock, plant or building: those are features, and features come after. Its leaves are its size, its
 * shaping and what holds it, each with what is usual; its surface, its pieces and every aspect are worked out from
 * them.
 */
public record Garden() implements Fixture {

    @Override
    public Kind kind() {
        return new Kind("garden");
    }

    public Attribute size() {
        return its("size");
    }

    public Attribute shaping() {
        return its("shaping");
    }

    public Attribute holding() {
        return its("holding");
    }

    public Attribute surface() {
        return its("surface");
    }

    @Override
    public Attribute pieces() {
        return its("pieces");
    }

    @Override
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

    @Override
    public List<PitchFitting> fittings() {
        return List.of();
    }

    /**
     * The usual shaping, after a garden of Suzhou: a pond's basin of three hollows run together in its middle; a small
     * promontory standing out into it from the near side, where a pavilion would stand; and behind the pond a hill of
     * two rises, with a shoulder coming down beside the water.
     */
    public Shaping usual() {
        return new Shaping(350, 100, List.of(new Mound(0, -4.0 / 30, 0.75, -0.08),
                new Mound(-0.35, -13.0 / 30, 0.45, -0.06), new Mound(0.4, 5.0 / 30, 0.4, -0.055),
                new Mound(0.45, -0.5, 0.3, 0.075), new Mound(-0.3, 20.0 / 30, 0.475, 0.25),
                new Mound(0.25, 22.0 / 30, 0.375, 0.175), new Mound(-0.7, 0.2, 0.275, 0.09)));
    }

    @Override
    public Map<Attribute, Slot> all() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(size(), new Slot(GardenSize.class, new Source.Usual(new GardenSize(6_000, 4_000))));
        slots.put(shaping(), new Slot(Shaping.class, new Source.Usual(usual())));
        slots.put(holding(), new Slot(Holding.class, new Source.Usual(new Holding.Enclosed(30, 30, 45))));
        slots.put(surface(), new Slot(Surface.class, new Source.Derived(new GardenGroundOf(size(), shaping(),
                false))));
        slots.put(pieces(), new Slot(Pieces.class, new Source.Derived(new GardenGroundOf(size(), shaping(), true))));
        slots.put(attached(), new Slot(Fixtures.class, new Source.Usual(new Fixtures(List.of()))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new PitchAspectOf(pieces(), surface(), holding(),
                PitchAspectOf.Which.BOXES))));
        slots.put(solid(), new Slot(Heap.class, new Source.Derived(new PitchAspectOf(pieces(), surface(), holding(),
                PitchAspectOf.Which.SOLID))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new PitchAspectOf(pieces(), surface(), holding(),
                PitchAspectOf.Which.FACES))));
        return slots;
    }

    @Override
    public Offers offers() {
        return new Offers(new Uses.Garden(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
    }
}
