package melons.innocent.furniture;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * The faces of a street lamp, from how it stands alone: a square post from its foot up past its head, an arm out the
 * way it reaches, a head over where it reaches, all of dark metal; and under the head the face that glows, a fifth of
 * a square metre facing straight down, a hair under the head. Its foot is its frame's middle.
 */
public record LampFacesOf(Attribute post) implements Derivation {

    /** How thick the post and the arm are, the arm lying on the head, and the head's size, centimetres. */
    private static final double THICK = 16;
    private static final double ARM = 10;
    private static final double HEAD_WIDE = 70;
    private static final double HEAD_DEEP = 40;
    private static final double HEAD_HIGH = 12;
    /** The face that glows: so wide across and deep along, and so far under the head. */
    private static final double FACE_WIDE = 60;
    private static final double FACE_DEEP = 30;
    private static final double UNDER = 0.5;

    @Override
    public String name() {
        return "the faces of a street lamp";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(post)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Post stands = told.one(0, Post.class);
        final double low = stands.high();
        final double top = low + HEAD_HIGH + ARM;
        final double out = stands.reach() * stands.toward();
        final Cover metal = new Cover(new Materials.Gunmetal());
        final Panel pole = new Panel(new Bounds(new Spot(-THICK / 2, 0, -THICK / 2), new Spot(THICK / 2, top,
                THICK / 2)), metal);
        final Panel arm = new Panel(new Bounds(new Spot(-ARM / 2, top - ARM, Math.min(0, out)), new Spot(ARM / 2, top,
                Math.max(0, out))), metal);
        final Panel head = new Panel(new Bounds(new Spot(-HEAD_WIDE / 2, low, out - HEAD_DEEP / 2), new Spot(
                HEAD_WIDE / 2, low + HEAD_HIGH, out + HEAD_DEEP / 2)), metal);
        final double y = low - UNDER;
        final Spot down = new Spot(0, -1, 0);
        final Patch face = new Patch(List.of(new Spot(-FACE_WIDE / 2, y, out - FACE_DEEP / 2), new Spot(FACE_WIDE / 2,
                y, out - FACE_DEEP / 2), new Spot(FACE_WIDE / 2, y, out + FACE_DEEP / 2), new Spot(-FACE_WIDE / 2, y,
                out + FACE_DEEP / 2)), List.of(down, down, down, down));
        return new Faces(List.of(pole, arm, head), List.of(new Sheet(List.of(face), new Cover(
                new Materials.Luminaire()))));
    }
}
