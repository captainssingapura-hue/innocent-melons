package melons.innocent.grounds.works;

import com.example.fxsuite.existence.Elements;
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
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.towers.core.Generic;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Groundwork: what fills the gap between a building's box and the land's. An existence of its own, given only which
 * building it bears, where that stands, and the land as it lies; all else follows. It asks the building where it bears
 * and answers each place with an anchor down to the solid layer, and it says itself what it cuts out of the land. The
 * building knows nothing of it, and the land only what is cut.
 */
public record Groundwork(Generic building) {

    public Kind kind() {
        return new Kind("groundwork");
    }

    /** The building it bears. */
    public Attribute of() {
        return its("of");
    }

    public Attribute site() {
        return its("site");
    }

    public Attribute land() {
        return its("land");
    }

    public Attribute filled() {
        return its("filled");
    }

    public Attribute anchors() {
        return its("anchors");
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

    /** What it cuts out of the land. */
    public Attribute cut() {
        return its("cut");
    }

    /** What it digs under its building's foot besides: a pit for each room the building wants empty there. */
    public Attribute pit() {
        return its("pit");
    }

    /** What ground it takes for its own. */
    public Attribute takes() {
        return its("takes");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(of(), new Slot(Id.class, new Source.Given()));
        slots.put(site(), new Slot(Site.class, new Source.Given()));
        slots.put(land(), new Slot(Relief.class, new Source.Given()));
        slots.put(filled(), new Slot(Filled.class, new Source.Usual(new Filled.Pillars(20))));
        slots.put(anchors(), new Slot(Anchors.class, new Source.Derived(new AnchorsOf(of(), site(), land(), filled(),
                building.bears(), building.skeleton()))));
        slots.put(cut(), new Slot(Pad.class, new Source.Derived(new CutOf(anchors(), site(), land()))));
        slots.put(takes(), new Slot(Claim.class, new Source.Derived(new TakesOf(anchors(), site(), cut()))));
        slots.put(pit(), new Slot(Pits.class, building.hollow().<Source>map(hollow -> new Source.Derived(new PitOf(
                of(), site(), hollow))).orElse(new Source.Usual(new Pits(List.of())))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new WorkAspectOf(anchors(), filled(),
                WorkAspectOf.Which.BOXES))));
        slots.put(solid(), new Slot(Blocks.class, new Source.Derived(new WorkAspectOf(anchors(), filled(),
                WorkAspectOf.Which.SOLID))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new WorkAspectOf(anchors(), filled(),
                WorkAspectOf.Which.FACES))));
        return slots;
    }

    public Offers offers() {
        return new Offers(new Elements.Platform(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
    }

    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Blocks.class)
                .and(new Aspects.SurfaceLayout(), Faces.class);
    }

    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
