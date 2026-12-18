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
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Blocks;
import melons.innocent.physics.existences.Aspects;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A panel of a tower's wall as an existence of its own, attached to the tower: whatever closes a building in and may
 * go without the building falling. It is given what it is attached to and where on it, and nothing else; the opening
 * it fills and the state it is set in it has from the tower, and its faces and its boxes, in its own frame, from
 * those two. Nobody writes one down: it is known by its tower's address and its place on it.
 */
public record WallPanel(Tower tower) {

    /** What parts a panel's address from its tower's. */
    private static final String ON = " / ";

    public Kind kind() {
        return new Kind("wall panel");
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

    /** Every attribute it has, and where each comes from. */
    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(of(), new Slot(Id.class, new Source.Given()));
        slots.put(where(), new Slot(Where.class, new Source.Given()));
        slots.put(cell(), new Slot(Cell.class, new Source.Derived(new CellOf(of(), where(), tower.skeleton(),
                tower.envelope()))));
        slots.put(state(), new Slot(PanelState.class, new Source.Derived(new StateOf(of(), where(),
                tower.status()))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new PanelFacesOf(cell(), state()))));
        slots.put(solid(), new Slot(Blocks.class, new Source.Derived(new PanelSolidOf(cell(), state()))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new PanelBoxesOf(cell(), state()))));
        return slots;
    }

    /** Which aspects it offers, and by which attribute. */
    public Offers offers() {
        return new Offers(new Elements.CurtainWall(), Map.of(new Aspects.BoxModel(), boxes(),
                new Aspects.SolidShape(), solid(), new Aspects.SurfaceLayout(), faces()));
    }

    /** Who the panel at {@code where} on {@code on} is. */
    public Id id(final Id on, final Where where) {
        return new Id(kind(), on.address() + ON + where);
    }

    /** The panel that {@code id} names, if it names one: made from its name alone. */
    public Optional<Existence> made(final Id id) {
        final int at = id.address().lastIndexOf(ON);
        if (!id.kind().equals(kind()) || at < 0) {
            return Optional.empty();
        }
        final String[] said = id.address().substring(at + ON.length()).split(" ");
        return Optional.of(new Existence(id, Map.of(of(), new Id(tower.kind(), id.address().substring(0, at)), where(),
                new Where(Side.valueOf(said[0].toUpperCase()), Integer.parseInt(said[1]),
                        Integer.parseInt(said[2])))));
    }
}
