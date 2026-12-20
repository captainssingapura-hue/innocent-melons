package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * A piece of something solid: all that is between a flat piece and another under it, corner for corner.
 *
 * @param top  its top
 * @param foot its underside
 */
public record Cast(Flat top, Flat foot) {

    public Cast {
        if (top.corners().size() != foot.corners().size()) {
            throw new IllegalArgumentException("a top and an underside of as many corners: " + top + ", " + foot);
        }
    }

    /** All that is under {@code top} for so far straight down, in centimetres. */
    public Cast(final Flat top, final double thick) {
        this(top, top.from(new Spot(0, thick, 0)));
    }

    /** Its faces, each its corners in order round it. */
    public List<List<Spot>> faces() {
        return top.downTo(foot);
    }
}
