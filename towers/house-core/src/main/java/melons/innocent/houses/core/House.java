package melons.innocent.houses.core;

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
import melons.innocent.core.scene.Massed;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.towers.core.AttachedKind;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Units;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A village house as a kind of existence, the third kind of generic building. A house is its frame alone, of timber or
 * of concrete, up to the purlins its roof is laid on; what closes it in, the walls between its posts, the panes of its
 * windows, the filling of its gables and the covering of its roof, is attached to it, each an existence of its own
 * ({@link Enclosure}), so one with none of them is a bare frame and one with some is half built. It fronts the most
 * along, as everything is made, its way in in the middle of its front.
 *
 * <p>Its leaves each have what is usual: three bays 3.3 m wide and 6.5 m deep, one storey 3 m high, a frame of timber,
 * walls of pale render, a roof of 28 degrees reaching 60 cm past the posts and 40 past the gables, small grey tiles 18
 * cm square laid 40 in a hundred exposed, a way in 1.2 m wide, and all of what closes it in. The figures are such as
 * are common, from general knowledge.
 */
public record House() implements Generic {

    @Override
    public Kind kind() {
        return new Kind("house");
    }

    public Attribute bays() {
        return its("bays");
    }

    public Attribute floors() {
        return its("floors");
    }

    public Attribute frame() {
        return its("frame");
    }

    public Attribute infill() {
        return its("infill");
    }

    public Attribute roof() {
        return its("roof");
    }

    public Attribute tile() {
        return its("tile");
    }

    public Attribute coursing() {
        return its("coursing");
    }

    public Attribute clay() {
        return its("clay");
    }

    public Attribute doorway() {
        return its("doorway");
    }

    public Attribute windows() {
        return its("windows");
    }

    /** Which of what closes it in is there: an {@link Enclosed}. */
    public Attribute enclosed() {
        return its("enclosed");
    }

    @Override
    public Attribute attached() {
        return its("attached");
    }

    @Override
    public Attribute skeleton() {
        return its("skeleton");
    }

    @Override
    public Attribute bears() {
        return its("bears");
    }

    @Override
    public Optional<Attribute> rooms() {
        return Optional.of(units());
    }

    @Override
    public Attribute boxes() {
        return its("boxes");
    }

    /** What its frame is made of, which is its solid shape: a {@link Fabric}. */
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
    public Map<Attribute, Slot> own() {
        final Map<Attribute, Slot> slots = new HashMap<>(leaves());
        slots.put(skeleton(), new Slot(Skeleton.class, new Source.Derived(new HouseSkeletonOf(bays(), floors(),
                frame()))));
        slots.put(bears(), new Slot(Bearings.class, new Source.Derived(new HouseBearsOf(skeleton(), frame()))));
        slots.put(units(), new Slot(Units.class, new Source.Derived(new HouseRoomsOf(skeleton(), frame()))));
        slots.put(solid(), new Slot(Fabric.class, new Source.Derived(new HouseFrameOf(skeleton(), frame(), roof()))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new FabricReadOf(solid(),
                FabricReadOf.Read.FACES))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new FabricReadOf(solid(),
                FabricReadOf.Read.BOXES))));
        slots.put(attached(), new Slot(Attachments.class, new Source.Derived(new EnclosedBy(skeleton(), frame(),
                enclosed()))));
        kinds().forEach(kind -> slots.putAll(kind.slots()));
        return slots;
    }

    /** What is given of a house, each with what is usual. */
    private Map<Attribute, Slot> leaves() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(bays(), new Slot(Bays.class, new Source.Usual(new Bays(3, 330, 650))));
        slots.put(floors(), new Slot(Floors.class, new Source.Usual(new Floors(1, 300))));
        slots.put(frame(), new Slot(Framed.class, new Source.Usual(new Framed.Timber())));
        slots.put(infill(), new Slot(Infill.class, new Source.Usual(new Infill.Rendered(0.86, 0.83, 0.74))));
        slots.put(roof(), new Slot(Gable.class, new Source.Usual(new Gable(28, 60, 40))));
        slots.put(tile(), new Slot(SmallTile.class, new Source.Usual(new SmallTile(18, 18, 3.5, 1))));
        slots.put(coursing(), new Slot(Coursing.class, new Source.Usual(new Coursing(25, 7.2, 5))));
        slots.put(clay(), new Slot(Clay.class, new Source.Usual(new Clay())));
        slots.put(doorway(), new Slot(Doorway.class, new Source.Usual(new Doorway(120, 215))));
        slots.put(windows(), new Slot(Windows.class, new Source.Usual(new Windows(120, 130, 90))));
        slots.put(enclosed(), new Slot(Enclosed.class, new Source.Usual(new Enclosed())));
        return slots;
    }

    @Override
    public List<AttachedKind> kinds() {
        return Arrays.stream(Part.values()).<AttachedKind>map(part -> new Enclosure(this, part)).toList();
    }

    @Override
    public Offers offers() {
        return new Offers(new Buildings.House(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
    }

    @Override
    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Massed.class)
                .and(new Aspects.SurfaceLayout(), Faces.class);
    }

    @Override
    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
