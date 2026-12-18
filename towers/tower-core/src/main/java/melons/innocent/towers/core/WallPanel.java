package melons.innocent.towers.core;

import com.example.fxsuite.existence.Elements;
import melons.innocent.core.aspects.Offers;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.scene.Blocks;
import melons.innocent.physics.existences.Aspects;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * A half of a panel of a tower's wall as an existence of its own, attached to the tower: its wall, or its pane.
 * Whatever closes a building in and may go without the building falling. It is given what it is attached to and where
 * on it, and nothing else; the opening it fills and the state it is set in it has from the tower, and its faces, its
 * shape and its boxes, in its own frame, from those two. Nobody writes one down: it is known by its tower's address
 * and its place on it. A pane is worked in the scene, and so may be crushed; a wall is not.
 */
public record WallPanel(Tower tower, Half half) implements AttachedKind {

    /** The wall of a panel. */
    public WallPanel(final Tower tower) {
        this(tower, Half.WALL);
    }

    @Override
    public Kind kind() {
        return new Kind(half == Half.WALL ? "wall panel" : "glass pane");
    }

    public Attribute of() {
        return its("of");
    }

    public Attribute where() {
        return its("where");
    }

    public Attribute cell() {
        return its("cell");
    }

    public Attribute state() {
        return its("state");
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
        slots.put(where(), new Slot(Where.class, new Source.Given()));
        slots.put(cell(), new Slot(Cell.class, new Source.Derived(new CellOf(of(), where(), tower.skeleton(),
                tower.envelope()))));
        slots.put(state(), new Slot(PanelState.class, new Source.Derived(new StateOf(of(), where(),
                tower.status(), tower.skeleton(), tower.built(), half))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new PanelFacesOf(cell(), state(), half))));
        slots.put(solid(), new Slot(Blocks.class, new Source.Derived(new PanelSolidOf(cell(), state(), half))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new PanelBoxesOf(cell(), state(), half))));
        return slots;
    }

    @Override
    public Offers offers() {
        return new Offers(half == Half.WALL ? new Elements.CurtainWall() : new Elements.Window(), Map.of(
                new Aspects.BoxModel(), boxes(),
                new Aspects.SolidShape(), solid(), new Aspects.SurfaceLayout(), faces()));
    }

    /** Who the panel at {@code where} on {@code on} is. */
    public Id id(final Id on, final Where where) {
        return id(on, half.named(where));
    }

    @Override
    public Umbrella inScene(final Function<Attribute, ValueObject> its, final Seat seat) {
        final Cell fills = (Cell) its.apply(cell());
        final PanelState set = (PanelState) its.apply(state());
        // a pane is worked, and so may be crushed; a wall only stands
        return half == Half.GLASS ? new PanelInScene(fills, seat, set) : new TrimInScene(new Glazed(fills)
                .pieces(set, half).stream().map(piece -> new Panel(seat.out(piece.box()), piece.cover())).toList(),
                new PanelInScene(fills, seat, set).bounds());
    }

    @Override
    public Optional<Existence> made(final Id id) {
        final int at = id.address().lastIndexOf(ON);
        if (!id.kind().equals(kind()) || at < 0) {
            return Optional.empty();
        }
        final String name = id.address().substring(at + ON.length());
        final String[] said = (half == Half.GLASS ? name.substring("pane ".length()) : name).split(" ");
        return Optional.of(new Existence(id, Map.of(of(), new Id(tower.kind(), id.address().substring(0, at)), where(),
                new Where(Side.valueOf(said[0].toUpperCase()), Integer.parseInt(said[1]),
                        Integer.parseInt(said[2])))));
    }
}
