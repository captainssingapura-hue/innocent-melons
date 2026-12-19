package melons.innocent.grounds.core;

import com.example.fxsuite.existence.Spaces;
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
 * A tile of natural land as a kind of existence: a box of ground that nature built, one of a stack. It is given the
 * relief it is a tile of and where in the stack it is, and nothing else; its surface, its pieces and every aspect are
 * worked out from those two. It knows no other tile: tiles meet because each takes its surface from the one relief.
 */
public record Tile() implements Fixture {

    @Override
    public Kind kind() {
        return new Kind("tile");
    }

    public Attribute relief() {
        return its("relief");
    }

    public Attribute at() {
        return its("at");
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

    @Override
    public Map<Attribute, Slot> all() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(relief(), new Slot(Relief.class, new Source.Usual(new Relief())));
        slots.put(at(), new Slot(TileAt.class, new Source.Given()));
        slots.put(holding(), new Slot(Holding.class, new Source.Usual(new Holding.Bare())));
        slots.put(surface(), new Slot(Surface.class, new Source.Derived(new TileGroundOf(relief(), at(), false))));
        slots.put(pieces(), new Slot(Pieces.class, new Source.Derived(new TileGroundOf(relief(), at(), true))));
        slots.put(attached(), new Slot(Fixtures.class, new Source.Usual(new Fixtures(List.of()))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new PitchAspectOf(pieces(), surface(), holding(),
                PitchAspectOf.Which.BOXES))));
        slots.put(solid(), new Slot(Heap.class, new Source.Derived(new PitchAspectOf(pieces(), surface(), holding(),
                PitchAspectOf.Which.SOLID))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new TileFacesOf(relief(), at(), surface()))));
        return slots;
    }

    @Override
    public Offers offers() {
        return new Offers(new Spaces.Grounds(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
    }
}
