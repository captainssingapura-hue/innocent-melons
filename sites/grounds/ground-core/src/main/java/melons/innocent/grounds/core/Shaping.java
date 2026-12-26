package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * How a garden's ground is shaped: how deep its soil is under where its height is nothing, how far apart the points of
 * its surface are, and its rises and hollows, which add up where they overlap.
 */
public record Shaping(double deep, double apart, List<Mound> mounds) implements Scalar {

    public Shaping {
        mounds = List.copyOf(mounds);
        if (!(deep > 0 && apart > 0)) {
            throw new IllegalArgumentException("soil of some depth, and points some way apart");
        }
    }

    /** How high the ground is at a spot of a garden of that size. */
    public double high(final double across, final double along, final GardenSize of) {
        return mounds.stream().mapToDouble(mound -> mound.at(across, along, of)).sum();
    }
}
