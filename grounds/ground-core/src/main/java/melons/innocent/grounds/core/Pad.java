package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A piece more of a land's shape, cut for something to stand on: within so far each side of a spot, across and along,
 * the land is no higher than a level. Where the land is lower than that already it is as it was.
 */
public record Pad(double across, double along, double wide, double deep, double level) implements Scalar {

    /** Whether a spot is within it. */
    public boolean holds(final double x, final double z) {
        return Math.abs(x - across) <= wide && Math.abs(z - along) <= deep;
    }
}
