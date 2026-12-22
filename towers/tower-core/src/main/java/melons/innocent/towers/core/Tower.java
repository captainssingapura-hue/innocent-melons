package melons.innocent.towers.core;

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
import melons.innocent.core.scene.Blocks;
import melons.innocent.physics.existences.Aspects;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The tower as a kind of existence: its attributes, where each comes from, and which of them answer which aspect. Its
 * leaves each have what is usual, so a tower says only what is otherwise with it; the skeleton is worked out from
 * three of them, and every aspect from the skeleton and the rest, none from another aspect. A tower is what holds it
 * up alone: what closes it in is its panels, each an existence attached to it, of which it says where they are and,
 * in one status, the state each is set in.
 */
public record Tower() implements Generic {

    public Kind kind() {
        return new Kind("tower");
    }

    public Attribute footprint() {
        return its("footprint");
    }

    public Attribute storeys() {
        return its("storeys");
    }

    public Attribute core() {
        return its("core");
    }

    public Attribute envelope() {
        return its("envelope");
    }

    public Attribute built() {
        return its("built");
    }

    public Attribute status() {
        return its("status");
    }

    public Attribute top() {
        return its("top");
    }

    public Attribute corners() {
        return its("corners");
    }

    public Attribute attached() {
        return its("attached");
    }

    public Attribute panels() {
        return its("panels");
    }

    public Attribute skeleton() {
        return its("skeleton");
    }

    /** Where it bears on what is under it: asked by whatever holds it up, and offered to no engine. */
    public Attribute bears() {
        return its("bears");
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

    /** Every attribute it has, and where each comes from. */
    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(footprint(), new Slot(Footprint.class, new Source.Usual(new Footprint(6, 6, 500))));
        slots.put(storeys(), new Slot(Storeys.class, new Source.Usual(new Storeys(20, 450, 390))));
        slots.put(core(), new Slot(CoreSize.class, new Source.Usual(new CoreSize(1_000, 1_000))));
        slots.put(envelope(), new Slot(Envelope.class, new Source.Usual(new Envelope.CurtainWall())));
        slots.put(built(), new Slot(Built.class, new Source.Usual(new Built(1))));
        slots.put(status(), new Slot(Status.class, new Source.Usual(new Status.All(new Intact()))));
        slots.put(panels(), new Slot(Panels.class, new Source.Derived(new PanelsOf(skeleton()))));
        slots.put(top(), new Slot(Top.class, new Source.Usual(new Top.Coping())));
        slots.put(corners(), new Slot(Corners.class, new Source.Usual(new Corners.Plain())));
        slots.put(attached(), new Slot(Attachments.class, new Source.Derived(new AttachedOf(skeleton(), panels(),
                new WallPanel(this).kind(), new WallPanel(this, Half.GLASS).kind(), new WallTrim(this).kind()))));
        slots.put(skeleton(), new Slot(Skeleton.class, new Source.Derived(new SkeletonOf(footprint(), storeys(),
                core()))));
        slots.put(bears(), new Slot(Bearings.class, new Source.Derived(new BearingsOf(skeleton()))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new BoxesOf(skeleton(), built()))));
        slots.put(solid(), new Slot(Blocks.class, new Source.Derived(new SolidOf(skeleton(), built()))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new FacesOf(skeleton(), built()))));
        return slots;
    }

    /** Its attributes and its panels', together: what a tower says of itself. */
    @Override
    public Map<Attribute, Slot> own() {
        final Map<Attribute, Slot> all = new HashMap<>(slots());
        kinds().forEach(kind -> all.putAll(kind.slots()));
        return all;
    }

    /** The kinds of thing that are attached to it: another is another here, and a line in {@link AttachedOf}. */
    public List<AttachedKind> kinds() {
        return List.of(new WallPanel(this), new WallPanel(this, Half.GLASS), new WallTrim(this));
    }

    /** Which aspects it offers, and by which attribute. */
    public Offers offers() {
        return new Offers(new Buildings.OfficeTower(), Map.of(new Aspects.BoxModel(), boxes(),
                new Aspects.SolidShape(), solid(), new Aspects.SurfaceLayout(), faces()));
    }

    /** What answers each aspect that there is a contract for so far. */
    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Blocks.class)
                .and(new Aspects.SurfaceLayout(), Faces.class);
    }

    /** One of them, called {@code address}, with what is otherwise with it than is usual. */
    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
