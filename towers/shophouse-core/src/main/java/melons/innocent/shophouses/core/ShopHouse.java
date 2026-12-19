package melons.innocent.shophouses.core;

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
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.towers.core.AttachedKind;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.BlocksOfFaces;
import melons.innocent.towers.core.BoxesOfFaces;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Storeys;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A row of shop houses as a kind of existence, the second kind of generic building: flats over shops along a
 * street, built on shear walls. What is given of one is how it is laid out, its storeys, whether its shops stand
 * back under an arcade and how far, what a shop shows the street, how the flats front it, what its walls are
 * finished in, whether its shops have boards and what names are on them, and which way it fronts its street; as
 * usual it is six shops 4.5 m wide and 12 m deep, a shop and three floors of flats, glazed shops with plain boards
 * at its front toward the least along and no arcade, windows above, in a pale render.
 * From those its frame is worked out, and from its frame where it bears, its faces, and from its faces its boxes
 * and its solid shape, the row being nothing but the pieces it is raised of. Nothing is attached to it yet.
 */
public record ShopHouse() implements Generic {

    @Override
    public Kind kind() {
        return new Kind("shop houses");
    }

    public Attribute row() {
        return its("row");
    }

    public Attribute storeys() {
        return its("storeys");
    }

    public Attribute arcade() {
        return its("arcade");
    }

    public Attribute front() {
        return its("front");
    }

    public Attribute upper() {
        return its("upper");
    }

    public Attribute finish() {
        return its("finish");
    }

    public Attribute signs() {
        return its("signs");
    }

    /** Which way along its own frame it fronts its street: a {@link Fronts}. */
    public Attribute fronts() {
        return its("fronts");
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
    public Attribute boxes() {
        return its("boxes");
    }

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
    public Map<Attribute, Slot> all() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(row(), new Slot(Row.class, new Source.Usual(new Row(6, 450, 1_200))));
        slots.put(storeys(), new Slot(Storeys.class, new Source.Usual(new Storeys(4, 420, 300))));
        slots.put(arcade(), new Slot(Arcade.class, new Source.Usual(new Arcade.None())));
        slots.put(front(), new Slot(Shopfront.class, new Source.Usual(new Shopfront.Glazed())));
        slots.put(upper(), new Slot(Upper.class, new Source.Usual(new Upper.Windows())));
        slots.put(finish(), new Slot(Finish.class, new Source.Usual(new Finish.Painted(0.86, 0.82, 0.72))));
        slots.put(signs(), new Slot(Signs.class, new Source.Usual(new Signs.Boards())));
        slots.put(fronts(), new Slot(Fronts.class, new Source.Usual(new Fronts.TowardLess())));
        slots.put(attached(), new Slot(Attachments.class, new Source.Usual(new Attachments(List.of()))));
        slots.put(skeleton(), new Slot(Skeleton.class, new Source.Derived(new RowFrameOf(row(), storeys()))));
        slots.put(bears(), new Slot(Bearings.class, new Source.Derived(new RowBearsOf(skeleton(), fronts()))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new RowFacesOf(skeleton(), arcade(), front(),
                upper(), finish(), signs(), fronts()))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new BoxesOfFaces(faces()))));
        slots.put(solid(), new Slot(Blocks.class, new Source.Derived(new BlocksOfFaces(faces()))));
        return slots;
    }

    @Override
    public List<AttachedKind> kinds() {
        return List.of();
    }

    @Override
    public Offers offers() {
        return new Offers(new Buildings.ShopHouse(), Map.of(new Aspects.BoxModel(), boxes(),
                new Aspects.SolidShape(), solid(), new Aspects.SurfaceLayout(), faces()));
    }

    @Override
    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Blocks.class)
                .and(new Aspects.SurfaceLayout(), Faces.class);
    }

    @Override
    public Existence existence(final String address, final Map<Attribute, ValueObject> given) {
        return new Existence(new Id(kind(), address), given);
    }
}
