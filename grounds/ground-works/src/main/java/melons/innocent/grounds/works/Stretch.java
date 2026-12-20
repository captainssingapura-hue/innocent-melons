package melons.innocent.grounds.works;

import melons.innocent.core.faces.Faces;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Massed;
import melons.innocent.grounds.core.Dug;

import java.util.List;

/**
 * A groundwork along a land and what lies on it, road sections or parts of them, worked out, each from what was stated
 * of it beforehand. It digs, and it has earth of its own; what it supports is on it.
 *
 * @param name   the groundwork's name
 * @param dug    what it digs out of the land, in the land's frame, in lengths one after another; none, where it only
 *               stands on that
 * @param banked its own earth, in as many lengths
 * @param laid   what lies on it, each by its name
 */
public record Stretch(String name, List<Dug> dug, Body banked, List<Laid> laid) {

    /**
     * Something of it, as it is met and as it is seen.
     *
     * @param at    where in the land's frame its own begins
     * @param solid its shape, in its own frame
     * @param faces its faces, in its own frame
     */
    public record Body(Spot at, Massed solid, Faces faces) {
    }

    /** Something that lies on it. */
    public record Laid(String name, Body body) {
    }

    public Stretch {
        dug = List.copyOf(dug);
        laid = List.copyOf(laid);
    }
}
