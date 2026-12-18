package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A rise or a hollow of a garden's ground, said in shares of the garden so that a garden of any size keeps its shape:
 * round a spot so far across, of half its width, and so far along, of half its length; reaching so far out, of half
 * its width; and so high at its middle, of half its width, or so deep where that is less than nothing. It falls away
 * smoothly to nothing at its edge.
 */
public record Mound(double across, double along, double out, double high) implements Scalar {

    public Mound {
        if (!(out > 0)) {
            throw new IllegalArgumentException("a mound reaches some way out");
        }
    }

    /** How much it adds to the height of the ground at a spot of a garden so wide and so long, in centimetres. */
    public double at(final double x, final double z, final GardenSize of) {
        final double half = of.width() / 2;
        final double far = Math.hypot(x - across * half, z - along * of.length() / 2) / (out * half);
        final double bell = far >= 1 ? 0 : 0.5 * (1 + Math.cos(Math.PI * far));
        return high * half * bell * bell;
    }
}
