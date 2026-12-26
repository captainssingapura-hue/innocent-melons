package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;

/**
 * How one frame lies in another: where its middle is there, and how it is turned. A cup's frame lies in the table's,
 * the table's in the room's and the room's in the house's, so where the cup is in the world is the four put together
 * and is kept nowhere.
 *
 * @param at     where its middle is in the outer frame
 * @param turned how it is turned there
 */
public record Frame(Spot at, Turn turned) {

    /** The outer frame itself. */
    public Frame() {
        this(new Spot(0, 0, 0), new Turn());
    }

    /** With its middle at {@code at}, not turned. */
    public Frame(final Spot at) {
        this(at, new Turn());
    }

    /** With its middle at {@code at}, turned about the upright by so many {@code degrees}. */
    public Frame(final Spot at, final double degrees) {
        this(at, new Turn(new Spot(0, 1, 0), Math.toRadians(degrees)));
    }

    /** A spot of this frame, as it lies in the outer one. */
    public Spot outward(final Spot spot) {
        return at.plus(turned.turned(spot));
    }

    /** A spot of the outer frame, as it lies in this one. */
    public Spot inward(final Spot spot) {
        return turned.back().turned(spot.minus(at));
    }

    /** The upright box, in the outer frame, round a {@code box} of this one. */
    public Bounds outward(final Bounds box) {
        return new Place(box, this).round();
    }

    /** {@code inner}, a frame that lies in this one, as it lies in the outer one. */
    public Frame with(final Frame inner) {
        return new Frame(outward(inner.at), inner.turned.then(turned));
    }

    /** {@code other}, which lies in the same outer frame as this one, as it lies in this one. */
    public Frame within(final Frame other) {
        return new Frame(inward(other.at), other.turned.then(turned.back()));
    }
}
