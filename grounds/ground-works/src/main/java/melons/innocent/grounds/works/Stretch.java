package melons.innocent.grounds.works;

import melons.innocent.core.faces.Faces;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Massed;
import melons.innocent.grounds.core.Dug;

/**
 * A stretch of something laid along a land, a road's section, with the groundwork under it: worked out, each from what
 * was stated of it beforehand. The groundwork digs, and it has earth of its own; what is laid is on the groundwork.
 *
 * @param name   what is laid is called
 * @param dug    what its groundwork digs out of the land, in the land's frame
 * @param banked the groundwork's own earth
 * @param laid   what is laid on it
 */
public record Stretch(String name, Dug dug, Body banked, Body laid) {

    /**
     * Something of it, as it is met and as it is seen.
     *
     * @param at    where in the land's frame its own begins
     * @param solid its shape, in its own frame
     * @param faces its faces, in its own frame
     */
    public record Body(Spot at, Massed solid, Faces faces) {
    }

    /** Its groundwork's name. */
    public String work() {
        return name + ": its groundwork";
    }
}
