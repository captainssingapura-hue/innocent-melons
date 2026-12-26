package melons.innocent.ropeways.station;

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
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Boxes;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.ropeways.existences.Ropeways;
import melons.innocent.towers.core.AttachedKind;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Hollow;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Units;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The kind of building a ropeway's station is, a generic building as a tower or a house is: one leaf says it, its
 * {@link Hall}, and its lines, where it bears, the room it wants dug under its foot and its faces follow from that,
 * its boxes and its solid shape from its faces. So it is sited as any building is: its groundwork levels its ground,
 * digs its bay and carries its posts down to what is solid, before anything of it is built. Nothing is let in it.
 * Offered as the taxonomy's drive station or return station, as it is made.
 *
 * @param drives whether it is the station that holds the drive
 */
public record Station(boolean drives) implements Generic {

    @Override
    public Kind kind() {
        return new Kind(drives ? "lift drive stations" : "lift return stations");
    }

    /** Its sizes. */
    public Attribute hall() {
        return its("hall");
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
    public Optional<Attribute> hollow() {
        return Optional.of(its("hollow"));
    }

    @Override
    public Attribute attached() {
        return its("attached");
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
    public Map<Attribute, Slot> own() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(hall(), new Slot(Hall.class, new Source.Usual(new Hall(600, 870, 360, 105, 300, 100, 0, drives))));
        slots.put(skeleton(), new Slot(Skeleton.class, new Source.Derived(new HallPartOf(hall(),
                HallPartOf.Which.SKELETON))));
        slots.put(bears(), new Slot(Bearings.class, new Source.Derived(new HallPartOf(hall(),
                HallPartOf.Which.BEARS))));
        slots.put(hollow().orElseThrow(), new Slot(Hollow.class, new Source.Derived(new HallPartOf(hall(),
                HallPartOf.Which.HOLLOW))));
        slots.put(units(), new Slot(Units.class, new Source.Usual(new Units(List.of()))));
        slots.put(attached(), new Slot(Attachments.class, new Source.Usual(new Attachments(List.of()))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new HallPartOf(hall(), HallPartOf.Which.FACES,
                List.of(skeleton())))));
        slots.put(boxes(), new Slot(Boxes.class, new Source.Derived(new HallPartOf(hall(), HallPartOf.Which.BOXES))));
        slots.put(solid(), new Slot(HallSolid.class, new Source.Derived(new HallPartOf(hall(),
                HallPartOf.Which.SOLID))));
        return slots;
    }

    @Override
    public List<AttachedKind> kinds() {
        return List.of();
    }

    @Override
    public Offers offers() {
        return new Offers(drives ? new Ropeways.DriveStation() : new Ropeways.ReturnStation(), Map.of(
                new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(), solid(), new Aspects.SurfaceLayout(),
                faces()));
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

    /** One at {@code address}, of the sizes {@code hall} says. */
    public Existence one(final String address, final Hall hall) {
        return existence(address, Map.of(hall(), hall));
    }
}
