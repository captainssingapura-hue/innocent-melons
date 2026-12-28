package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * The shape of a solid, as it truly is: a box, a ball, a spiral ramp, each by its own mathematics. It is asked one
 * question, and all that anyone wants of a shape is worked out from the answer: what a body meets and how deep, what is
 * underfoot and how it slopes, whether it stands in a line of sight. Whoever asks never learns which shape it was.
 *
 * <p>It is asked in the frame of the umbrella object whose shape it is.
 */
@FunctionalInterface
public interface Form {

    /** How far off the surface is from {@code spot}, and which way is out of the solid from there. */
    Off off(Spot spot);

    /**
     * Whether it bulges everywhere and is hollow nowhere, so that all of it is behind the plane it is nearest to any
     * spot by: whoever asks how near a whole body is to it then need ask far less often.
     */
    default boolean bulges() {
        return false;
    }

    /**
     * It as far as {@code box} of its frame goes, for whoever asks it much of one place: the same to any spot in there
     * of all that is in there, and quicker to ask where much of it is elsewhere. Of what is out of there it may say
     * that it is further off than it is, or that there is none.
     */
    default Form within(final Bounds box) {
        return this;
    }

    /** What it is made of, each a form by itself in the same frame: all that bulge, where it is made of such. */
    default List<Form> pieces() {
        return List.of(this);
    }

    /**
     * How a spot lies to a solid.
     *
     * @param far how far the surface is, straight, in centimetres: less than nothing, within the solid. It is never
     *            more than the way there truly is to go before something of it is met
     * @param out the way, one long, in which one gets away from it quickest, or out of it
     */
    record Off(double far, Spot out) {
    }
}
