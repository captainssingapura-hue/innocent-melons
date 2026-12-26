package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.aspects.Offers;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.towers.core.AttachedKind;
import melons.innocent.towers.core.Seat;
import melons.innocent.towers.core.Side;
import melons.innocent.towers.core.Where;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * A part of what closes a house in, as an existence of its own attached to the house: whatever may go without the
 * house falling. It is given what it is attached to and where on it, and nothing else; what it is made of it has from
 * the house, and its faces and its boxes from that. Nobody writes one down: it is known by its house's address and its
 * place on it. The covering of a roof has its tiles besides, said by figures ({@link Tiled}): they are drawn by
 * whoever draws tiles, and are neither among its faces nor met.
 */
public record Enclosure(House house, Part part) implements AttachedKind {

    @Override
    public Kind kind() {
        return new Kind(part.kind());
    }

    public Attribute of() {
        return its("of");
    }

    public Attribute where() {
        return its("where");
    }

    /** What it is made of, which is its solid shape as well: a {@link Fabric}. */
    public Attribute fabric() {
        return its("fabric");
    }

    public Attribute faces() {
        return its("faces");
    }

    public Attribute boxes() {
        return its("boxes");
    }

    /** How a roof is tiled, a {@link Tiled}: no other part has any. */
    public Attribute tiles() {
        return its("tiles");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    @Override
    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(of(), new Slot(Id.class, new Source.Given()));
        slots.put(where(), new Slot(Where.class, new Source.Given()));
        slots.put(fabric(), new Slot(Fabric.class, new Source.Derived(new EnclosureOf(part, of(), where(),
                part == Part.ROOF ? List.of(tiles()) : List.of(), house))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new FabricReadOf(fabric(),
                FabricReadOf.Read.FACES))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new FabricReadOf(fabric(),
                FabricReadOf.Read.BOXES))));
        if (part == Part.ROOF) {
            slots.put(tiles(), new Slot(Tiled.class, new Source.Derived(new TilesOf(of(), house))));
        }
        return slots;
    }

    @Override
    public Offers offers() {
        return new Offers(part.element(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(), fabric(),
                new Aspects.SurfaceLayout(), faces()));
    }

    @Override
    public Optional<Existence> made(final Id id) {
        final int at = id.address().lastIndexOf(ON);
        if (!id.kind().equals(kind()) || at < 0) {
            return Optional.empty();
        }
        return Optional.of(new Existence(id, Map.of(of(), new Id(house.kind(), id.address().substring(0, at)), where(),
                said(part.where(id.address().substring(at + ON.length()))))));
    }

    /** The place that a part's name says: its side, its storey and its bay, a space after each but the last. */
    private Where said(final String place) {
        final String words = place + " ";
        final int side = words.indexOf(' ');
        final int storey = words.indexOf(' ', side + 1);
        final int bay = words.indexOf(' ', storey + 1);
        return new Where(Side.valueOf(words.substring(0, side).toUpperCase()),
                Integer.parseInt(words.substring(side + 1, storey)),
                Integer.parseInt(words.substring(storey + 1, bay)));
    }

    @Override
    public Umbrella inScene(final Function<Attribute, ValueObject> its, final Seat seat) {
        return new EnclosureInScene((Fabric) its.apply(fabric()), seat);
    }
}
