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
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.ropeways.existences.Ropeways;
import melons.innocent.towers.core.AttachedKind;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.BlocksOfFaces;
import melons.innocent.towers.core.BoxesOfFaces;
import melons.innocent.towers.core.Standable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The kind of thing a ropeway's station is: a building that stands, open at the end its line leaves by, hosting the
 * great wheel and the carriers going round it. One leaf says it, its {@link Hall}; its faces follow from that, and
 * its boxes and its solid shape from its faces. It has no frame of its own to bear on the ground by and nothing
 * attached, so it is stood as street furniture is and not sited as a building on groundwork. Offered as the
 * taxonomy's drive station or return station, as it is made.
 *
 * @param drives whether it is the station that holds the drive
 */
public record Station(boolean drives) implements Standable {

    @Override
    public Kind kind() {
        return new Kind(drives ? "lift drive stations" : "lift return stations");
    }

    /** Its sizes. */
    public Attribute hall() {
        return its("hall");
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
    public Map<Attribute, Slot> all() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(hall(), new Slot(Hall.class, new Source.Usual(new Hall(600, 2_600, 510, 150, 105, 300, 0,
                drives))));
        slots.put(attached(), new Slot(Attachments.class, new Source.Usual(new Attachments(List.of()))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new HallFacesOf(hall()))));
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
        return new Offers(drives ? new Ropeways.DriveStation() : new Ropeways.ReturnStation(), Map.of(
                new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(), solid(), new Aspects.SurfaceLayout(),
                faces()));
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

    /** One at {@code address}, of the sizes {@code hall} says. */
    public Existence one(final String address, final Hall hall) {
        return existence(address, Map.of(hall(), hall));
    }
}
