package melons.innocent.furniture;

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
import melons.innocent.physics.existences.Aspects;
import melons.innocent.towers.core.AttachedKind;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.BlocksOfFaces;
import melons.innocent.towers.core.BoxesOfFaces;
import melons.innocent.towers.core.Standable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A street lamp as a kind of existence: a thing that stands in a street and is no building, with no skeleton, nothing
 * borne and no groundwork. Its frame is its own, its foot at the middle. What it is given is how it stands
 * ({@link Post}); as usual it holds its head 6 m up, 1.5 m out toward more along. From that its faces are worked out,
 * and from its faces its boxes and its solid shape, so its post is met as anything solid is; and the face under its
 * head, of the lab's luminaire, says its light as any face that glows does.
 */
public record StreetLamp() implements Standable {

    /** How high its head is held unless said, and how far out, in centimetres. */
    private static final double HIGH = 600;
    private static final double REACH = 150;

    @Override
    public Kind kind() {
        return new Kind("street lamps");
    }

    /** How it stands. */
    public Attribute post() {
        return its("post");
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
        slots.put(post(), new Slot(Post.class, new Source.Usual(new Post(HIGH, REACH, 1))));
        slots.put(attached(), new Slot(Attachments.class, new Source.Usual(new Attachments(List.of()))));
        slots.put(faces(), new Slot(Faces.class, new Source.Derived(new LampFacesOf(post()))));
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
        return new Offers(new Elements.Pole(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid(), new Aspects.SurfaceLayout(), faces()));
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

    /** One standing at {@code address}, reaching {@code toward} along, its head as high and as far out as usual. */
    public Existence one(final String address, final double toward) {
        return existence(address, Map.of(post(), new Post(HIGH, REACH, toward)));
    }
}
