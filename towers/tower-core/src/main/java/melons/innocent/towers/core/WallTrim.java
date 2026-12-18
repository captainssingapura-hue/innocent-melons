package melons.innocent.towers.core;

import com.example.fxsuite.existence.Elements;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.aspects.Offers;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.physics.existences.Aspects;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * A trim of a tower's walls as an existence of its own, attached to the tower: what runs along the top of a side, or
 * stands up a corner. Given what it is attached to and where on it; how its faces are laid out it has from the tower's
 * skeleton, envelope, top and corners, and its shape and its boxes from its faces, being all faces.
 */
public record WallTrim(Tower tower) implements AttachedKind {

    @Override
    public Kind kind() {
        return new Kind("wall trim");
    }

    public Attribute of() {
        return its("of");
    }

    public Attribute where() {
        return its("where");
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

    @Override
    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(of(), new Slot(Id.class, new Source.Given()));
        slots.put(where(), new Slot(TrimAt.class, new Source.Given()));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new TrimFacesOf(of(), where(), tower.skeleton(),
                tower.envelope(), tower.top(), tower.corners(), tower.built()))));
        slots.put(solid(), new Slot(Blocks.class, new Source.Derived(new BlocksOfFaces(faces()))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new BoxesOfFaces(faces()))));
        return slots;
    }

    @Override
    public Offers offers() {
        return new Offers(new Elements.Spandrel(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
    }

    @Override
    public Umbrella inScene(final Function<Attribute, ValueObject> its, final Seat seat) {
        final List<Panel> seated = ((Faces) its.apply(faces())).panels().stream().map(piece -> new Panel(
                seat.out(piece.box()), piece.cover())).toList();
        // where the envelope has not come to it yet there is nothing of it, and it keeps a place all the same
        return seated.isEmpty() ? new TrimInScene(seated, seat.out(new Made().box(0, 1, 0, 1, 0, 1)))
                : new TrimInScene(seated);
    }

    @Override
    public Optional<Existence> made(final Id id) {
        final int at = id.address().lastIndexOf(ON);
        if (!id.kind().equals(kind()) || at < 0) {
            return Optional.empty();
        }
        return Optional.of(new Existence(id, Map.of(of(), new Id(tower.kind(), id.address().substring(0, at)),
                where(), new TrimAt(TrimAt.Part.TOP, Side.FRONT, false).named(id.address().substring(at
                        + ON.length())))));
    }
}
