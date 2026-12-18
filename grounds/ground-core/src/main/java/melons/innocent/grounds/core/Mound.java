package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A rise or a hollow of a garden's ground: round a spot so far across and along, so far out, and so high at its middle,
 * or so deep where that is less than nothing. It falls away smoothly to nothing at its edge.
 */
public record Mound(double across, double along, double out, double high) implements Scalar {

    public Mound {
        if (!(out > 0)) {
            throw new IllegalArgumentException("a mound reaches some way out");
        }
    }

    /** How much it adds to the ground's height at a spot. */
    public double at(final double x, final double z) {
        final double far = Math.hypot(x - across, z - along) / out;
        final double bell = far >= 1 ? 0 : 0.5 * (1 + Math.cos(Math.PI * far));
        return high * bell * bell;
    }
}
